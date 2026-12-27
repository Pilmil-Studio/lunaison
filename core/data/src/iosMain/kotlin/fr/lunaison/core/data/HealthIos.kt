@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package fr.lunaison.core.data

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import platform.HealthKit.HKCategorySample
import platform.HealthKit.HKCategoryTypeIdentifierIntermenstrualBleeding
import platform.HealthKit.HKCategoryTypeIdentifierMenstrualFlow
import platform.HealthKit.HKCategoryValueMenstrualFlowHeavy
import platform.HealthKit.HKCategoryValueMenstrualFlowLight
import platform.HealthKit.HKCategoryValueMenstrualFlowMedium
import platform.HealthKit.HKCategoryValueMenstrualFlowNone
import platform.HealthKit.HKCategoryValueMenstrualFlowUnspecified
import platform.HealthKit.HKHealthStore
import platform.HealthKit.HKObjectType
import platform.HealthKit.HKQuantitySample
import platform.HealthKit.HKQuantityTypeIdentifierBasalBodyTemperature
import platform.HealthKit.HKSampleQuery
import platform.HealthKit.HKSampleType
import platform.HealthKit.HKUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Source Apple Santé (HealthKit) en lecture seule : flux menstruel, saignements intermenstruels
 * et température basale. Aucune donnée n'est écrite dans HealthKit ni envoyée ailleurs.
 *
 * Par confidentialité, iOS ne révèle pas si la lecture a été accordée : [hasPermission] retourne
 * `false` tant que la demande n'a pas été lancée dans cette session ; [requestPermission] déclenche
 * la feuille système si nécessaire.
 */
class IosHealthKitSource : HealthDataSource {
    private val store: HKHealthStore? = if (HKHealthStore.isHealthDataAvailable()) HKHealthStore() else null
    private var requestedInSession = false

    private val menstrualFlowType = HKCategoryTypeIdentifierMenstrualFlow?.let { HKObjectType.categoryTypeForIdentifier(it) }
    private val spottingType = HKCategoryTypeIdentifierIntermenstrualBleeding?.let { HKObjectType.categoryTypeForIdentifier(it) }
    private val temperatureType = HKQuantityTypeIdentifierBasalBodyTemperature?.let { HKObjectType.quantityTypeForIdentifier(it) }

    private fun readTypes(): Set<Any> = listOfNotNull(menstrualFlowType, spottingType, temperatureType).toSet()

    override suspend fun availability(): HealthAvailability =
        if (store != null) HealthAvailability.AVAILABLE else HealthAvailability.NOT_SUPPORTED

    override suspend fun hasPermission(): Boolean = requestedInSession

    override suspend fun requestPermission(): Boolean {
        val healthStore = store ?: return false
        val types = readTypes()
        if (types.isEmpty()) return false
        return suspendCancellableCoroutine { cont ->
            healthStore.requestAuthorizationToShareTypes(
                typesToShare = null,
                readTypes = types,
            ) { success, _ ->
                requestedInSession = success
                if (cont.isActive) cont.resume(success)
            }
        }
    }

    override suspend fun read(): HealthReadResult {
        val healthStore = store ?: return HealthReadResult.Unavailable(HealthAvailability.NOT_SUPPORTED)
        return try {
            val flows = mutableListOf<HealthFlowRecord>()
            val periods = mutableListOf<HealthPeriodRecord>()
            val temps = mutableListOf<HealthTemperatureRecord>()

            menstrualFlowType?.let { type ->
                querySamples(healthStore, type).filterIsInstance<HKCategorySample>().forEach { sample ->
                    val level = when (sample.value) {
                        HKCategoryValueMenstrualFlowNone -> return@forEach
                        HKCategoryValueMenstrualFlowLight -> HealthFlowLevel.LIGHT
                        HKCategoryValueMenstrualFlowMedium -> HealthFlowLevel.MEDIUM
                        HKCategoryValueMenstrualFlowHeavy -> HealthFlowLevel.HEAVY
                        HKCategoryValueMenstrualFlowUnspecified -> HealthFlowLevel.UNKNOWN
                        else -> HealthFlowLevel.UNKNOWN
                    }
                    val start = sample.startDate.toLocalDateTime()
                    val end = sample.endDate.toLocalDateTime()
                    flows += HealthFlowRecord(start, level)
                    if (end > start) periods += HealthPeriodRecord(start, end)
                }
            }

            spottingType?.let { type ->
                querySamples(healthStore, type).filterIsInstance<HKCategorySample>().forEach { sample ->
                    val start = sample.startDate.toLocalDateTime()
                    flows += HealthFlowRecord(start, HealthFlowLevel.SPOTTING)
                }
            }

            temperatureType?.let { type ->
                val celsiusUnit = HKUnit.unitFromString("degC")
                querySamples(healthStore, type).filterIsInstance<HKQuantitySample>().forEach { sample ->
                    val value = sample.quantity.doubleValueForUnit(celsiusUnit).toFloat()
                    if (value in 34.0f..42.0f) {
                        temps += HealthTemperatureRecord(sample.startDate.toLocalDateTime(), value)
                    }
                }
            }

            HealthReadResult.Data(HealthMenstruationData(periods = periods, flows = flows, temperatures = temps))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            HealthReadResult.Failure(e.message)
        }
    }

    private suspend fun querySamples(store: HKHealthStore, type: HKSampleType): List<Any?> =
        suspendCancellableCoroutine { cont ->
            val query = HKSampleQuery(
                sampleType = type,
                predicate = null,
                limit = 0uL, // HKObjectQueryNoLimit
                sortDescriptors = null,
            ) { _, results, error ->
                if (cont.isActive) {
                    if (error != null) {
                        cont.resumeWithException(Exception(error.localizedDescription))
                    } else {
                        cont.resume(results.orEmpty())
                    }
                }
            }
            cont.invokeOnCancellation { store.stopQuery(query) }
            store.executeQuery(query)
        }

    private fun NSDate.toLocalDateTime() =
        Instant.fromEpochMilliseconds((timeIntervalSince1970 * 1000.0).toLong())
            .toLocalDateTime(TimeZone.currentSystemDefault())
}

actual fun platformHealthDataSource(platformContext: Any?): HealthDataSource = IosHealthKitSource()
