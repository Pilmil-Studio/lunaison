package fr.lunaison.ui

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.IntimacyKind
import fr.lunaison.core.model.Libido
import kotlinx.datetime.LocalDate
import fr.lunaison.core.model.MedicationKind
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.MucusFeeling
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.PillStatus
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.Wellbeing

/**
 * Garde le brouillon de saisie quand l'activité est recréée (rotation, taille de police, thème). Un brouillon que
 * [keep] écarte n'est pas conservé : il repart de la base, qui a pu changer entre-temps (action de notification).
 */
internal fun dayLogSaver(keep: (DayLog) -> Boolean): Saver<DayLog, Any> = listSaver(
    save = { log ->
        if (!keep(log)) emptyList() else listOf(
            log.date.toString(),
            log.flow?.name.orEmpty(),
            log.pain?.name.orEmpty(),
            log.symptoms.joinToString(",") { it.name },
            log.moods.joinToString(",") { it.name },
            log.note,
            log.medicationTaken.toString(),
            log.pillStatus?.name.orEmpty(),
            log.medications.joinToString(",") { it.name },
            log.weight?.toString().orEmpty(),
            log.intimacy.joinToString(",") { it.name },
            log.libido?.name.orEmpty(),
            log.mucus?.name.orEmpty(),
            log.basalTemperature?.toString().orEmpty(),
            log.tags.joinToString(",") { it.name },
            log.wellbeing.entries.joinToString(",") { (metric, score) -> "${metric.name}=$score" },
            log.mucusFeeling?.name.orEmpty(),
        )
    },
    restore = { saved ->
        DayLog(
            date = LocalDate.parse(saved[0]),
            flow = enumOrNull<Flow>(saved[1]),
            pain = enumOrNull<Pain>(saved[2]),
            symptoms = enumSet<Symptom>(saved[3]),
            moods = enumSet<Mood>(saved[4]),
            note = saved[5],
            medicationTaken = saved[6].toBoolean(),
            pillStatus = enumOrNull<PillStatus>(saved[7]),
            medications = enumSet<MedicationKind>(saved[8]),
            weight = saved[9].toFloatOrNull(),
            intimacy = enumSet<IntimacyKind>(saved[10]),
            libido = enumOrNull<Libido>(saved[11]),
            mucus = enumOrNull<CervicalMucus>(saved[12]),
            mucusFeeling = saved.getOrNull(16)?.let { enumOrNull<MucusFeeling>(it) },
            basalTemperature = saved[13].toFloatOrNull(),
            tags = enumSet<DayTag>(saved[14]),
            wellbeing = saved.getOrNull(15).orEmpty().split(",").mapNotNull { token ->
                val metric = enumOrNull<Wellbeing>(token.substringBefore('=')) ?: return@mapNotNull null
                val score = token.substringAfter('=').toIntOrNull()?.takeIf { it in 1..5 } ?: return@mapNotNull null
                metric to score
            }.toMap(),
        )
    },
)

private inline fun <reified E : Enum<E>> enumOrNull(name: String): E? = enumValues<E>().firstOrNull { it.name == name }

private inline fun <reified E : Enum<E>> enumSet(names: String): Set<E> =
    names.split(",").mapNotNull { enumOrNull<E>(it) }.toSet()
