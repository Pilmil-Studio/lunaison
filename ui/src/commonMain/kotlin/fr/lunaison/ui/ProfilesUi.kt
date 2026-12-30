package fr.lunaison.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.data.Profile
import fr.lunaison.core.designsystem.ChoiceChips
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.ofEpochDay
import fr.lunaison.core.model.toEpochDay
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate

/** Couleurs des pastilles de profil, toutes assez sombres pour une initiale blanche lisible. */
private val ProfileColors = listOf(
    Color(0xFF4A2C4F),
    Color(0xFF2E5443),
    Color(0xFF234A63),
    Color(0xFF6E3828),
    Color(0xFF5B4A8A),
    Color(0xFF6B5410),
)

private fun Profile.color(): Color = ProfileColors[colorIndex.mod(ProfileColors.size)]

/** Pastille ronde avec l'initiale du prénom. Le prénom est toujours lu à côté : la pastille est décorative. */
@Composable
private fun ProfileBadge(profile: Profile, modifier: Modifier = Modifier, size: Int = 36) {
    Box(
        modifier = modifier.size(size.dp).background(profile.color(), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            profile.initial,
            color = Color.White,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

/**
 * Sélecteur compact de l'accueil : pastille avec initiale + prénom du profil actif, menu des autres profils.
 * Il n'apparaît que s'il existe au moins deux profils.
 */
@Composable
fun ProfileSwitcher(state: AppState, actions: Actions, modifier: Modifier = Modifier) {
    if (!state.hasSeveralProfiles) return
    val current = state.activeProfile ?: return
    var open by remember { mutableStateOf(false) }
    val label = tr(
        "Changer de profil, profil actuel : ${current.name}",
        "Switch profile, current profile: ${current.name}",
        pl = "Zmień profil, bieżący profil: ${current.name}",
        uk = "Змінити профіль, поточний: ${current.name}",
        es = "Cambiar de perfil, perfil actual: ${current.name}",
        de = "Profil wechseln, aktuelles Profil: ${current.name}",
    )
    Box(modifier) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button) { open = true }
                .semantics { contentDescription = label },
        ) {
            Row(
                Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProfileBadge(current, size = 32)
                Text(current.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            state.profiles.forEach { profile ->
                DropdownMenuItem(
                    text = { Text(profile.name, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { ProfileBadge(profile, size = 28) },
                    trailingIcon = {
                        if (profile.id == state.activeProfileId) Icon(Icons.Filled.Check, contentDescription = null)
                    },
                    onClick = {
                        open = false
                        if (profile.id != state.activeProfileId) actions.switchProfile(profile.id)
                    },
                )
            }
        }
    }
}

/** « Léa · jour 12 » : le prénom du profil actif et le jour du cycle, pour ne jamais confondre deux profils. */
internal fun profileDayLabel(name: String, dayOfCycle: Int): String =
    "$name · " + tr("jour $dayOfCycle", "day $dayOfCycle", pl = "dzień $dayOfCycle", uk = "день $dayOfCycle", es = "día $dayOfCycle", de = "Tag $dayOfCycle")

/** Version dite en toutes lettres, pour les lecteurs d'écran (le point médian n'est pas lu de façon fiable). */
internal fun profileDayDescription(name: String, dayOfCycle: Int): String =
    tr("$name, jour $dayOfCycle du cycle", "$name, cycle day $dayOfCycle", pl = "$name, dzień cyklu $dayOfCycle", uk = "$name, день циклу $dayOfCycle", es = "$name, día $dayOfCycle del ciclo", de = "$name, Zyklustag $dayOfCycle")

/**
 * En tête de l'accueil, sous la pastille de sélection : prénom du profil actif et jour du cycle. Seulement avec au
 * moins deux profils, et seulement quand un jour de cycle existe (ni pause, ni grossesse, ni cycle encore inconnu).
 */
@Composable
fun ActiveProfileDay(state: AppState, modifier: Modifier = Modifier) {
    if (!state.hasSeveralProfiles) return
    val name = state.activeProfile?.name ?: return
    if (state.settings.pausePredictions || state.settings.pregnancyMode) return
    val day = (state.cycle as? CycleState.Known)?.dayOfCycle ?: return
    Text(
        profileDayLabel(name, day),
        style = MaterialTheme.typography.titleMedium,
        maxLines = 2,
        modifier = modifier.semantics { contentDescription = profileDayDescription(name, day) },
    )
}

/** Ligne discrète des réglages d'un profil secondaire : les rappels restent ceux du profil principal. */
@Composable
fun ReminderProfileNote(state: AppState) {
    if (state.activeProfileId == Profile.MAIN_ID) return
    val mainName = state.profiles.firstOrNull { it.isMain }?.name ?: Profile.defaultMainName()
    Muted(
        tr(
            "Les rappels concernent uniquement le profil principal ($mainName).",
            "Reminders only apply to the main profile ($mainName).",
            pl = "Przypomnienia dotyczą tylko profilu głównego ($mainName).",
            uk = "Нагадування стосуються лише основного профілю ($mainName).",
            es = "Los recordatorios solo se aplican al perfil principal ($mainName).",
            de = "Erinnerungen gelten nur für das Hauptprofil ($mainName).",
        ),
    )
}

/** Phrase ajoutée à la confirmation de « Tout effacer » quand il existe d'autres profils. */
fun eraseAllProfilesNote(state: AppState): String =
    if (!state.hasSeveralProfiles) {
        ""
    } else {
        " " + tr(
            "Les autres profils et leurs données seront aussi supprimés.",
            "The other profiles and their data will be deleted too.",
            pl = "Pozostałe profile i ich dane również zostaną usunięte.",
            uk = "Інші профілі та їхні дані також буде видалено.",
            es = "Los demás perfiles y sus datos también se eliminarán.",
            de = "Die anderen Profile und ihre Daten werden ebenfalls gelöscht.",
        )
    }

/** Section « Profils » des réglages : liste, ajout, renommage, suppression. */
@Composable
fun ProfilesSection(state: AppState, actions: Actions) {
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var renaming by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    val profiles = state.profiles.ifEmpty { return }
    val full = profiles.size >= Profile.MAX_PROFILES

    SettingsSubtitle(tr("Profils", "Profiles", pl = "Profile", uk = "Профілі", es = "Perfiles", de = "Profile"))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            tr(
                "Suivez plusieurs personnes sur ce téléphone, chacune avec ses données séparées.",
                "Track several people on this phone, each with separate data.",
                pl = "Śledź kilka osób na tym telefonie, każdą z osobnymi danymi.",
                uk = "Стежте за кількома людьми на цьому телефоні, у кожної окремі дані.",
                es = "Sigue a varias personas en este teléfono, cada una con sus datos separados.",
                de = "Begleite mehrere Personen auf diesem Telefon, jede mit getrennten Daten.",
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (state.activeProfileId != Profile.MAIN_ID) {
            var settingPin by rememberSaveable { mutableStateOf(false) }
            val title = tr6("Code de ce profil", "Profile PIN", "Kod PIN profilu", "ПІН профілю", "PIN de este perfil", "Profil-PIN")
            val explanation = tr6(
                "Ce code sera demandé à l’ouverture du profil et au retour dans l’appli. Aucune récupération possible. Les sauvegardes automatiques déjà configurées incluent toujours ce profil, sans son code.",
                "Enter this PIN when opening the profile or returning to the app. It cannot be recovered. Existing automatic backups still include this profile without its PIN.",
                "Kod jest wymagany przy otwieraniu profilu i powrocie do aplikacji. Nie można go odzyskać. Włączone kopie automatyczne nadal obejmują profil bez kodu.",
                "Код потрібен при відкритті профілю й поверненні в застосунок. Відновити його неможливо. Увімкнені автоматичні копії містять профіль без коду.",
                "Se pedirá al abrir el perfil o volver a la aplicación. No se puede recuperar. Las copias automáticas ya configuradas incluyen el perfil sin el PIN.",
                "Diese PIN wird beim Öffnen des Profils und bei der Rückkehr zur App benötigt. Keine Wiederherstellung möglich. Bestehende automatische Sicherungen enthalten das Profil ohne PIN.",
            )
            TextButton(onClick = { settingPin = true }) { Text(title) }
            if (state.profileLocked) {
                TextButton(onClick = { actions.setProfilePin(null) }) {
                    Text(tr6("Retirer le code du profil", "Remove profile PIN", "Usuń PIN profilu", "Видалити ПІН профілю", "Quitar PIN del perfil", "Profil-PIN entfernen"))
                }
            }
            if (settingPin) PinSetupDialog(
                title = title,
                description = explanation,
                onSavePin = { actions.setProfilePin(it); settingPin = false },
                onDismiss = { settingPin = false },
            )
        }
        profiles.forEach { profile ->
            val active = profile.id == state.activeProfileId
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(role = Role.Button) { if (!active) actions.switchProfile(profile.id) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProfileBadge(profile)
                Column(Modifier.weight(1f)) {
                    Text(profile.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    val tag = when {
                        active -> tr("Profil actif", "Active profile", pl = "Aktywny profil", uk = "Активний профіль", es = "Perfil activo", de = "Aktives Profil")
                        profile.isMain -> tr("Profil principal", "Main profile", pl = "Profil główny", uk = "Основний профіль", es = "Perfil principal", de = "Hauptprofil")
                        else -> null
                    }
                    if (tag != null) Muted(tag)
                }
                if (active) Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                IconButton(onClick = { renaming = profile.id }) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = tr(
                            "Renommer ${profile.name}",
                            "Rename ${profile.name}",
                            pl = "Zmień nazwę: ${profile.name}",
                            uk = "Перейменувати: ${profile.name}",
                            es = "Renombrar a ${profile.name}",
                            de = "${profile.name} umbenennen",
                        ),
                    )
                }
                // Le profil principal peut supprimer un profil secondaire dont le code est oublié.
                if (!profile.isMain && (active || state.activeProfileId == Profile.MAIN_ID)) {
                    IconButton(onClick = { deleting = profile.id }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = tr(
                                "Supprimer ${profile.name}",
                                "Delete ${profile.name}",
                                pl = "Usuń: ${profile.name}",
                                uk = "Видалити: ${profile.name}",
                                es = "Eliminar a ${profile.name}",
                                de = "${profile.name} löschen",
                            ),
                        )
                    }
                }
            }
        }
        LunaButton(
            tr("Ajouter un profil", "Add a profile", pl = "Dodaj profil", uk = "Додати профіль", es = "Añadir un perfil", de = "Profil hinzufügen"),
            onClick = { showAdd = true },
            style = LunaButtonStyle.Outlined,
            icon = Icons.Filled.Add,
            enabled = !full,
        )
        if (full) {
            Muted(
                tr(
                    "Limite atteinte : ${Profile.MAX_PROFILES} profils au maximum.",
                    "Limit reached: ${Profile.MAX_PROFILES} profiles at most.",
                    pl = "Osiągnięto limit: maksymalnie ${Profile.MAX_PROFILES} profili.",
                    uk = "Досягнуто ліміт: щонайбільше ${Profile.MAX_PROFILES} профілів.",
                    es = "Límite alcanzado: ${Profile.MAX_PROFILES} perfiles como máximo.",
                    de = "Limit erreicht: höchstens ${Profile.MAX_PROFILES} Profile.",
                ),
            )
        }
        Muted(
            tr(
                "Les réglages « Ma situation » concernent le profil actif. Code PIN de l’application, thème, rappels et sauvegarde sont communs à tous les profils.",
                "The \"My situation\" settings apply to the active profile. App PIN, theme, reminders and backup are shared by all profiles.",
                pl = "Ustawienia „Moja sytuacja” dotyczą aktywnego profilu. Kod PIN aplikacji, motyw, przypomnienia i kopia zapasowa są wspólne dla wszystkich profili.",
                uk = "Налаштування «Моя ситуація» стосуються активного профілю. PIN-код, тема, нагадування та резервна копія спільні для всіх профілів.",
                es = "Los ajustes «Mi situación» se aplican al perfil activo. El PIN de la aplicación, el tema, los recordatorios y la copia de seguridad son comunes a todos los perfiles.",
                de = "Die Einstellungen „Meine Situation“ gelten für das aktive Profil. PIN-Code, Design, Erinnerungen und Sicherung gelten für alle Profile gemeinsam.",
            ),
        )
    }

    if (showAdd) {
        AddProfileDialog(
            today = state.today,
            onConfirm = { name, ageGroup, lastPeriod ->
                showAdd = false
                actions.addProfile(name, ageGroup, lastPeriod)
            },
            onDismiss = { showAdd = false },
        )
    }
    profiles.firstOrNull { it.id == renaming }?.let { profile ->
        RenameProfileDialog(
            current = profile.name,
            onConfirm = { name ->
                renaming = null
                actions.renameProfile(profile.id, name)
            },
            onDismiss = { renaming = null },
        )
    }
    profiles.firstOrNull { it.id == deleting && !it.isMain }?.let { profile ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = {
                Text(
                    tr(
                        "Supprimer le profil de ${profile.name} ?",
                        "Delete ${profile.name}'s profile?",
                        pl = "Usunąć profil: ${profile.name}?",
                        uk = "Видалити профіль «${profile.name}»?",
                        es = "¿Eliminar el perfil de ${profile.name}?",
                        de = "Profil von ${profile.name} löschen?",
                    ),
                )
            },
            text = {
                Text(
                    tr(
                        "Toutes ses journées et ses réglages seront supprimés de ce téléphone, ainsi que son fichier de données. Ce n'est pas réversible.",
                        "All their days and settings will be deleted from this phone, along with their data file. This cannot be undone.",
                        pl = "Wszystkie dni i ustawienia tej osoby zostaną usunięte z tego telefonu razem z plikiem danych. Tego nie można cofnąć.",
                        uk = "Усі дні та налаштування цієї людини буде видалено з цього телефону разом із файлом даних. Це неможливо скасувати.",
                        es = "Todos sus días y ajustes se eliminarán de este teléfono, junto con su archivo de datos. No se puede deshacer.",
                        de = "Alle Tage und Einstellungen dieses Profils werden von diesem Telefon gelöscht, samt Datendatei. Das lässt sich nicht rückgängig machen.",
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    deleting = null
                    actions.deleteProfile(profile.id)
                }) {
                    Text(tr("Supprimer définitivement", "Delete permanently", pl = "Usuń bezpowrotnie", uk = "Видалити назавжди", es = "Eliminar definitivamente", de = "Endgültig löschen"))
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(cancelLabel()) } },
        )
    }
}

private fun cancelLabel() = tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen")

private fun nameLabel() = tr("Prénom", "First name", pl = "Imię", uk = "Ім'я", es = "Nombre", de = "Vorname")

@Composable
private fun RenameProfileDialog(current: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Renommer le profil", "Rename the profile", pl = "Zmień nazwę profilu", uk = "Перейменувати профіль", es = "Renombrar el perfil", de = "Profil umbenennen")) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(Profile.MAX_NAME_LENGTH) },
                label = { Text(nameLabel()) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }, enabled = Profile.cleanName(name) != null) {
                Text(tr("Enregistrer", "Save", pl = "Zapisz", uk = "Зберегти", es = "Guardar", de = "Speichern"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel()) } },
    )
}

/** Prénom, tranche d'âge et, si la personne le souhaite, date des dernières règles. */
@Composable
private fun AddProfileDialog(
    today: LocalDate,
    onConfirm: (name: String, ageGroup: AgeGroup, lastPeriodStart: LocalDate?) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    // Conservés à la rotation : sinon un profil de mineur repasserait en adulte sans que la personne le voie.
    var ageGroup by rememberSaveable { mutableStateOf(AgeGroup.ADULT) }
    var lastPeriodDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val lastPeriod = lastPeriodDay?.let { LocalDate.ofEpochDay(it) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Nouveau profil", "New profile", pl = "Nowy profil", uk = "Новий профіль", es = "Nuevo perfil", de = "Neues Profil")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(Profile.MAX_NAME_LENGTH) },
                    label = { Text(nameLabel()) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(tr("Tranche d'âge", "Age group", pl = "Grupa wiekowa", uk = "Вікова група", es = "Grupo de edad", de = "Altersgruppe"), style = MaterialTheme.typography.labelLarge)
                ChoiceChips(
                    options = AgeGroup.entries,
                    label = { if (it == AgeGroup.UNDER_18) tr("Moins de 18 ans", "Under 18", pl = "Poniżej 18 lat", uk = "Молодше 18 років", es = "Menos de 18 años", de = "Unter 18") else tr("18 ans ou plus", "18 or over", pl = "18 lat lub więcej", uk = "18 років або більше", es = "18 años o más", de = "18 oder älter") },
                    isSelected = { it == ageGroup },
                    onToggle = { ageGroup = it },
                )
                if (ageGroup == AgeGroup.UNDER_18) {
                    Muted(
                        tr(
                            "Pour un profil de moins de 18 ans, le partage est désactivé.",
                            "Sharing is turned off for profiles under 18.",
                            pl = "Dla profilu poniżej 18 lat udostępnianie jest wyłączone.",
                            uk = "Для профілю молодше 18 років обмін вимкнено.",
                            es = "Para un perfil de menos de 18 años, compartir está desactivado.",
                            de = "Für Profile unter 18 Jahren ist das Teilen deaktiviert.",
                        ),
                    )
                }
                Text(
                    tr("Dernières règles (facultatif)", "Last period (optional)", pl = "Ostatnia miesiączka (opcjonalnie)", uk = "Остання менструація (необов'язково)", es = "Última regla (opcional)", de = "Letzte Periode (optional)"),
                    style = MaterialTheme.typography.labelLarge,
                )
                LunaButton(
                    if (lastPeriod == null) {
                        tr("Choisir la date", "Choose a date", pl = "Wybierz datę", uk = "Обрати дату", es = "Elegir la fecha", de = "Datum wählen")
                    } else {
                        tr(
                            "Le ${Format.dayMonth(lastPeriod)} (changer)",
                            "${Format.dayMonth(lastPeriod)} (change)",
                            pl = "${Format.dayMonth(lastPeriod)} (zmień)",
                            uk = "${Format.dayMonth(lastPeriod)} (змінити)",
                            es = "${Format.dayMonth(lastPeriod)} (cambiar)",
                            de = "${Format.dayMonth(lastPeriod)} (ändern)",
                        )
                    },
                    onClick = { showDatePicker = true },
                    style = LunaButtonStyle.Outlined,
                    icon = Icons.Filled.DateRange,
                )
                if (lastPeriod != null) {
                    TextButton(onClick = { lastPeriodDay = null }) {
                        Text(tr("Effacer la date", "Clear the date", pl = "Wyczyść datę", uk = "Очистити дату", es = "Borrar la fecha", de = "Datum entfernen"))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, ageGroup, lastPeriod) }, enabled = Profile.cleanName(name) != null) {
                Text(tr("Ajouter", "Add", pl = "Dodaj", uk = "Додати", es = "Añadir", de = "Hinzufügen"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel()) } },
    )

    if (showDatePicker) {
        PastDatePickerDialog(
            today = today,
            initial = lastPeriod ?: today,
            onPicked = { lastPeriodDay = it.toEpochDay(); showDatePicker = false },
            onDismiss = { showDatePicker = false },
        )
    }
}

/** Sélecteur de date limité aux 120 derniers jours, comme celui de l'accueil. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PastDatePickerDialog(today: LocalDate, initial: LocalDate, onPicked: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.toUtcMillis(),
        selectableDates = remember(today) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val date = localDateFromUtcMillis(utcTimeMillis)
                    return !date.isAfter(today) && date.isAfter(today.minusDays(120))
                }
            }
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { state.selectedDateMillis?.let { onPicked(localDateFromUtcMillis(it)) } ?: onDismiss() }) {
                Text(tr("Valider", "OK", pl = "OK", uk = "OK", es = "Aceptar", de = "OK"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel()) } },
    ) {
        DatePicker(state = state)
    }
}

private fun fileSlug(profileName: String?): String =
    profileName.orEmpty().lowercase()
        .map { if (it.isLetterOrDigit()) it else '-' }.joinToString("")
        .split('-').filter { it.isNotEmpty() }.joinToString("-")

/** Nom du fichier CSV exporté : le prénom du profil y figure dès qu'il y a plusieurs profils (`lunaison-lea.csv`). */
fun csvFileName(profileName: String?): String =
    fileSlug(profileName).let { if (it.isEmpty()) "lunaison.csv" else "lunaison-$it.csv" }

/** Nom proposé pour le PDF du bilan (`bilan-lunaison-lea.pdf`). */
fun pdfFileName(profileName: String?): String =
    fileSlug(profileName).let { if (it.isEmpty()) "bilan-lunaison.pdf" else "bilan-lunaison-$it.pdf" }
