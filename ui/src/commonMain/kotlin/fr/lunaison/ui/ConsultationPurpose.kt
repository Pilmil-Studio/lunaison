package fr.lunaison.ui

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import fr.lunaison.core.data.ConsultationDraft
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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

    companion object {
        fun fromName(name: String?): ConsultationPurpose = entries.firstOrNull { it.name == name } ?: GENERAL
    }
}

@Composable
internal fun ConsultationPreparation(
    profile: String,
    saved: ConsultationDraft,
    onSave: (ConsultationDraft) -> Unit,
    onSelect: (Set<ReportSection>) -> Unit,
) {
    // Saisie conservée à la rotation ; `key` empêche qu'elle passe d'un profil à l'autre.
    var purposeName by key(profile) { rememberSaveable { mutableStateOf<String?>(null) } }
    val purpose = ConsultationPurpose.fromName(purposeName ?: saved.purpose)
    var editing by key(profile) { rememberSaveable { mutableStateOf(false) } }
    var questions by key(profile) { rememberSaveable { mutableStateOf(saved.questions) } }
    var notes by key(profile) { rememberSaveable { mutableStateOf(saved.notes) } }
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
                    purposeName = it.name
                    onSelect(it.sections())
                }
            },
        )
        TextButton(onClick = { editing = !editing }) {
            Text(if (editing) tr6("Masquer mes notes", "Hide my notes", "Ukryj notatki", "Сховати нотатки", "Ocultar mis notas", "Notizen ausblenden")
            else tr6("Questions et notes privées", "Private questions and notes", "Prywatne pytania i notatki", "Приватні запитання та нотатки", "Preguntas y notas privadas", "Private Fragen und Notizen"))
        }
        if (editing) {
            ConsultationPurpose.entries.firstOrNull { it.name == saved.purpose }?.let { previous ->
                Text(tr6("Motif enregistré", "Saved reason", "Zapisany powód", "Збережена причина", "Motivo guardado", "Gespeicherter Anlass") + " · " + previous.label)
            }
            Text(tr6(
                "Les notes enregistrées remplacent les précédentes. Elles restent dans ce profil et ses sauvegardes, hors du PDF et du CSV.",
                "Saving replaces the previous notes. They stay in this profile and its backups, outside the PDF and CSV.",
                "Zapis zastępuje poprzednie notatki. Pozostają w profilu i kopiach, poza PDF i CSV.",
                "Збереження замінить старі нотатки. Вони залишаться у профілі та резервних копіях, поза PDF і CSV.",
                "Guardar sustituye las notas anteriores. Quedan en este perfil y sus copias, fuera del PDF y del CSV.",
                "Speichern ersetzt frühere Notizen. Sie bleiben im Profil und in Sicherungen, außerhalb von PDF und CSV.",
            ))
            OutlinedTextField(
                value = questions,
                onValueChange = { questions = it },
                label = { Text(tr6("Mes questions", "My questions", "Moje pytania", "Мої запитання", "Mis preguntas", "Meine Fragen")) },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(tr6("Après le rendez-vous", "After the appointment", "Po wizycie", "Після візиту", "Después de la cita", "Nach dem Termin")) },
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = {
                onSave(ConsultationDraft(purpose.name, questions, notes))
                editing = false
            }) {
                Text(tr6("Enregistrer dans ce profil", "Save to this profile", "Zapisz w profilu", "Зберегти у профілі", "Guardar en este perfil", "Im Profil speichern"))
            }
            if (saved != ConsultationDraft()) {
                var confirm by remember { mutableStateOf(false) }
                TextButton(onClick = {
                    if (confirm) {
                        purposeName = ConsultationPurpose.GENERAL.name
                        onSelect(ConsultationPurpose.GENERAL.sections())
                        questions = ""
                        notes = ""
                        onSave(ConsultationDraft())
                        editing = false
                    } else confirm = true
                }) {
                    Text(if (confirm) tr6("Confirmer la suppression", "Confirm deletion", "Potwierdź usunięcie", "Підтвердити видалення", "Confirmar eliminación", "Löschen bestätigen")
                    else tr6("Effacer la préparation", "Delete preparation", "Usuń przygotowanie", "Видалити підготовку", "Eliminar preparación", "Vorbereitung löschen"))
                }
            }
        }
    }
}
