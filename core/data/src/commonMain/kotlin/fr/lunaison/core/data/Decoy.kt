package fr.lunaison.core.data

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.random.Random

/*
 * Code PIN leurre : l'appli s'ouvre normalement, mais sur un jeu de données factice tenu EN MÉMOIRE.
 * Rien n'est écrit sur le disque, les vraies données et les autres profils restent hors de portée, et tout
 * disparaît au verrouillage suivant ou à l'arrêt du processus.
 */

/** Une session de leurre : son dépôt (base en mémoire) et la fermeture de cette base. */
class DecoySession(val repository: LunaisonRepository, private val store: SecondaryStore) {
    fun close() = store.close()
}

/**
 * Forme d'un historique factice : durées des cycles terminés (du plus ancien au plus récent) et nombre de jours
 * écoulés depuis le début des règles les plus récentes.
 */
data class SyntheticHistory(val cycleLengths: List<Int>, val daysSinceLastPeriod: Int) {
    init {
        require(cycleLengths.all { it in 21..45 }) { "Durées de cycle hors plage" }
        require(daysSinceLastPeriod in 1..45) { "Écart hors plage" }
    }
}

/** Jeu de données factice : quelques cycles réguliers et neutres, sans note ni poids. */
object DecoyData {
    /** Forme par défaut, utilisée seulement quand aucun code leurre ne permet d'en dériver une propre à l'appareil. */
    internal val DEFAULT_HISTORY = SyntheticHistory(listOf(28, 30, 29, 28), daysSinceLastPeriod = 12)

    /** Ancien nom gardé pour les tests : durées de la forme par défaut. */
    internal val CYCLE_LENGTHS = DEFAULT_HISTORY.cycleLengths

    private const val PERIOD_DAYS = 5

    private val flows = listOf(Flow.MEDIUM, Flow.MEDIUM, Flow.MEDIUM, Flow.LIGHT, Flow.LIGHT)

    /**
     * Forme du leurre propre à un code leurre. Elle dépend de l'empreinte du code, secrète et stable : deux ouvertures
     * du leurre sur un même téléphone montrent la même histoire, mais elle diffère d'un appareil à l'autre et de la
     * démonstration publique. Le leurre ne peut donc pas être reconnu en le comparant à un autre téléphone.
     */
    fun historyFor(decoyPinHash: String?): SyntheticHistory {
        if (decoyPinHash.isNullOrEmpty()) return DEFAULT_HISTORY
        var hash = FNV_OFFSET
        for (c in decoyPinHash) hash = (hash xor c.code.toLong()) * FNV_PRIME
        val random = Random(hash)
        return SyntheticHistory(
            cycleLengths = List(4) { random.nextInt(26, 33) },
            daysSinceLastPeriod = random.nextInt(4, 21),
        )
    }

    /** Premier jour de chaque règle, de la plus ancienne à la plus récente. */
    internal fun periodStarts(today: LocalDate, history: SyntheticHistory = DEFAULT_HISTORY): List<LocalDate> {
        val last = today.minusDays(history.daysSinceLastPeriod.toLong())
        val starts = mutableListOf(last)
        for (length in history.cycleLengths.asReversed()) starts += starts.last().minusDays(length.toLong())
        return starts.asReversed()
    }

    fun logs(today: LocalDate): List<DayLog> = logs(today, DEFAULT_HISTORY)

    /** Générateur pur, partagé avec la démonstration : seules les formes diffèrent. */
    fun logs(today: LocalDate, history: SyntheticHistory): List<DayLog> =
        periodStarts(today, history).flatMapIndexed { index, start ->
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
    fun settings(today: LocalDate, global: AppSettings): AppSettings {
        val history = historyFor(global.decoyPinHash)
        return AppSettings(
            onboarded = true,
            baseline = Baseline(
                ageGroup = AgeGroup.ADULT,
                lastPeriodStart = periodStarts(today, history).last(),
                usualCycleLength = (history.cycleLengths.sum() + history.cycleLengths.size / 2) / history.cycleLengths.size,
                usualPeriodLength = PERIOD_DAYS,
            ),
            themePalette = global.themePalette,
            pinHash = global.pinHash,
        )
    }

    /** Remplit un dépôt vide avec le jeu factice propre au code leurre. */
    suspend fun seed(repository: LunaisonRepository, today: LocalDate, global: AppSettings) {
        logs(today, historyFor(global.decoyPinHash)).forEach { repository.save(it) }
        repository.updateSettings { settings(today, global) }
    }

    private const val FNV_OFFSET = -3750763034362895579L
    private const val FNV_PRIME = 1099511628211L
}
