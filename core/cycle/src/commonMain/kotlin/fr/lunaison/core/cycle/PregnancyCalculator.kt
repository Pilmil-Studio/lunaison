package fr.lunaison.core.cycle

import fr.lunaison.core.model.Language
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/**
 * Convention du terme, c'est-à-dire du nombre de jours entre la date des dernières règles (DDR) et la date prévue
 * d'accouchement (DPA).
 *
 * - France : « En France, la DPA est fixée par convention à 41 semaines d'aménorrhée », soit DDR + 287 jours
 *   (sante.fr, https://www.sante.fr/node/1068443).
 * - Ailleurs : 40 semaines d'aménorrhée, soit DDR + 280 jours (règle de Naegele).
 */
enum class TermConvention(val termDays: Long) {
    FRANCE_41_SA(287L),
    STANDARD_40_WEEKS(280L),
    ;

    companion object {
        fun forLanguage(language: Language): TermConvention =
            if (language == Language.FR) FRANCE_41_SA else STANDARD_40_WEEKS

        /** La convention française quand l'appli est en français, la convention standard sinon. */
        fun forCurrentLanguage(): TermConvention = forLanguage(Language.current())
    }
}

/**
 * État calculé d'une grossesse à partir de la DDR.
 * [weeksSA] et [daysSA] : semaines et jours d'aménorrhée révolus ; [weeksSG] : semaines de grossesse (SA - 2).
 */
data class PregnancyStatus(
    val weeksSA: Int,
    val daysSA: Int,
    val weeksSG: Int,
    val trimester: Int,
    val estimatedDueDate: LocalDate,
    val daysUntilDue: Int,
    /** Vrai quand la date du jour est après la date prévue d'accouchement. */
    val isPastDue: Boolean,
    val convention: TermConvention,
    val lmpDate: LocalDate,
)

/** Repères du suivi médical français (voir [PregnancyCalculator.milestones]). */
enum class MilestoneKind {
    DECLARATION,
    ULTRASOUND_1,
    ULTRASOUND_2,
    ULTRASOUND_3,
    STREPTOCOCCUS_B,
    MATERNITY_LEAVE,
}

/** Un repère daté : la fenêtre va de [start] à [end], bornes comprises (un seul jour si elles sont égales). */
data class PregnancyMilestone(val kind: MilestoneKind, val start: LocalDate, val end: LocalDate)

object PregnancyCalculator {
    /** Au-delà de 45 SA (315 jours), la date saisie n'est plus plausible : le suivi s'arrête. */
    const val MAX_TRACKED_DAYS = 315L

    private const val WEEK = 7L

    /** Congé maternité pour un 1er ou 2e enfant : 6 semaines avant la date prévue (16 semaines au total). */
    private const val MATERNITY_LEAVE_WEEKS_BEFORE = 6L

    /** Statut au jour [today], ou null si la DDR est dans le futur ou plus ancienne que 45 SA. */
    fun calculate(lmpDate: LocalDate, today: LocalDate, convention: TermConvention): PregnancyStatus? {
        val elapsed = lmpDate.daysUntil(today).toLong()
        if (elapsed < 0 || elapsed > MAX_TRACKED_DAYS) return null

        val weeksSA = (elapsed / WEEK).toInt()
        val daysSA = (elapsed % WEEK).toInt()
        val weeksSG = (weeksSA - 2).coerceAtLeast(0)
        // T1 : 0 SA à 13 SA + 6 j ; T2 : 14 SA à 27 SA + 6 j ; T3 : à partir de 28 SA (MSD Manuals).
        val trimester = when {
            weeksSA < 14 -> 1
            weeksSA < 28 -> 2
            else -> 3
        }
        val dueDate = lmpDate.plusDays(convention.termDays)

        return PregnancyStatus(
            weeksSA = weeksSA,
            daysSA = daysSA,
            weeksSG = weeksSG,
            trimester = trimester,
            estimatedDueDate = dueDate,
            daysUntilDue = today.daysUntil(dueDate).coerceAtLeast(0),
            isPastDue = today.isAfter(dueDate),
            convention = convention,
            lmpDate = lmpDate,
        )
    }

    /** La DDR saisie est plausible : entre aujourd'hui moins 315 jours et aujourd'hui. */
    fun isPlausibleLmp(lmpDate: LocalDate, today: LocalDate): Boolean =
        !lmpDate.isAfter(today) && !lmpDate.isBefore(today.minusDays(MAX_TRACKED_DAYS))

    /** DDR déduite d'une date prévue d'accouchement (par exemple donnée par l'échographie), selon la même convention. */
    fun lmpFromDueDate(dueDate: LocalDate, convention: TermConvention): LocalDate =
        dueDate.minusDays(convention.termDays)

    /**
     * Repères du suivi en France, seulement avec [TermConvention.FRANCE_41_SA] (liste vide sinon), triés par date.
     * Fenêtres exprimées en SA, la dernière semaine de chaque fenêtre comprise.
     *
     * Sources :
     * - HAS, suivi et accompagnement des grossesses normales :
     *   https://www.has-sante.fr/jcms/c_547976/fr/suivi-et-accompagnement-des-grossesses-normales
     * - service-public, déclaration de grossesse : https://www.service-public.gouv.fr/particuliers/vosdroits/R41832
     * - service-public, congé de maternité : https://www.service-public.gouv.fr/particuliers/vosdroits/F2265
     */
    fun milestones(lmpDate: LocalDate, convention: TermConvention): List<PregnancyMilestone> {
        if (convention != TermConvention.FRANCE_41_SA) return emptyList()
        fun window(kind: MilestoneKind, fromSA: Int, toSA: Int) = PregnancyMilestone(
            kind,
            lmpDate.plusDays(fromSA * WEEK),
            lmpDate.plusDays(toSA * WEEK + (WEEK - 1)),
        )
        val leave = lmpDate.plusDays(convention.termDays - MATERNITY_LEAVE_WEEKS_BEFORE * WEEK)
        return listOf(
            // Avant la fin de la 14e SA : on retient la veille de 14 SA + 0 (13 SA + 6 j), la lecture la plus prudente.
            PregnancyMilestone(MilestoneKind.DECLARATION, lmpDate, lmpDate.plusDays(14 * WEEK - 1)),
            // 1re échographie : 11 SA à 13 SA + 6 j.
            window(MilestoneKind.ULTRASOUND_1, 11, 13),
            // 2e échographie : 20 à 25 SA ; 3e : 30 à 35 SA ; dépistage du streptocoque B : 35 à 38 SA.
            window(MilestoneKind.ULTRASOUND_2, 20, 25),
            window(MilestoneKind.ULTRASOUND_3, 30, 35),
            window(MilestoneKind.STREPTOCOCCUS_B, 35, 38),
            PregnancyMilestone(MilestoneKind.MATERNITY_LEAVE, leave, leave),
        ).sortedWith(compareBy({ it.start }, { it.end }))
    }

    /**
     * Prochain repère non dépassé (sa fin n'est pas avant [today]), ou null. Un repère dont la fenêtre est ouverte
     * passe avant un repère à venir ; à fenêtres ouvertes, celui qui finit le plus tôt, puis le plus récemment ouvert ;
     * parmi les repères à venir, celui qui commence le plus tôt.
     */
    fun nextMilestone(lmpDate: LocalDate, convention: TermConvention, today: LocalDate): PregnancyMilestone? =
        milestones(lmpDate, convention)
            .filter { !it.end.isBefore(today) }
            .sortedWith(
                compareBy<PregnancyMilestone>(
                    { if (it.start.isAfter(today)) 1 else 0 },
                    { if (it.start.isAfter(today)) it.start.toEpochDays() else it.end.toEpochDays() },
                    { -it.start.toEpochDays() },
                ),
            )
            .firstOrNull()
}
