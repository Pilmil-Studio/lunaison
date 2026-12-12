package fr.lunaison.ui

import fr.lunaison.core.cycle.CycleConfig
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.withSituation
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.Situation
import kotlinx.datetime.LocalDate
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.minusDays

/** Les six écrans de l'accueil, dans l'ordre. */
enum class OnboardingStep { WELCOME, AGE, SITUATION, CYCLE, LOCK, REMINDERS }

/**
 * Ce que l'accueil a recueilli. [situation] vaut null quand rien n'a été répondu et qu'une situation existe déjà
 * (accueil rouvert depuis les réglages) : elle n'est alors pas touchée.
 * [pregnancyLmp] accompagne [Situation.PREGNANT], [postpartumSince] accompagne [Situation.POSTPARTUM].
 */
data class OnboardingResult(
    val baseline: Baseline,
    val situation: Situation? = null,
    val pregnancyLmp: LocalDate? = null,
    val postpartumSince: LocalDate? = null,
)

/**
 * Logique pure de l'accueil du premier lancement : enchaînement des écrans, valeurs proposées, réglage final.
 * Séparée de l'écran pour être testée sans téléphone.
 */
object OnboardingFlow {

    /** Valeurs affichées au départ des réglages, et employées par le moteur quand la personne répond « je ne sais pas ». */
    const val DEFAULT_CYCLE_LENGTH = CycleConfig.DEFAULT_CYCLE_LENGTH
    const val DEFAULT_PERIOD_LENGTH = CycleConfig.DEFAULT_PERIOD_LENGTH

    const val MIN_CYCLE_LENGTH = 18
    const val MAX_CYCLE_LENGTH = 60
    const val MIN_PERIOD_LENGTH = 2
    const val MAX_PERIOD_LENGTH = 10

    /** Date des dernières règles proposée : pas plus de 120 jours en arrière. */
    const val MAX_LAST_PERIOD_AGE_DAYS = 120L

    /**
     * L'accueil ne s'affiche qu'une fois : tant que le réglage `onboarded` n'est pas posé.
     * Une mise à jour de l'appli conserve ce réglage, donc les personnes qui ont déjà des données ne le revoient pas.
     */
    fun shouldShow(onboarded: Boolean): Boolean = !onboarded

    /**
     * L'écran « Votre cycle habituel » n'a pas de sens avec un historique déjà là (import), pendant une grossesse
     * ni avec une contraception en continu (aucune règle attendue).
     */
    fun skipsCycleScreen(hasHistory: Boolean, situation: Situation?): Boolean =
        hasHistory || situation == Situation.PREGNANT || situation == Situation.CONTINUOUS_CONTRACEPTION ||
            situation == Situation.JOURNAL_ONLY

    /** Écran suivant, ou null après le dernier. L'écran du cycle est sauté selon [skipsCycleScreen]. */
    fun next(step: OnboardingStep, hasHistory: Boolean, situation: Situation? = null): OnboardingStep? {
        val following = OnboardingStep.entries.getOrNull(step.ordinal + 1) ?: return null
        return if (following == OnboardingStep.CYCLE && skipsCycleScreen(hasHistory, situation)) next(following, hasHistory, situation) else following
    }

    /** Écran précédent, ou null depuis le premier. */
    fun previous(step: OnboardingStep, hasHistory: Boolean, situation: Situation? = null): OnboardingStep? {
        val before = OnboardingStep.entries.getOrNull(step.ordinal - 1) ?: return null
        return if (before == OnboardingStep.CYCLE && skipsCycleScreen(hasHistory, situation)) previous(before, hasHistory, situation) else before
    }

    /**
     * « Passer » n'est proposé qu'une fois l'âge indiqué : il règle les repères du cycle et l'accès au partage.
     * Le premier écran a son propre bouton « Commencer ».
     */
    fun canSkip(step: OnboardingStep, ageAnswered: Boolean): Boolean = when (step) {
        OnboardingStep.WELCOME -> false
        OnboardingStep.AGE -> ageAnswered
        else -> true
    }

    fun clampCycleLength(days: Int): Int = days.coerceIn(MIN_CYCLE_LENGTH, MAX_CYCLE_LENGTH)
    fun clampPeriodLength(days: Int): Int = days.coerceIn(MIN_PERIOD_LENGTH, MAX_PERIOD_LENGTH)

    /** Dernières règles : ni dans le futur, ni plus de [MAX_LAST_PERIOD_AGE_DAYS] jours en arrière. */
    fun isSelectableLastPeriod(date: LocalDate, today: LocalDate): Boolean =
        !date.isAfter(today) && date.isAfter(today.minusDays(MAX_LAST_PERIOD_AGE_DAYS))

    /**
     * Réglage enregistré à la fin. Une réponse « je ne sais pas » ou un écran passé (null) ne remplace jamais
     * ce qui est déjà connu : historique importé, ou réglage d'une personne qui rouvre l'accueil depuis les réglages.
     */
    fun finalBaseline(
        existing: Baseline,
        ageGroup: AgeGroup?,
        lastPeriodStart: LocalDate?,
        usualCycleLength: Int?,
        usualPeriodLength: Int?,
    ): Baseline = Baseline(
        ageGroup = ageGroup ?: existing.ageGroup,
        lastPeriodStart = lastPeriodStart ?: existing.lastPeriodStart,
        usualCycleLength = usualCycleLength ?: existing.usualCycleLength,
        usualPeriodLength = usualPeriodLength ?: existing.usualPeriodLength,
    )

    /**
     * Réglages enregistrés à la fin de l'accueil : l'accueil est terminé, le réglage de départ est posé, puis la
     * situation pilote les drapeaux du moteur ([withSituation]). Une grossesse ou un post-partum sans date n'a pas de
     * sens (l'accueil la demande) : sans date, ni dans la réponse ni déjà enregistrée, la situation reste « Je préfère
     * ne pas dire ».
     */
    fun finalSettings(settings: AppSettings, result: OnboardingResult): AppSettings {
        val base = settings.copy(onboarded = true, baseline = result.baseline)
        val situation = result.situation ?: return base
        val hasDate = when (situation) {
            Situation.PREGNANT -> (result.pregnancyLmp ?: settings.pregnancyLmpDate) != null
            Situation.POSTPARTUM -> (result.postpartumSince ?: settings.postpartumSince) != null
            else -> true
        }
        if (!hasDate) return base.withSituation(Situation.UNSPECIFIED)
        return base.withSituation(situation, result.pregnancyLmp, result.postpartumSince)
    }
}
