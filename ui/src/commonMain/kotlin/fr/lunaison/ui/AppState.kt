package fr.lunaison.ui

import fr.lunaison.core.cycle.AlertKind
import fr.lunaison.core.cycle.Anticipation
import fr.lunaison.core.cycle.CycleAlerts
import fr.lunaison.core.cycle.CycleAnalyzer
import fr.lunaison.core.cycle.CycleInsights
import fr.lunaison.core.cycle.CycleRecap
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.IrregularCycleGuide
import fr.lunaison.core.cycle.RecordedBleeding
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.Profile
import fr.lunaison.core.model.DayLog
import kotlinx.datetime.LocalDate
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.minusYears

/** Ce que les écrans affichent, calculé à partir des données enregistrées. */
data class AppState(
    val today: LocalDate,
    val logs: List<DayLog>,
    val settings: AppSettings,
    val cycle: CycleState,
    val alerts: List<AlertKind>,
    /** Bilan du cycle qui vient de finir, tant qu'il n'a pas été masqué. */
    val recap: CycleRecap? = null,
    /** Ce qui revient d'habitude dans la phase qui commence bientôt. */
    val anticipation: Anticipation? = null,
    /**
     * États estimés des cycles des partenaires suivi(e)s par QR Code ou SMS. Le cycle est absent quand le code ne
     * transporte pas de règles (plage seule, pause, grossesse) : il n'y a alors rien à recalculer.
     */
    val followedPartnerCycles: List<Pair<fr.lunaison.core.model.PartnerSnapshot, CycleState.Known?>> = emptyList(),
    /** Indices correspondants dans [AppSettings.followedPartners] (après filtrage des entrées invalides). */
    val followedPartnerRawIndices: List<Int> = emptyList(),
    /** Tous les profils de ce téléphone (le principal en tête). Un seul élément : pas de sélecteur. */
    val profiles: List<Profile> = emptyList(),
    val activeProfileId: String = Profile.MAIN_ID,
    val recordedBleeding: RecordedBleeding? = null,
    /** Aide quotidienne du mode irrégulier, présente avec [recordedBleeding]. */
    val irregularGuide: IrregularCycleGuide? = null,
    val profileLocked: Boolean = false,
) {
    /**
     * Le cycle à projeter (phase, prévisions, fenêtre fertile) : rien pendant la pause des prévisions, qui couvre
     * la grossesse et l'attente du retour des règles. [cycle] garde l'historique, sans projection.
     */
    val predictedCycle: CycleState get() = if (settings.pausePredictions) CycleState.Unknown else cycle
    val predictedKnown: CycleState.Known? get() = predictedCycle as? CycleState.Known

    val followedPartnerCycle: CycleState.Known? get() = followedPartnerCycles.firstOrNull()?.second

    val activeProfile: Profile? get() = profiles.firstOrNull { it.id == activeProfileId }

    /** Le sélecteur de profil n'apparaît que s'il y a au moins deux profils. */
    val hasSeveralProfiles: Boolean get() = profiles.size >= 2

    /** Prénom du profil actif à mentionner dans un export, seulement s'il y a plusieurs profils. */
    val exportProfileName: String? get() = if (hasSeveralProfiles) activeProfile?.name else null
    fun logFor(date: LocalDate): DayLog = logs.firstOrNull { it.date == date } ?: DayLog(date)

    fun rawPartnerIndex(filteredIndex: Int): Int =
        followedPartnerRawIndices.getOrElse(filteredIndex) { filteredIndex }

    companion object {
        fun compute(
            logs: List<DayLog>,
            settings: AppSettings,
            today: LocalDate,
            profiles: List<Profile> = emptyList(),
            activeProfileId: String = Profile.MAIN_ID,
        ): AppState {
            val cycle = CycleAnalyzer.analyze(logs, settings.baseline, today, settings.irregularCyclesMode)
            val known = cycle as? CycleState.Known
            val pregnancyLmp = settings.pregnancyLmpDate?.takeIf { settings.pregnancyMode }
            // En grossesse, seules les alertes de grossesse comptent : jamais celles du cycle.
            val alerts = if (pregnancyLmp != null) {
                CycleAlerts.evaluatePregnancy(pregnancyLmp, logs, today).filterNot { settings.isDismissed(it, today) }
            } else if (settings.pausePredictions) {
                emptyList()
            } else {
                known
                    ?.let { CycleAlerts.evaluate(it, settings.baseline.ageGroup, logs) }
                    .orEmpty()
                    .filterNot { settings.irregularCyclesMode && (it == AlertKind.IRREGULAR || it == AlertKind.CYCLE_LENGTH || it == AlertKind.PCOS_SIGNS) }
                    .filterNot { settings.isDismissed(it, today) }
            }
            val recap = if (settings.pausePredictions) {
                null
            } else {
                known
                    ?.let { CycleInsights.recap(logs, it, settings.baseline.ageGroup) }
                    ?.takeIf { it.record.start != settings.recapSeen }
            }
            val anticipation = if (settings.pausePredictions) null else known?.let { CycleInsights.anticipation(logs, it) }
            // Un snapshot persisté illisible ne doit jamais provoquer une boucle de plantage au démarrage.
            val followedPartnerResults = settings.followedPartners.mapIndexedNotNull { rawIndex, snap ->
                runCatching {
                    if (!snap.isPlausible(today)) return@runCatching null
                    if (snap.mode != fr.lunaison.core.model.PartnerMode.CYCLE) return@runCatching rawIndex to (snap to null)
                    val partnerCycle = (CycleAnalyzer.analyze(snap.toDayLogs(), snap.toBaseline(), today) as? CycleState.Known)
                        ?.takeIf { known ->
                            known.dayOfCycle in 1..365 && !known.lastStart.isBefore(today.minusYears(3)) && !known.lastStart.isAfter(today)
                        }
                    partnerCycle?.let { rawIndex to (snap to it) }
                }.getOrNull()
            }
            val followedPartnerCycles = followedPartnerResults.map { it.second }
            val followedPartnerRawIndices = followedPartnerResults.map { it.first }
            val recordedBleeding = if (settings.irregularCyclesMode && !settings.pausePredictions && !settings.pregnancyMode) {
                RecordedBleeding.summarize(logs, today)
            } else {
                null
            }
            val irregularGuide = recordedBleeding?.let { IrregularCycleGuide.build(logs, today) }
            return AppState(
                today, logs, settings, cycle, alerts, recap, anticipation, followedPartnerCycles, followedPartnerRawIndices, profiles, activeProfileId,
                recordedBleeding, irregularGuide,
            )
        }
    }
}
