package fr.lunaison.core.data

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate

/*
 * Code PIN leurre : l'appli s'ouvre normalement, mais sur un jeu de données factice tenu EN MÉMOIRE.
 * Rien n'est écrit sur le disque, les vraies données et les autres profils restent hors de portée, et tout
 * disparaît au verrouillage suivant ou à l'arrêt du processus.
 */

/** Une session de leurre : son dépôt (base en mémoire) et la fermeture de cette base. */
class DecoySession(val repository: LunaisonRepository, private val store: SecondaryStore) {
    fun close() = store.close()
}

/** Jeu de données factice : quelques cycles réguliers et neutres, sans note ni poids. */
object DecoyData {
    /** Durées des 4 cycles terminés, du plus ancien au plus récent ; les règles les plus récentes ouvrent le cycle en cours. */
    internal val CYCLE_LENGTHS = listOf(28, 30, 29, 28)

    /** Les règles les plus récentes ont commencé 12 jours avant la date du jour. */
    internal const val DAYS_SINCE_LAST_PERIOD = 12L

    private const val PERIOD_DAYS = 5

    private val flows = listOf(Flow.MEDIUM, Flow.MEDIUM, Flow.MEDIUM, Flow.LIGHT, Flow.LIGHT)

    /** Premier jour de chaque règle, de la plus ancienne à la plus récente. */
    internal fun periodStarts(today: LocalDate, lengths: List<Int> = CYCLE_LENGTHS): List<LocalDate> {
        val last = today.minusDays(DAYS_SINCE_LAST_PERIOD)
        val starts = mutableListOf(last)
        for (length in lengths.asReversed()) starts += starts.last().minusDays(length.toLong())
        return starts.asReversed()
    }

    fun logs(today: LocalDate): List<DayLog> = logs(today, CYCLE_LENGTHS)

    fun logs(today: LocalDate, cycleLengths: List<Int>): List<DayLog> =
        periodStarts(today, cycleLengths).flatMapIndexed { index, start ->
            (0 until PERIOD_DAYS).map { day ->
                // Une douleur légère le premier jour de quelques règles seulement.
                val pain = if (day == 0 && index % 2 == 1) Pain.MILD else null
                DayLog(date = start.plusDays(day), flow = flows[day], pain = pain)
            }
        }

    /**
     * Réglages du leurre : par défaut, accueil passé. Le thème est celui de la vraie appli et [pinHash] celui du vrai
     * code (copié en mémoire seulement) pour que les réglages de verrouillage s'affichent comme « activé ».
     */
    fun settings(today: LocalDate, global: AppSettings): AppSettings = AppSettings(
        onboarded = true,
        baseline = Baseline(
            ageGroup = AgeGroup.ADULT,
            lastPeriodStart = periodStarts(today).last(),
            usualCycleLength = 29,
            usualPeriodLength = PERIOD_DAYS,
        ),
        themePalette = global.themePalette,
        pinHash = global.pinHash,
    )

    /** Remplit un dépôt vide avec le jeu factice. */
    suspend fun seed(repository: LunaisonRepository, today: LocalDate, global: AppSettings) {
        logs(today).forEach { repository.save(it) }
        repository.updateSettings { settings(today, global) }
    }
}
