package fr.lunaison.ui

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import fr.lunaison.core.designsystem.ChoiceChips
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.model.tr

internal enum class ConsultationPurpose {
    GENERAL, PAIN, BLEEDING, IRREGULAR, SYMPTOMS, CONTRACEPTION, PERIMENOPAUSE, OTHER;

    val label: String get() = when (this) {
        GENERAL -> tr("Suivi général", "General", "Kontrola", "Загальний огляд", "Revisión general", "Kontrolle")
        PAIN -> tr("Douleurs", "Pain", "Ból", "Біль", "Dolor", "Schmerzen")
        BLEEDING -> tr("Règles abondantes", "Heavy periods", "Obfite miesiączki", "Рясні місячні", "Reglas abundantes", "Starke Blutung")
        IRREGULAR -> tr("Cycles irréguliers", "Irregular cycles", "Nieregularne cykle", "Нерегулярні цикли", "Ciclos irregulares", "Unregelmäßige Zyklen")
        SYMPTOMS -> tr("Symptômes", "Symptoms", "Objawy", "Симптоми", "Síntomas", "Symptome")
        CONTRACEPTION -> tr("Contraception", "Contraception", "Antykoncepcja", "Контрацепція", "Anticoncepción", "Verhütung")
        PERIMENOPAUSE -> tr("Périménopause", "Perimenopause", "Perimenopauza", "Перименопауза", "Perimenopausia", "Perimenopause")
        OTHER -> tr("Autre", "Other", "Inne", "Інше", "Otro", "Sonstiges")
    }

    fun sections(): Set<ReportSection> = buildSet {
        add(ReportSection.OVERVIEW)
        add(ReportSection.ALERTS)
        if (this@ConsultationPurpose != OTHER) add(ReportSection.CYCLES_HISTORY)
        when (this@ConsultationPurpose) {
            PAIN -> add(ReportSection.PAIN_AND_ENDOMETRIOSIS)
            CONTRACEPTION -> add(ReportSection.MEDICATIONS)
            SYMPTOMS, PERIMENOPAUSE -> add(ReportSection.SYMPTOMS_AND_MOODS)
            else -> Unit
        }
    }
}

@Composable
internal fun ConsultationPreparation(profile: String, onSelect: (Set<ReportSection>) -> Unit) {
    var purpose by remember(profile) { mutableStateOf(ConsultationPurpose.GENERAL) }
    var questions by remember(profile) { mutableStateOf("") }
    SectionTitle(tr("Préparer ma consultation", "Prepare for my appointment", "Przygotuj wizytę", "Підготовка до візиту", "Preparar mi consulta", "Termin vorbereiten"))
    LunaCard {
        Text(tr(
            "Changer de motif remplace la sélection des rubriques ci-dessous.",
            "Changing the reason resets the section selection below.",
            "Zmiana powodu zastępuje wybór sekcji poniżej.",
            "Зміна причини замінить вибір розділів нижче.",
            "Cambiar el motivo sustituye la selección de secciones.",
            "Ein anderer Anlass ersetzt die Auswahl der Abschnitte unten.",
        ))
        ChoiceChips(
            options = ConsultationPurpose.entries,
            label = { it.label },
            isSelected = { it == purpose },
            onToggle = {
                if (purpose != it) {
                    purpose = it
                    onSelect(it.sections())
                }
            },
        )
        OutlinedTextField(
            value = questions,
            onValueChange = { questions = it },
            label = { Text(tr("Mes questions", "My questions", "Moje pytania", "Мої запитання", "Mis preguntas", "Meine Fragen")) },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(tr(
            "Questions temporaires, effacées en quittant cet écran et exclues du PDF.",
            "Questions are cleared when you leave this screen and excluded from the PDF.",
            "Pytania znikają po wyjściu z ekranu i nie trafiają do PDF.",
            "Запитання видаляються після виходу з екрана і не входять у PDF.",
            "Las preguntas se borran al salir y no aparecen en el PDF.",
            "Fragen werden beim Verlassen gelöscht und nicht ins PDF aufgenommen.",
        ))
    }
}
