package fr.lunaison.core.data

import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import kotlinx.datetime.LocalDate
import kotlin.math.roundToInt

/**
 * Importe les exports XML d'Apple Santé (`export.xml`) en lecture séquentielle (sans parseur DOM/DTD).
 * Extrait uniquement : flux menstruel, saignements intermenstruels, température basale (°C ou °F) et glaire cervicale.
 */
object AppleHealthImporter {

    private const val MENSTRUAL_FLOW = "HKCategoryTypeIdentifierMenstrualFlow"
    private const val INTERMENSTRUAL_BLEEDING = "HKCategoryTypeIdentifierIntermenstrualBleeding"
    private const val BASAL_TEMP = "HKQuantityTypeIdentifierBasalBodyTemperature"
    private const val CERVICAL_MUCUS = "HKCategoryTypeIdentifierCervicalMucusQuality"

    private val RECORD_START = Regex("""<Record\b""")
    private val ATTR_REGEX = Regex("""([A-Za-z_][A-Za-z0-9_]*)\s*=\s*"([^"]*)"""")

    /** Indique si le texte ressemble à un export XML d'Apple Santé. */
    fun isAppleHealthXml(content: String): Boolean {
        val head = content.trimStart('\uFEFF').take(4096)
        return head.contains("<HealthData") ||
            head.contains(MENSTRUAL_FLOW) ||
            head.contains(INTERMENSTRUAL_BLEEDING) ||
            head.contains(BASAL_TEMP) ||
            head.contains(CERVICAL_MUCUS)
    }

    /** Analyse un export XML Apple Santé et renvoie les [DayLog] triés ainsi que le nombre d'éléments illisibles ignorés. */
    fun parse(content: String): Pair<List<DayLog>, Int> {
        val clean = content.removePrefix("\uFEFF")
        val flows = mutableMapOf<LocalDate, Flow>()
        val temps = mutableMapOf<LocalDate, Float>()
        val mucus = mutableMapOf<LocalDate, CervicalMucus>()
        var skipped = 0

        var searchFrom = 0
        while (searchFrom < clean.length) {
            val match = RECORD_START.find(clean, searchFrom) ?: break
            val tagEnd = clean.indexOf('>', match.range.last + 1)
            if (tagEnd < 0) break
            val attrsText = clean.substring(match.range.last + 1, tagEnd)
            searchFrom = tagEnd + 1

            val attrs = mutableMapOf<String, String>()
            for (m in ATTR_REGEX.findAll(attrsText)) {
                attrs[m.groupValues[1]] = m.groupValues[2]
            }
            val type = attrs["type"] ?: continue
            if (type != MENSTRUAL_FLOW && type != INTERMENSTRUAL_BLEEDING && type != BASAL_TEMP && type != CERVICAL_MUCUS) {
                continue
            }
            val date = parseAppleDate(attrs["startDate"])
            if (date == null) {
                skipped++
                continue
            }
            val rawValue = attrs["value"].orEmpty()
            when (type) {
                MENSTRUAL_FLOW -> {
                    val flow = parseMenstrualFlow(rawValue) ?: continue
                    val existing = flows[date]
                    if (existing == null || flow.ordinal > existing.ordinal) flows[date] = flow
                }
                INTERMENSTRUAL_BLEEDING -> {
                    if (date !in flows) flows[date] = Flow.SPOTTING
                }
                BASAL_TEMP -> {
                    val c = parseTemperatureCelsius(rawValue, attrs["unit"].orEmpty())
                    if (c == null) skipped++ else temps[date] = c
                }
                CERVICAL_MUCUS -> {
                    parseMucus(rawValue)?.let { mucus[date] = it }
                }
            }
        }

        val allDates = (flows.keys + temps.keys + mucus.keys).sorted()
        val logs = allDates.map { date ->
            DayLog(
                date = date,
                flow = flows[date],
                basalTemperature = temps[date],
                mucus = mucus[date],
            )
        }.filter { !it.isEmpty }
        return logs to skipped
    }

    /** Produit un aperçu non destructif ; lève [UnreadableImportException] ou [NothingToImportException]. */
    fun toPreview(content: String): ImportPreview {
        if (!isAppleHealthXml(content)) throw UnreadableImportException("Export Apple Santé non reconnu")
        val (logs, skipped) = parse(content)
        if (logs.isEmpty()) throw NothingToImportException("Aucune donnée de cycle trouvée dans l'export Apple Santé")
        return ImportPreview.of(ImportSource.APPLE_HEALTH, logs, skippedCount = skipped)
    }

    private fun parseAppleDate(raw: String?): LocalDate? {
        if (raw.isNullOrBlank() || raw.length < 10) return null
        return runCatching { LocalDate.parse(raw.take(10)) }.getOrNull()
    }

    private fun parseMenstrualFlow(raw: String): Flow? {
        val v = raw.lowercase()
        return when {
            v.contains("none") -> null
            v.contains("heavy") -> Flow.HEAVY
            v.contains("medium") -> Flow.MEDIUM
            v.contains("light") -> Flow.LIGHT
            v.contains("unspecified") -> Flow.MEDIUM
            else -> null
        }
    }

    private fun parseTemperatureCelsius(raw: String, unit: String): Float? {
        val num = raw.trim().replace(',', '.').toFloatOrNull() ?: return null
        val isFahrenheit = unit.contains('F', ignoreCase = true)
        val celsius = if (isFahrenheit) (num - 32f) * 5f / 9f else num
        if (celsius !in 34.0f..42.0f) return null
        return (celsius * 10f).roundToInt() / 10f
    }

    private fun parseMucus(raw: String): CervicalMucus? {
        val v = raw.lowercase()
        return when {
            v.contains("eggwhite") || v.contains("watery") -> CervicalMucus.EGG_WHITE
            v.contains("creamy") -> CervicalMucus.CREAMY
            v.contains("sticky") -> CervicalMucus.STICKY
            v.contains("dry") -> CervicalMucus.DRY
            else -> null
        }
    }
}
