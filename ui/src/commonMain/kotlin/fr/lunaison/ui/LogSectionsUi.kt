package fr.lunaison.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.Profile
import fr.lunaison.core.data.chosenLogSections
import fr.lunaison.core.data.withDefaultLogSections
import fr.lunaison.core.data.withLogSection
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.LogSection

/*
 * « Choisir ce que je note » : textes, titre de la saisie et fenêtre de choix des sections.
 * Les règles (valeurs par défaut, ordre d'usage) sont dans core/data (LogSections.kt) ; ici, seulement ce que la
 * personne lit et touche.
 */

/** Titre de la section dans la saisie et dans la fenêtre de choix. */
internal val LogSection.title: String
    get() = when (this) {
        LogSection.SYMPTOMS -> tr6("Symptômes", "Symptoms", "Objawy", "Симптоми", "Síntomas", "Symptome")
        LogSection.MOOD -> tr6("Humeur", "Mood", "Nastrój", "Настрій", "Estado de ánimo", "Stimmung")
        LogSection.MUCUS -> tr6("Glaires / pertes", "Discharge / mucus", "Śluz / upławy", "Виділення / слиз", "Flujo / moco", "Ausfluss / Schleim")
        LogSection.PILL -> tr6("Pilule & contraception", "Pill & contraception", "Tabletka i antykoncepcja", "Таблетка й контрацепція", "Píldora y anticoncepción", "Pille & Verhütung")
        LogSection.INTIMACY -> tr6("Vie intime & désir", "Intimacy & desire", "Intymność i pożądanie", "Інтимність і бажання", "Intimidad y deseo", "Intimität & Lust")
        LogSection.MEDICATIONS -> tr6("Médicaments", "Medications", "Leki", "Ліки", "Medicamentos", "Medikamente")
        LogSection.TEMPERATURE -> tr6("Température basale", "Basal temperature", "Podstawowa temperatura ciała", "Базальна температура", "Temperatura basal", "Basaltemperatur")
        LogSection.WEIGHT -> tr6("Poids", "Weight", "Waga", "Вага", "Peso", "Gewicht")
        LogSection.CONTEXT -> tr6("Contexte du jour", "Context of the day", "Kontekst dnia", "Контекст дня", "Contexto del día", "Kontext des Tages")
        LogSection.ENERGY -> tr6("Énergie", "Energy", "Energia", "Енергія", "Energía", "Energie")
        LogSection.SLEEP -> tr6("Qualité du sommeil", "Sleep quality", "Jakość snu", "Якість сну", "Calidad del sueño", "Schlafqualität")
        LogSection.STRESS -> tr6("Stress", "Stress", "Stres", "Стрес", "Estrés", "Stress")
        LogSection.MENTAL_LOAD -> tr6("Charge mentale", "Mental load", "Obciążenie psychiczne", "Розумове навантаження", "Carga mental", "Mentale Belastung")
        LogSection.NOTE -> tr6("Note personnelle", "Personal note", "Notatka osobista", "Особиста нотатка", "Nota personal", "Persönliche Notiz")
    }

/** Titre du groupe « Mesures » : température basale et poids restent ensemble dans la saisie. */
internal fun measuresTitle(): String =
    tr6("Mesures", "Measures", "Pomiary", "Вимірювання", "Medidas", "Messwerte")

/** Température et poids forment un seul bloc « Mesures » ; il prend la place de celui des deux qui vient en premier. */
internal fun isMeasure(section: LogSection): Boolean = section == LogSection.TEMPERATURE || section == LogSection.WEIGHT

/** La section qui porte le bloc « Mesures » dans la liste affichée, ou null si aucune mesure n'est montrée. */
internal fun measuresAnchor(shown: List<LogSection>): LogSection? = shown.firstOrNull { isMeasure(it) }

/** Les mesures montrées, dans l'ordre d'usage (la température avant le poids en cas d'égalité). */
internal fun shownMeasures(shown: List<LogSection>): List<LogSection> = shown.filter { isMeasure(it) }

internal fun chooseSectionsLabel(): String =
    tr6("Choisir ce que je note", "Choose what I log", "Wybierz, co zapisuję", "Обрати, що я записую", "Elegir qué anoto", "Auswählen, was ich eintrage")

internal fun chooseSectionsExplanation(): String = tr6(
    "Règles et Douleur sont toujours affichées. Une section qui contient déjà une valeur pour le jour affiché reste visible, même masquée.",
    "Period and Pain are always shown. A section that already has a value for the day shown stays visible, even when hidden.",
    "Miesiączka i Ból są zawsze widoczne. Sekcja, która ma już wpis z wyświetlanego dnia, pozostaje widoczna, nawet gdy jest ukryta.",
    "Місячні та Біль показано завжди. Розділ, у якому за обраний день уже є запис, залишається видимим, навіть якщо його приховано.",
    "Regla y Dolor se muestran siempre. Una sección que ya tiene un valor en el día mostrado sigue visible, aunque esté oculta.",
    "Periode und Schmerz sind immer sichtbar. Ein Bereich, der für den angezeigten Tag schon einen Wert hat, bleibt sichtbar, auch wenn er ausgeblendet ist.",
)

internal fun shownBecauseOfDataLabel(): String = tr6(
    "Affichée, car une valeur est notée ce jour-là.",
    "Shown because a value is logged for that day.",
    "Widoczna, bo w tym dniu jest wpis.",
    "Показано, бо за цей день є запис.",
    "Visible porque hay un valor anotado ese día.",
    "Sichtbar, weil für diesen Tag ein Wert eingetragen ist.",
)

internal fun restoreDefaultSectionsLabel(): String = tr6(
    "Revenir aux valeurs par défaut",
    "Restore defaults",
    "Przywróć ustawienia domyślne",
    "Повернути типові значення",
    "Restaurar valores predeterminados",
    "Standardwerte wiederherstellen",
)

private fun doneLabel(): String = tr6("Terminé", "Done", "Gotowe", "Готово", "Hecho", "Fertig")

/**
 * Titre de la saisie du jour : « Ma journée », ou « Journée de Léa » quand il existe au moins deux profils, pour ne
 * jamais noter dans le mauvais. [personName] est le prénom du profil actif seulement s'il y a plusieurs profils ([logTitleName]).
 */
internal fun logScreenTitle(personName: String?): String =
    if (personName.isNullOrBlank()) {
        tr6("Ma journée", "My day", "Mój dzień", "Мій день", "Mi día", "Mein Tag")
    } else {
        tr6("Journée de $personName", "$personName's day", "Dzień: $personName", "День: $personName", "Día de $personName", "Tag von $personName")
    }

/**
 * Prénom à mettre dans le titre : celui du profil actif, seulement avec au moins deux profils. Le profil principal
 * qui n'a pas de prénom (il s'appelle « Moi » faute de mieux) garde « Ma journée ».
 */
internal fun AppState.logTitleName(): String? {
    if (!hasSeveralProfiles) return null
    val profile = activeProfile ?: return null
    if (profile.isMain && Profile.cleanName(settings.myShareName) == null) return null
    return profile.name
}

/** Les rappels de pilule sont ceux du profil principal : ils ne disent rien de la contraception d'un autre profil. */
internal val AppState.remindersApplyToActiveProfile: Boolean get() = activeProfileId == Profile.MAIN_ID

/**
 * Fenêtre « Choisir ce que je note » : un interrupteur par section activable, dans l'ordre fixe de [LogSection] (il ne
 * bouge pas pendant qu'on touche les interrupteurs). [forcedByData] liste les sections montrées malgré un choix de
 * masquage parce que le jour affiché a une valeur : la saisie ne cache jamais une donnée existante.
 */
@Composable
internal fun LogSectionsDialog(
    state: AppState,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onDismiss: () -> Unit,
    forcedByData: Set<LogSection> = emptySet(),
) {
    val settings = state.settings
    val chosen = remember(settings, state.logs, state.today, state.activeProfileId) {
        chosenLogSections(settings, state.logs, state.today, state.remindersApplyToActiveProfile)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(chooseSectionsLabel()) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                Muted(chooseSectionsExplanation())
                TextButton(onClick = {
                    onUpdateSettings { current ->
                        current.withLogSection(LogSection.SLEEP, true)
                            .withLogSection(LogSection.ENERGY, true)
                            .withLogSection(LogSection.MOOD, true)
                            .withLogSection(LogSection.SYMPTOMS, true)
                    }
                }) {
                    Text(tr6(
                        "Ajouter sommeil, énergie, humeur et symptômes",
                        "Add sleep, energy, mood and symptoms",
                        "Dodaj sen, energię, nastrój i objawy",
                        "Додати сон, енергію, настрій і симптоми",
                        "Añadir sueño, energía, ánimo y síntomas",
                        "Schlaf, Energie, Stimmung und Symptome hinzufügen",
                    ))
                }
                if (LogSection.SYMPTOMS in chosen) {
                    var choosing by rememberSaveable { mutableStateOf(false) }
                    TextButton(onClick = { choosing = !choosing }) {
                        Text(tr6(
                            "Mes raccourcis de symptômes (3 maximum)", "My symptom shortcuts (up to 3)",
                            "Skróty objawów (do 3)", "Швидкий вибір симптомів (до 3)",
                            "Mis accesos a síntomas (hasta 3)", "Symptom-Kurzbefehle (bis zu 3)",
                        ))
                    }
                    if (choosing) Symptom.entries.forEach { symptom ->
                        val pinned = symptom in settings.quickSymptoms
                        SwitchRow(
                            label = symptom.label,
                            checked = pinned,
                            enabled = pinned || settings.quickSymptoms.size < 3,
                            onChange = { enable ->
                                onUpdateSettings { current ->
                                    val others = current.quickSymptoms - symptom
                                    current.copy(quickSymptoms = if (enable) (others + symptom).take(3) else others)
                                }
                            },
                        )
                    }
                }
                LogSection.entries.forEach { section ->
                    val on = section in chosen
                    SwitchRow(
                        label = section.title,
                        checked = on,
                        onChange = { onUpdateSettings { it.withLogSection(section, !on) } },
                    )
                    if (!on && section in forcedByData) Muted(shownBecauseOfDataLabel())
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(doneLabel()) } },
        dismissButton = {
            if (settings.logSectionChoices.isNotEmpty()) {
                TextButton(onClick = { onUpdateSettings { it.withDefaultLogSections() } }) {
                    Text(restoreDefaultSectionsLabel())
                }
            }
        },
    )
}
