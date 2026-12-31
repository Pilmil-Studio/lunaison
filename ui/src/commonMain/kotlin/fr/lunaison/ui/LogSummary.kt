package fr.lunaison.ui

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.IntimacyKind
import fr.lunaison.core.model.MedicationKind
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.tr

/** Résumés d'une ligne des sections repliées de la saisie : « Ventre gonflé, fatigue » ou « Rien de noté ». */

internal fun nothingLogged(): String =
    tr("Rien de noté", "Nothing logged", pl = "Nic nie zapisano", uk = "Нічого не записано", es = "Nada anotado", de = "Nichts eingetragen")

/** Les valeurs séparées par des virgules, la première avec sa majuscule, les suivantes en minuscules (l'allemand garde celle de ses noms). */
internal fun joinSummary(items: List<String>): String {
    if (items.isEmpty()) return nothingLogged()
    return items.mapIndexed { i, s -> if (i == 0) s else ReportText.inline(s) }.joinToString(", ")
}

internal fun flowSummary(log: DayLog) = joinSummary(listOfNotNull(log.flow?.label))

internal fun painSummary(log: DayLog) = joinSummary(listOfNotNull(log.pain?.label))

internal fun symptomsSummary(log: DayLog) = joinSummary(Symptom.entries.filter { it in log.symptoms }.map { it.label })

internal fun tagsSummary(log: DayLog) = joinSummary(DayTag.entries.filter { it.painGroup == null && it in log.tags }.map { it.label })

internal fun moodsSummary(log: DayLog) = joinSummary(Mood.entries.filter { it in log.moods }.map { it.label })

internal fun mucusSummary(log: DayLog) = joinSummary(listOfNotNull(log.mucusFeeling?.label, log.mucus?.label))

internal fun pillSummary(log: DayLog) = joinSummary(listOfNotNull(log.pillStatus?.label))

internal fun intimacySummary(log: DayLog) = joinSummary(
    IntimacyKind.entries.filter { it in log.intimacy }.map { it.label } + listOfNotNull(log.libido?.label),
)

/** Poids et température basale (les médicaments ont leur propre section). */
// Pas de joinSummary ici : sa mise en minuscule écrirait « °c ».
internal fun measuresSummary(log: DayLog): String {
    val items = listOfNotNull(
        log.weight?.let { "${ReportText.decimal(it.toDouble())} kg" },
        log.basalTemperature?.let { "${ReportText.decimal(it.toDouble())} °C" },
    )
    return if (items.isEmpty()) nothingLogged() else items.joinToString(", ")
}

internal fun medicationsSummary(log: DayLog) = joinSummary(MedicationKind.entries.filter { it in log.medications }.map { it.label })

internal fun noteSummary(log: DayLog): String =
    if (log.note.isBlank()) nothingLogged() else log.note.trim().lineSequence().first()

internal fun hasMeasures(log: DayLog) = log.weight != null || log.basalTemperature != null
