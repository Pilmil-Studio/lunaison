package fr.lunaison.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.lunaison.core.cycle.LogReminderMode
import fr.lunaison.core.cycle.TermConvention
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.Profile
import fr.lunaison.core.designsystem.ChoiceChips
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.designsystem.dynamicColorsSupported
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.ThemePalette
import kotlinx.coroutines.launch
import fr.lunaison.core.model.Country
import fr.lunaison.core.model.tr
import fr.lunaison.core.model.plusHours
import fr.lunaison.core.model.minusHours
import fr.lunaison.core.model.ofEpochDay
import fr.lunaison.core.model.toEpochDay
import kotlinx.datetime.LocalDate

private val ThemePalette.swatch: Brush
    get() = when (this) {
        ThemePalette.PLUM -> SolidColor(Color(0xFF4A2C4F))
        ThemePalette.SAGE -> SolidColor(Color(0xFF2E5443))
        ThemePalette.OCEAN -> SolidColor(Color(0xFF234A63))
        ThemePalette.TERRACOTTA -> SolidColor(Color(0xFF6E3828))
        ThemePalette.DYNAMIC -> Brush.sweepGradient(listOf(Color(0xFF3D6FA8), Color(0xFF3F8A6A), Color(0xFFC08A3E), Color(0xFFB0506E), Color(0xFF3D6FA8)))
    }

@Composable
fun SettingsScreen(
    state: AppState,
    actions: Actions,
    versionName: String,
    onArticle: (String) -> Unit,
    onHealthReport: () -> Unit = {},
    onReplayWelcome: () -> Unit = {},
) {
    val context = rememberPlatformContext()
    val settings = state.settings
    val reminders = settings.reminders
    var confirmErase by rememberSaveable { mutableStateOf(false) }
    var confirmFertility by rememberSaveable { mutableStateOf(false) }
    var showPinSetup by rememberSaveable { mutableStateOf(false) }
    val discretion = LocalDiscretion.current
    var showDecoyPinSetup by rememberSaveable { mutableStateOf(false) }
    var showWipePinSetup by rememberSaveable { mutableStateOf(false) }
    var showWipeExplain by rememberSaveable { mutableStateOf(false) }
    var showPregnancyDate by rememberSaveable { mutableStateOf(false) }
    var showPostpartumOffer by rememberSaveable { mutableStateOf(false) }
    var showPregnancyEndDate by rememberSaveable { mutableStateOf(false) }
    var pregnancyEndedOnDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var showImportSourceDialog by rememberSaveable { mutableStateOf(false) }
    var importResultMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val notifications = rememberNotificationAccess()
    val exactAlarms = rememberExactAlarmAccess()
    fun ensureNotifications() {
        if (!notifications.allowed) notifications.request()
    }

    val exportCsv = rememberFileExporter("text/csv") { actions.exportCsv() }

    Page {
        PageTitle(tr("Réglages", "Settings", pl = "Ustawienia", uk = "Налаштування", es = "Ajustes", de = "Einstellungen"))

        ProfilesSection(state, actions)

        SectionTitle(tr("Rappels", "Reminders", pl = "Przypomnienia", uk = "Нагадування", es = "Recordatorios", de = "Erinnerungen"))
        LunaCard {
            ReminderProfileNote(state)
            Text(tr("Règles et carnet", "Period & daily log", pl = "Miesiączka i dziennik", uk = "Менструація й щоденник", es = "Regla y registro diario", de = "Periode und Tagebuch"), style = MaterialTheme.typography.titleSmall)
            SwitchRow(
                tr("Prévenir avant mes règles", "Notify me before my period", pl = "Powiadom mnie przed miesiączką", uk = "Попереджати перед менструацією", es = "Avisarme antes de mi regla", de = "Vor meiner Periode benachrichtigen"),
                checked = reminders.periodReminder,
                onChange = { on ->
                    if (on) ensureNotifications()
                    actions.updateSettings { it.copy(reminders = it.reminders.copy(periodReminder = on)) }
                },
            )
            AnimatedVisibility(
                visible = reminders.periodReminder,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                val days = reminders.periodReminderDaysBefore
                Stepper(
                    label = if (days == 0) tr("Le jour même", "On the day", pl = "Tego samego dnia", uk = "Того самого дня", es = "El mismo día", de = "Am selben Tag") else tr("${Format.days(days)} avant", "${Format.days(days)} before", pl = "${Format.days(days)} wcześniej", uk = "За ${Format.days(days)} до", es = "${Format.days(days)} antes", de = "${Format.days(days)} vorher"),
                    onMinus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(periodReminderDaysBefore = (days - 1).coerceAtLeast(0))) } },
                    onPlus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(periodReminderDaysBefore = (days + 1).coerceAtMost(7))) } },
                    what = tr("le nombre de jours avant les règles", "the number of days before the period", pl = "liczbę dni przed miesiączką", uk = "кількість днів до місячних", es = "los días antes de la regla", de = "die Tage vor der Periode"),
                )
            }
            Text(tr("Rappel pour noter ma journée", "Reminder to log my day", pl = "Przypomnienie o zapisaniu dnia", uk = "Нагадування записати мій день", es = "Recordatorio para anotar mi día", de = "Erinnerung, meinen Tag einzutragen"), style = MaterialTheme.typography.bodyMedium)
            ChoiceChips(
                options = LogReminderMode.entries,
                label = {
                    when (it) {
                        LogReminderMode.OFF -> tr("Jamais", "Never", pl = "Nigdy", uk = "Ніколи", es = "Nunca", de = "Nie")
                        LogReminderMode.AROUND_PERIOD -> tr("Autour des règles", "Around my period", pl = "Wokół miesiączki", uk = "Навколо менструації", es = "Alrededor de la regla", de = "Rund um die Periode")
                        LogReminderMode.DAILY -> tr("Tous les jours", "Every day", pl = "Codziennie", uk = "Щодня", es = "Todos los días", de = "Jeden Tag")
                    }
                },
                isSelected = { it == reminders.logReminder },
                onToggle = { mode ->
                    if (mode != LogReminderMode.OFF) ensureNotifications()
                    actions.updateSettings { it.copy(reminders = it.reminders.copy(logReminder = mode)) }
                },
            )
            AnimatedVisibility(
                visible = reminders.logReminder != LogReminderMode.OFF,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                val time = reminders.logReminderTime
                Stepper(
                    label = clockLabel(time),
                    onMinus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(logReminderTime = time.shiftMinutes(-REMINDER_STEP_MINUTES))) } },
                    onPlus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(logReminderTime = time.shiftMinutes(REMINDER_STEP_MINUTES))) } },
                    what = tr("l'heure du rappel", "the reminder time", pl = "godzinę przypomnienia", uk = "час нагадування", es = "la hora del recordatorio", de = "die Erinnerungszeit"),
                )
            }
        }

        LunaCard {
            Text(tr("Contraception et traitements", "Contraception & medication", pl = "Antykoncepcja i leczenie", uk = "Контрацепція та лікування", es = "Anticoncepción y tratamientos", de = "Verhütung und Medikamente"), style = MaterialTheme.typography.titleSmall)
            SwitchRow(
                tr("Rappel quotidien (pilule ou traitement)", "Daily reminder (pill or medication)", pl = "Codzienne przypomnienie (tabletka lub lek)", uk = "Щоденне нагадування (таблетка або ліки)", es = "Recordatorio diario (píldora o tratamiento)", de = "Tägliche Erinnerung (Pille oder Medikament)"),
                checked = reminders.medicationReminder,
                onChange = { on ->
                    if (on) ensureNotifications()
                    actions.updateSettings { it.copy(reminders = it.reminders.copy(medicationReminder = on)) }
                },
            )
            AnimatedVisibility(
                visible = reminders.medicationReminder,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val medTime = reminders.medicationReminderTime
                    Stepper(
                        label = clockLabel(medTime),
                        onMinus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(medicationReminderTime = medTime.shiftMinutes(-REMINDER_STEP_MINUTES))) } },
                        onPlus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(medicationReminderTime = medTime.shiftMinutes(REMINDER_STEP_MINUTES))) } },
                        what = tr("l'heure du rappel du traitement", "the medication reminder time", pl = "godzinę przypomnienia o leku", uk = "час нагадування про ліки", es = "la hora del recordatorio del tratamiento", de = "die Erinnerungszeit für die Einnahme"),
                    )
                    OutlinedTextField(
                        value = reminders.medicationLabel,
                        onValueChange = { text ->
                            actions.updateSettings { it.copy(reminders = it.reminders.copy(medicationLabel = text.take(40))) }
                        },
                        label = { Text(tr("Nom du traitement ou contraceptif (facultatif)", "Medication or contraceptive name (optional)", pl = "Nazwa leku lub środka antykoncepcyjnego (opcjonalnie)", uk = "Назва ліків або контрацептиву (необов'язково)", es = "Nombre del tratamiento o anticonceptivo (opcional)", de = "Name des Medikaments oder Verhütungsmittels (optional)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (exactAlarms != null && !exactAlarms.allowed) {
                        Muted(tr(
                            "Pour que le rappel arrive à l'heure exacte, autorisez « Alarmes et rappels » pour Lunaison. Sans cela, Android peut le décaler de quelques minutes.",
                            "For the reminder to arrive at the exact time, allow \"Alarms & reminders\" for Lunaison. Otherwise, Android may delay it by a few minutes.",
                            pl = "Aby przypomnienie przychodziło dokładnie o czasie, zezwól Lunaison na „Alarmy i przypomnienia”. W przeciwnym razie Android może je opóźnić o kilka minut.",
                            uk = "Щоб нагадування надходило точно вчасно, дозвольте Lunaison «Будильники й нагадування». Інакше Android може затримати його на кілька хвилин.",
                            es = "Para que el recordatorio llegue a la hora exacta, permite «Alarmas y recordatorios» para Lunaison. Si no, Android puede retrasarlo unos minutos.",
                            de = "Damit die Erinnerung pünktlich kommt, erlaube Lunaison „Wecker und Erinnerungen“. Sonst kann Android sie um einige Minuten verschieben.",
                        ))
                        TextButton(onClick = exactAlarms.openSettings) {
                            Text(tr("Autoriser l'heure exacte", "Allow exact time", pl = "Zezwól na dokładny czas", uk = "Дозволити точний час", es = "Permitir la hora exacta", de = "Genaue Uhrzeit erlauben"))
                        }
                    }
                }
            }
            TextButton(onClick = { onArticle("contraception") }) {
                Text(tr("Comprendre l'impact de ma contraception sur mes règles", "Understand how my contraception affects my periods", pl = "Zrozumieć wpływ mojej antykoncepcji na miesiączki", uk = "Зрозуміти вплив моєї контрацепції на менструації", es = "Entender cómo afecta mi anticoncepción a mis reglas", de = "Verstehen, wie meine Verhütung meine Periode beeinflusst"))
            }
        }

        LunaCard {
            Text(tr("Protections périodiques", "Period protection", pl = "Środki higieniczne", uk = "Засоби гігієни", es = "Protecciones menstruales", de = "Periodenschutz"), style = MaterialTheme.typography.titleSmall)
            SwitchRow(
                tr("Rappel de changement de protection", "Protection change reminder", pl = "Przypomnienie o zmianie środka higienicznego", uk = "Нагадування про зміну засобу гігієни", es = "Recordatorio de cambio de protección", de = "Erinnerung zum Wechseln des Schutzes"),
                checked = settings.protectionReminder,
                onChange = { on ->
                    if (on) ensureNotifications() else scheduleProtectionReminder(context, null)
                    actions.updateSettings { it.copy(protectionReminder = on) }
                },
            )
            AnimatedVisibility(
                visible = settings.protectionReminder,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Muted(tr(
                        "Un bouton « Protection mise » apparaît sur l'accueil quand vous êtes en règles. Le rappel est une notification neutre, programmée après la durée choisie ci-dessous.",
                        "A \"Protection changed\" button appears on the home screen during your period. The reminder is a neutral notification, set after the duration chosen below.",
                        pl = "Gdy masz miesiączkę, na ekranie głównym pojawia się przycisk „Środek założony”. Przypomnienie to neutralne powiadomienie ustawiane po wybranym niżej czasie.",
                        uk = "Коли у вас місячні, на головному екрані з'являється кнопка «Засіб гігієни змінено». Нагадування — нейтральне сповіщення, яке спрацьовує після вибраного нижче часу.",
                        es = "Durante la regla aparece en el inicio un botón «Protección puesta». El recordatorio es una notificación neutra, programada tras la duración elegida abajo.",
                        de = "Während deiner Periode erscheint auf dem Startbildschirm eine Schaltfläche „Schutz gewechselt“. Die Erinnerung ist eine neutrale Benachrichtigung, die nach der unten gewählten Dauer kommt.",
                    ))
                    ProtectionKind.entries.forEach { kind ->
                        val hours = settings.protectionHours(kind)
                        Text(kind.label, style = MaterialTheme.typography.bodyLarge)
                        Stepper(
                            label = hoursLabel(hours),
                            onMinus = { actions.updateSettings { it.withProtectionHours(kind, hours - 1) } },
                            onPlus = { actions.updateSettings { it.withProtectionHours(kind, hours + 1) } },
                            what = tr("la durée, ${kind.label}", "the duration, ${kind.label}", pl = "czas, ${kind.label}", uk = "тривалість, ${kind.label}", es = "la duración, ${kind.label}", de = "die Dauer, ${kind.label}"),
                        )
                    }
                    if (exactAlarms != null && !exactAlarms.allowed) {
                        TextButton(onClick = exactAlarms.openSettings) {
                            Text(tr("Autoriser l'heure exacte", "Allow exact time", pl = "Zezwól na dokładny czas", uk = "Дозволити точний час", es = "Permitir la hora exacta", de = "Genaue Uhrzeit erlauben"))
                        }
                    }
                }
            }
            Muted(tr(
                "Le choc toxique menstruel est rare mais grave. L'Anses conseille de ne pas porter un tampon ou une coupe plus de 6 heures, et jamais au-delà de la durée de la notice. Pour la nuit, préférez une serviette. La durée proposée pour une serviette est un simple repère de confort.",
                "Menstrual toxic shock syndrome is rare but serious. ANSES advises wearing a tampon or cup for no more than 6 hours, and never beyond the duration in the leaflet. At night, prefer a pad. The duration suggested for a pad is only a comfort guide.",
                pl = "Menstruacyjny wstrząs toksyczny jest rzadki, ale poważny. ANSES zaleca noszenie tamponu lub kubeczka nie dłużej niż 6 godzin i nigdy dłużej niż podano w ulotce. Na noc wybierz podpaskę. Czas podany dla podpaski to tylko wskazówka komfortu.",
                uk = "Менструальний токсичний шок рідкісний, але серйозний. ANSES радить носити тампон або чашу не довше 6 годин і ніколи довше, ніж указано в інструкції. На ніч краще використовувати прокладку. Час для прокладки — лише орієнтир для комфорту.",
                es = "El síndrome del shock tóxico menstrual es raro pero grave. La ANSES aconseja no llevar un tampón o una copa más de 6 horas, ni nunca más allá de lo indicado en el prospecto. Por la noche, es preferible una compresa. La duración propuesta para la compresa es solo una referencia de comodidad.",
                de = "Das menstruelle toxische Schocksyndrom ist selten, aber ernst. Die ANSES rät, Tampon oder Tasse höchstens 6 Stunden zu tragen und nie länger als in der Packungsbeilage angegeben. Für die Nacht ist eine Binde besser. Die für die Binde vorgeschlagene Dauer ist nur ein Komfortrichtwert.",
            ))
            TextButton(onClick = { onArticle("protections") }) {
                Text(tr("Lire la fiche : protections et choc toxique", "Read the guide: protection and toxic shock", pl = "Przeczytaj poradnik: środki higieniczne i wstrząs toksyczny", uk = "Прочитати довідку: засоби гігієни й токсичний шок", es = "Leer la guía: protecciones y shock tóxico", de = "Ratgeber lesen: Periodenschutz und toxisches Schocksyndrom"))
            }
        }

        SectionTitle(tr("Mon cycle", "My cycle", pl = "Mój cykl", uk = "Мій цикл", es = "Mi ciclo", de = "Mein Zyklus"))
        LunaCard {
            Text(tr("Tranche d'âge", "Age group", pl = "Grupa wiekowa", uk = "Вікова група", es = "Grupo de edad", de = "Altersgruppe"), style = MaterialTheme.typography.titleSmall)
            ChoiceChips(
                options = AgeGroup.entries,
                label = { if (it == AgeGroup.UNDER_18) tr("Moins de 18 ans", "Under 18", pl = "Poniżej 18 lat", uk = "Молодше 18 років", es = "Menos de 18 años", de = "Unter 18") else tr("18 ans ou plus", "18 or over", pl = "18 lat lub więcej", uk = "18 років або більше", es = "18 años o más", de = "18 oder älter") },
                isSelected = { it == settings.baseline.ageGroup },
                onToggle = { group ->
                    actions.updateSettings {
                        // Le partage est réservé aux adultes : on l'efface si la tranche change.
                        it.copy(baseline = it.baseline.copy(ageGroup = group), partner = if (group == AgeGroup.ADULT) it.partner else null, showFertility = it.showFertility && group == AgeGroup.ADULT)
                    }
                },
            )
            Muted(tr("Elle règle les repères de cycle normal et l'accès au partage.", "It sets the normal cycle ranges and access to sharing.", pl = "Określa typowe zakresy cyklu i dostęp do udostępniania.", uk = "Вона визначає звичні межі циклу та доступ до обміну.", es = "Define los intervalos habituales del ciclo y el acceso a compartir.", de = "Sie legt die üblichen Zyklusbereiche und den Zugang zum Teilen fest."))
            // Réglage réservé aux adultes, désactivé par défaut ; l'activation passe par un avertissement.
            if (settings.isAdult) {
                SwitchRow(
                    tr("Afficher la fenêtre fertile estimée", "Show estimated fertile window", pl = "Pokaż szacowane dni płodne", uk = "Показувати орієнтовне фертильне вікно", es = "Mostrar la ventana fértil estimada", de = "Geschätztes fruchtbares Fenster anzeigen"),
                    checked = settings.showFertility,
                    onChange = { on -> if (on) confirmFertility = true else actions.updateSettings { it.copy(showFertility = false) } },
                )
            }
            SwitchRow(
                tr("Suivre les signes d'ovulation (glaire cervicale, température)", "Track ovulation signs (cervical mucus, temperature)", pl = "Śledź oznaki owulacji (śluz szyjkowy, temperatura)", uk = "Стежити за ознаками овуляції (цервікальний слиз, температура)", es = "Seguir los signos de ovulación (moco cervical, temperatura)", de = "Eisprungzeichen verfolgen (Zervixschleim, Temperatur)"),
                checked = settings.trackOvulationSigns,
                onChange = { on -> actions.updateSettings { it.copy(trackOvulationSigns = on) } },
            )
            Muted(tr("Permet de noter chaque jour l'aspect de la glaire et la température basale au réveil pour repérer l'ovulation.", "Allows logging cervical mucus and morning basal temperature to track ovulation signs.", pl = "Pozwala codziennie zapisywać wygląd śluzu i podstawową temperaturę ciała po przebudzeniu, aby rozpoznać owulację.", uk = "Дає змогу щодня записувати вигляд слизу та базальну температуру після пробудження, щоб відстежувати овуляцію.", es = "Permite anotar cada día el aspecto del moco y la temperatura basal al despertar para detectar la ovulación.", de = "Ermöglicht es, jeden Tag das Aussehen des Zervixschleims und die Basaltemperatur nach dem Aufwachen einzutragen, um den Eisprung zu erkennen."))
            SwitchRow(
                tr("Cycles naturellement irréguliers (périménopause, SOPK…)", "Naturally irregular cycles (perimenopause, PCOS…)", pl = "Naturalnie nieregularne cykle (perimenopauza, PCOS…)", uk = "Природно нерегулярні цикли (перименопауза, СПКЯ…)", es = "Ciclos naturalmente irregulares (perimenopausia, SOP…)", de = "Natürlich unregelmäßige Zyklen (Perimenopause, PCOS…)"),
                checked = settings.irregularCyclesMode,
                onChange = { on -> actions.updateSettings { it.copy(irregularCyclesMode = on) } },
            )
            Muted(tr("Élargit les plages prévisionnelles sans alertes de retard anxiogènes (syndrome des ovaires polykystiques, arrêt de pilule, périménopause).", "Widens predicted ranges without alarming alerts (polycystic ovary syndrome, post-pill, perimenopause).", pl = "Poszerza przedziały prognoz bez niepokojących alertów o opóźnieniu (zespół policystycznych jajników, odstawienie tabletek, perimenopauza).", uk = "Розширює діапазони прогнозів без тривожних сповіщень про затримку (синдром полікістозних яєчників, припинення прийому таблеток, перименопауза).", es = "Amplía los intervalos de previsión sin alertas de retraso que generen ansiedad (síndrome de ovario poliquístico, abandono de la píldora, perimenopausia).", de = "Erweitert die Vorhersagebereiche ohne beunruhigende Verspätungswarnungen (polyzystisches Ovarialsyndrom, nach dem Absetzen der Pille, Perimenopause)."))
            // Pendant le mode grossesse la pause ne se lève pas : l'interrupteur est remplacé par une phrase.
            if (settings.pregnancyMode) {
                Muted(tr("Les prévisions restent en pause tant que le mode grossesse est actif.", "Predictions stay paused while pregnancy mode is on.", pl = "Prognozy pozostają wstrzymane, dopóki tryb ciąży jest włączony.", uk = "Прогнози залишаються призупиненими, поки ввімкнено режим вагітності.", es = "Las previsiones siguen en pausa mientras el modo embarazo esté activo.", de = "Die Vorhersagen bleiben pausiert, solange der Schwangerschaftsmodus aktiv ist."))
            } else {
                SwitchRow(
                    tr("Mettre les prévisions en pause (grossesse, allaitement, contraception)", "Pause predictions (pregnancy, breastfeeding, contraception)", pl = "Wstrzymaj prognozy (ciąża, karmienie piersią, antykoncepcja)", uk = "Призупинити прогнози (вагітність, годування груддю, контрацепція)", es = "Pausar las previsiones (embarazo, lactancia, anticoncepción)", de = "Vorhersagen pausieren (Schwangerschaft, Stillzeit, Verhütung)"),
                    checked = settings.pausePredictions,
                    onChange = { on -> actions.updateSettings { it.copy(pausePredictions = on, postpartumSince = if (on) it.postpartumSince else null, postpartumReturnDismissed = if (on) it.postpartumReturnDismissed else null) } },
                )
            }
            SwitchRow(
                tr("Mode grossesse (suivi SA / SG)", "Pregnancy mode (GA / weeks tracking)", pl = "Tryb ciąży (śledzenie tygodni)", uk = "Режим вагітності (відстеження тижнів)", es = "Modo embarazo (seguimiento por semanas)", de = "Schwangerschaftsmodus (SSW-Verfolgung)"),
                checked = settings.pregnancyMode,
                onChange = { on ->
                    // L'activation passe par la saisie d'une date de départ ; la désactivation, par la date de fin.
                    if (on) {
                        showPregnancyDate = true
                    } else {
                        showPregnancyEndDate = true
                    }
                },
            )
            Muted(tr("Pendant la grossesse, les prévisions de règles et la fenêtre fertile sont en pause.", "During pregnancy, period predictions and the fertile window are paused.", pl = "W czasie ciąży prognozy miesiączki i dni płodne są wstrzymane.", uk = "Під час вагітності прогнози місячних і фертильне вікно призупинено.", es = "Durante el embarazo, las previsiones de la regla y la ventana fértil están en pausa.", de = "In der Schwangerschaft sind die Periodenvorhersagen und das fruchtbare Fenster pausiert."))
        }

        SectionTitle(tr6("Discrétion", "Privacy", "Dyskrecja", "Конфіденційність", "Discreción", "Diskretion"))
        LunaCard {
            Muted(
                tr6(
                    "Pour que personne d'autre que vous ne voie ce que contient Lunaison, même avec votre téléphone en main.",
                    "So that no one but you sees what Lunaison holds, even with your phone in their hands.",
                    "Aby nikt poza tobą nie zobaczył, co zawiera Lunaison, nawet mając twój telefon w ręku.",
                    "Щоб ніхто, крім вас, не бачив, що містить Lunaison, навіть тримаючи ваш телефон.",
                    "Para que nadie más que tú vea lo que contiene Lunaison, aunque tenga tu teléfono en la mano.",
                    "Damit niemand außer dir sieht, was Lunaison enthält, selbst mit deinem Telefon in der Hand.",
                ),
            )
            SwitchRow(
                tr("Verrouiller l'application par code à 4 chiffres", "Lock the app with a 4-digit PIN", pl = "Zablokuj aplikację 4-cyfrowym kodem", uk = "Заблокувати застосунок 4-значним кодом", es = "Bloquear la aplicación con un código de 4 dígitos", de = "App mit 4-stelligem Code sperren"),
                checked = settings.pinHash != null,
                onChange = { on ->
                    if (on) {
                        showPinSetup = true
                    } else {
                        // Sans code principal, ni leurre, ni effacement, ni empreinte n'ont de sens.
                        actions.updateSettings { it.copy(pinHash = null, decoyPinHash = null, wipePinHash = null, biometricUnlock = false) }
                    }
                },
            )
            val realPinHash = settings.pinHash
            if (realPinHash != null) {
                val biometric = discretion.biometric
                if (biometric != null && biometric.available) {
                    SwitchRow(
                        DiscretionTexts.useBiometric,
                        checked = settings.biometricUnlock,
                        onChange = { on ->
                            if (on) {
                                // On vérifie une fois que la reconnaissance fonctionne avant de l'activer.
                                biometric.authenticate(DiscretionTexts.biometricPromptTitle, DiscretionTexts.useCode) {
                                    actions.updateSettings { it.copy(biometricUnlock = true) }
                                }
                            } else {
                                actions.updateSettings { it.copy(biometricUnlock = false) }
                            }
                        },
                    )
                    Muted(
                        tr6(
                            "Le code reste demandé si la reconnaissance échoue. L'empreinte ouvre toujours vos vraies données : si quelqu'un peut vous forcer à poser le doigt, préférez le code.",
                            "The code is still asked if recognition fails. Fingerprint always opens your real data: if someone could force your finger, prefer the code.",
                            "Kod jest nadal wymagany, jeśli rozpoznanie się nie powiedzie. Odcisk palca zawsze otwiera twoje prawdziwe dane: jeśli ktoś mógłby zmusić cię do przyłożenia palca, wybierz kod.",
                            "Якщо розпізнавання не вдасться, код усе одно запитають. Відбиток завжди відкриває ваші справжні дані: якщо хтось може змусити вас прикласти палець, обирайте код.",
                            "Se sigue pidiendo el código si el reconocimiento falla. La huella siempre abre tus datos reales: si alguien puede obligarte a poner el dedo, mejor usa el código.",
                            "Der Code wird weiterhin abgefragt, wenn die Erkennung fehlschlägt. Der Fingerabdruck öffnet immer deine echten Daten: Wenn dich jemand zwingen könnte, den Finger aufzulegen, nutze lieber den Code.",
                        ),
                    )
                }
            }
            // Avec le leurre, ces deux réglages restent invisibles : ils n'existent pas pour la personne qui les voit.
            if (settings.pinHash != null && !actions.isDecoy) {
                SwitchRow(
                    tr("Code PIN leurre (ouvre un journal factice)", "Decoy PIN (opens dummy data)", pl = "Zastępczy kod PIN (otwiera fikcyjne dane)", uk = "Фальшивий PIN-код (відкриває фіктивні дані)", es = "PIN señuelo (abre datos ficticios)", de = "Tarn-PIN (öffnet Beispieldaten)"),
                    checked = settings.decoyPinHash != null,
                    onChange = { on ->
                        if (on) showDecoyPinSetup = true
                        else actions.updateSettings { it.copy(decoyPinHash = null) }
                    },
                )
                SwitchRow(
                    tr("Code PIN d'effacement rapide", "Quick-wipe PIN", pl = "Kod PIN szybkiego usuwania", uk = "PIN-код швидкого видалення", es = "PIN de borrado rápido", de = "Schnelllösch-PIN"),
                    checked = settings.wipePinHash != null,
                    onChange = { on ->
                        if (on) showWipeExplain = true
                        else actions.updateSettings { it.copy(wipePinHash = null) }
                    },
                )
            }
            Muted(tr("Quand le code est activé, l'aperçu de l'application est également masqué dans le sélecteur d'applications récentes.", "When the PIN is enabled, the app preview is also hidden in the recent apps switcher.", pl = "Gdy kod jest włączony, podgląd aplikacji jest też ukrywany w przełączniku ostatnich aplikacji.", uk = "Коли код увімкнено, попередній перегляд застосунку також приховується в перемикачі нещодавніх застосунків.", es = "Cuando el código está activado, la vista previa de la aplicación también se oculta en el selector de aplicaciones recientes.", de = "Ist der Code aktiviert, wird auch die Vorschau der App in der Übersicht der zuletzt verwendeten Apps ausgeblendet."))
            Muted(tr("Sur l'écran verrouillé, les notifications n'affichent que « Lunaison ».", "On the lock screen, notifications only show \"Lunaison\".", pl = "Na ekranie blokady powiadomienia pokazują tylko „Lunaison”.", uk = "На заблокованому екрані сповіщення показують лише «Lunaison».", es = "En la pantalla de bloqueo, las notificaciones solo muestran «Lunaison».", de = "Auf dem Sperrbildschirm zeigen Benachrichtigungen nur „Lunaison“ an."))
            SwitchRow(
                tr6("Notifications et widget discrets", "Discreet notifications and widget", "Dyskretne powiadomienia i widżet", "Непомітні сповіщення та віджет", "Notificaciones y widget discretos", "Unauffällige Benachrichtigungen und Widget"),
                checked = settings.discreetNotifications,
                onChange = { on -> actions.updateSettings { it.copy(discreetNotifications = on) } },
            )
            Muted(
                tr6(
                    "Même téléphone déverrouillé, les rappels n'affichent que « Lunaison » et « Vous avez un rappel », sans bouton d'action, et le widget n'affiche plus le jour du cycle.",
                    "Even when the phone is unlocked, reminders only show \"Lunaison\" and \"You have a reminder\", with no action button, and the widget no longer shows the cycle day.",
                    "Nawet na odblokowanym telefonie przypomnienia pokazują tylko „Lunaison” i „Masz przypomnienie”, bez przycisku akcji, a widżet nie pokazuje już dnia cyklu.",
                    "Навіть на розблокованому телефоні нагадування показують лише «Lunaison» і «У вас є нагадування», без кнопки дії, а віджет більше не показує день циклу.",
                    "Incluso con el teléfono desbloqueado, los recordatorios solo muestran «Lunaison» y «Tienes un recordatorio», sin botón de acción, y el widget ya no muestra el día del ciclo.",
                    "Auch bei entsperrtem Telefon zeigen Erinnerungen nur „Lunaison“ und „Du hast eine Erinnerung“, ohne Aktionsknopf, und das Widget zeigt den Zyklustag nicht mehr an.",
                ),
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            LunaButton(tr("Tout effacer", "Erase everything", pl = "Usuń wszystko", uk = "Стерти все", es = "Borrar todo", de = "Alles löschen"), onClick = { confirmErase = true }, style = LunaButtonStyle.Quiet)
            Muted(
                tr6(
                    "Supprime définitivement tout ce que Lunaison a enregistré sur ce téléphone.",
                    "Permanently deletes everything Lunaison has saved on this phone.",
                    "Trwale usuwa wszystko, co Lunaison zapisała na tym telefonie.",
                    "Остаточно видаляє все, що Lunaison зберегла на цьому телефоні.",
                    "Borra para siempre todo lo que Lunaison ha guardado en este teléfono.",
                    "Löscht endgültig alles, was Lunaison auf diesem Telefon gespeichert hat.",
                ),
            )
        }

        SectionTitle(tr("Mes données", "My data", pl = "Moje dane", uk = "Мої дані", es = "Mis datos", de = "Meine Daten"))
        LunaCard {
            if (cloudBackupControllable) {
                val platformContext = rememberPlatformContext()
                var backupOn by remember { mutableStateOf(isCloudBackupEnabled(platformContext)) }
                if (cloudBackupOptIn) {
                    Text(
                        tr(
                            fr = "Tout est enregistré sur ce téléphone. Lunaison n'a pas accès à Internet et n'envoie rien. Les options de sauvegarde sont dans la section « Sauvegarde automatique » ci-dessous.",
                            en = "Everything is saved on this phone. Lunaison has no Internet access and sends nothing. The backup options are in the \"Automatic backup\" section below.",
                            pl = "Wszystko jest zapisane na tym telefonie. Lunaison nie ma dostępu do internetu i niczego nie wysyła. Opcje kopii zapasowej są w sekcji „Automatyczna kopia zapasowa” poniżej.",
                            uk = "Усе зберігається на цьому телефоні. Lunaison не має доступу до інтернету й нічого не надсилає. Параметри резервного копіювання містяться в розділі «Автоматична резервна копія» нижче.",
                            es = "Todo se guarda en este teléfono. Lunaison no tiene acceso a Internet y no envía nada. Las opciones de copia están en la sección «Copia de seguridad automática» de abajo.",
                            de = "Alles wird auf diesem Handy gespeichert. Lunaison hat keinen Internetzugriff und sendet nichts. Die Sicherungsoptionen findest du unten im Abschnitt „Automatische Sicherung“.",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    Text(
                        tr(
                        fr = "Tout est enregistré sur cet iPhone. Lunaison n'a pas accès à Internet et n'envoie rien. Si la sauvegarde iCloud de votre iPhone est activée, vos données en font partie, sous le contrôle de votre compte Apple. Vous pouvez les en exclure ci-dessous.",
                        en = "Everything is saved on this iPhone. Lunaison has no Internet access and sends nothing. If your iPhone's iCloud backup is on, your data is part of it, under the control of your Apple account. You can exclude it below.",
                        pl = "Wszystko jest zapisane na tym iPhonie. Lunaison nie ma dostępu do internetu i niczego nie wysyła. Jeśli kopia zapasowa iCloud na Twoim iPhonie jest włączona, Twoje dane są w niej zawarte, pod kontrolą Twojego konta Apple. Możesz je z niej wyłączyć poniżej.",
                        uk = "Усе зберігається на цьому iPhone. Lunaison не має доступу до інтернету й нічого не надсилає. Якщо резервне копіювання iCloud на вашому iPhone увімкнено, ваші дані входять до нього під контролем вашого облікового запису Apple. Нижче можна виключити їх із копії.",
                        es = "Todo se guarda en este iPhone. Lunaison no tiene acceso a Internet y no envía nada. Si la copia de seguridad de iCloud de tu iPhone está activada, tus datos forman parte de ella, bajo el control de tu cuenta de Apple. Puedes excluirlos abajo.",
                        de = "Alles wird auf diesem iPhone gespeichert. Lunaison hat keinen Internetzugriff und sendet nichts. Ist die iCloud-Sicherung deines iPhones aktiviert, sind deine Daten darin enthalten, unter der Kontrolle deines Apple-Kontos. Unten kannst du sie ausschließen.",
                    ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    SwitchRow(
                        tr("Inclure dans la sauvegarde iCloud", "Include in iCloud backup", pl = "Uwzględnij w kopii zapasowej iCloud", uk = "Включити в резервну копію iCloud", es = "Incluir en la copia de seguridad de iCloud", de = "In die iCloud-Sicherung aufnehmen"),
                        checked = backupOn,
                        onChange = { backupOn = it; setCloudBackupEnabled(platformContext, it) },
                    )
                }
            } else {
                Text(
                    tr6(
                        "Vos données restent sur ce téléphone. Lunaison n'a pas accès à Internet et n'envoie rien.",
                        "Your data stays on this phone. Lunaison has no Internet access and sends nothing.",
                        "Twoje dane zostają na tym telefonie. Lunaison nie ma dostępu do internetu i niczego nie wysyła.",
                        "Ваші дані залишаються на цьому телефоні. Lunaison не має доступу до інтернету й нічого не надсилає.",
                        "Tus datos se quedan en este teléfono. Lunaison no tiene acceso a Internet y no envía nada.",
                        "Deine Daten bleiben auf diesem Telefon. Lunaison hat keinen Internetzugriff und sendet nichts.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (encryptedBackupAvailable) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                DataSubtitle(tr6("Ne rien perdre", "Don't lose anything", "Nie stracić niczego", "Нічого не втратити", "No perder nada", "Nichts verlieren"))
                Muted(
                    tr6(
                        "Si vous perdez ou changez de téléphone, une sauvegarde permet de tout retrouver. C'est un fichier protégé par un mot de passe que vous choisissez : rangez-le ailleurs que sur ce téléphone (ordinateur, clé USB, messagerie).",
                        "If you lose or change your phone, a backup lets you get everything back. It is a file protected by a password you choose: keep it somewhere other than this phone (computer, USB stick, email).",
                        "Jeśli zgubisz lub zmienisz telefon, kopia zapasowa pozwoli odzyskać wszystko. To plik chroniony wybranym przez ciebie hasłem: przechowuj go poza tym telefonem (komputer, pendrive, poczta).",
                        "Якщо ви загубите або зміните телефон, резервна копія дозволить усе відновити. Це файл, захищений обраним вами паролем: зберігайте його не на цьому телефоні (комп'ютер, флешка, пошта).",
                        "Si pierdes o cambias de teléfono, una copia te permite recuperarlo todo. Es un archivo protegido con una contraseña que tú eliges: guárdalo fuera de este teléfono (ordenador, memoria USB, correo).",
                        "Wenn du dein Telefon verlierst oder wechselst, bringt eine Sicherung alles zurück. Es ist eine Datei, geschützt durch ein Passwort deiner Wahl: Bewahre sie außerhalb dieses Telefons auf (Computer, USB-Stick, E-Mail).",
                    ),
                )
                EncryptedBackupButton(
                    label = tr6("Sauvegarder mes données", "Back up my data", "Zapisz kopię moich danych", "Зберегти мої дані", "Guardar mis datos", "Meine Daten sichern"),
                    fileName = "lunaison.pilmil",
                    onProducePayload = { actions.exportBackup() },
                    onResult = { importResultMessage = it },
                )
                RestoreBackupButton(
                    label = tr6("Récupérer une sauvegarde", "Restore a backup", "Przywróć kopię zapasową", "Відновити резервну копію", "Recuperar una copia", "Sicherung wiederherstellen"),
                    onRestore = { actions.restoreBackup(it) },
                    onResult = { importResultMessage = it },
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            DataSubtitle(tr6("Préparer un rendez-vous", "Prepare an appointment", "Przygotować wizytę", "Підготуватися до прийому", "Preparar una cita", "Einen Termin vorbereiten"))
            Muted(
                tr6(
                    "Une page claire avec vos derniers cycles, vos jours de douleur et les repères médicaux, à montrer ou à imprimer.",
                    "A clear page with your recent cycles, painful days and medical benchmarks, to show or print.",
                    "Przejrzysta strona z ostatnimi cyklami, dniami bólu i punktami odniesienia, do pokazania lub wydruku.",
                    "Зрозуміла сторінка з останніми циклами, днями болю та медичними орієнтирами, щоб показати або надрукувати.",
                    "Una página clara con tus últimos ciclos, tus días de dolor y las referencias médicas, para enseñar o imprimir.",
                    "Eine übersichtliche Seite mit deinen letzten Zyklen, Schmerztagen und medizinischen Richtwerten, zum Zeigen oder Drucken.",
                ),
            )
            LunaButton(
                tr6("Voir le bilan pour un soignant", "See the report for a clinician", "Zobacz raport dla lekarza", "Переглянути звіт для лікаря", "Ver el informe para un profesional", "Bericht für Fachpersonal ansehen"),
                onClick = onHealthReport,
                style = LunaButtonStyle.Outlined,
            )
            if (importAvailable) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                DataSubtitle(tr6("Venir d'une autre appli", "Coming from another app", "Przejście z innej aplikacji", "Перехід з іншого застосунку", "Venir de otra aplicación", "Von einer anderen App wechseln"))
                Muted(
                    tr6(
                        "Reprenez votre historique de règles pour que les prévisions soient justes dès le début.",
                        "Bring your period history over so predictions are accurate from the start.",
                        "Przenieś historię miesiączek, aby prognozy były trafne od początku.",
                        "Перенесіть історію менструацій, щоб прогнози були точними від початку.",
                        "Trae tu historial de reglas para que las previsiones sean precisas desde el principio.",
                        "Übernimm deinen Periodenverlauf, damit die Vorhersagen von Anfang an stimmen.",
                    ),
                )
                LunaButton(
                    tr6("Importer mon historique", "Import my history", "Importuj moją historię", "Імпортувати мою історію", "Importar mi historial", "Meinen Verlauf importieren"),
                    onClick = { showImportSourceDialog = true },
                    style = LunaButtonStyle.Outlined,
                )
            }
            importResultMessage?.let { msg ->
                Muted(msg)
            }
            var moreDataOptions by rememberSaveable { mutableStateOf(false) }
            TextButton(onClick = { moreDataOptions = !moreDataOptions }) {
                Text(
                    if (moreDataOptions) {
                        tr6("Moins d'options", "Fewer options", "Mniej opcji", "Менше параметрів", "Menos opciones", "Weniger Optionen")
                    } else {
                        tr6("Plus d'options", "More options", "Więcej opcji", "Більше параметрів", "Más opciones", "Weitere Optionen")
                    },
                )
            }
            if (moreDataOptions) {
                LunaButton(
                    tr6("Exporter un tableau (CSV)", "Export a spreadsheet (CSV)", "Eksportuj arkusz (CSV)", "Експортувати таблицю (CSV)", "Exportar una tabla (CSV)", "Tabelle exportieren (CSV)"),
                    onClick = { exportCsv(csvFileName(state.exportProfileName)) },
                    style = LunaButtonStyle.Outlined,
                )
                Muted(
                    tr6(
                        "Toutes vos journées dans un tableau, à ouvrir avec un tableur. Ce fichier n'est pas protégé par un mot de passe : ne le partagez qu'en connaissance de cause.",
                        "All your days in a table, to open with a spreadsheet. This file has no password: only share it knowingly.",
                        "Wszystkie dni w tabeli do otwarcia w arkuszu kalkulacyjnym. Ten plik nie ma hasła: udostępniaj go świadomie.",
                        "Усі ваші дні в таблиці, яку можна відкрити в табличному редакторі. Цей файл не має пароля: діліться ним свідомо.",
                        "Todos tus días en una tabla, para abrir con una hoja de cálculo. Este archivo no tiene contraseña: compártelo solo sabiendo lo que haces.",
                        "Alle deine Tage in einer Tabelle, zum Öffnen mit einer Tabellenkalkulation. Diese Datei hat kein Passwort: Teile sie nur bewusst.",
                    ),
                )
            }
        }

        SectionTitle(tr6("Apparence", "Appearance", "Wygląd", "Вигляд", "Apariencia", "Erscheinungsbild"))
        LunaCard {
            Text(tr("Palette de couleurs", "Color palette", pl = "Paleta kolorów", uk = "Колірна палітра", es = "Paleta de colores", de = "Farbpalette"), style = MaterialTheme.typography.titleSmall)
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThemePalette.entries.filter { it != ThemePalette.DYNAMIC || dynamicColorsSupported }.forEach { palette ->
                    val selected = palette == settings.themePalette
                    FilterChip(
                        selected = selected,
                        onClick = { actions.updateSettings { it.copy(themePalette = palette) } },
                        label = {
                            Text(
                                palette.label,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(vertical = 10.dp),
                            )
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .background(palette.swatch, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(tr6("Pays pour les droits et aides", "Country for rights and support", "Kraj praw i pomocy", "Країна для прав і допомоги", "País para derechos y ayudas", "Land für Rechte und Hilfen"), style = MaterialTheme.typography.titleSmall)
            val detected = Country.resolve(Country.AUTO)
            val detectedName = detected?.let { Country.displayName(it) }
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val choices = listOf(
                    Country.AUTO to (
                        tr6("Selon le téléphone", "Same as phone", "Jak w telefonie", "Як у телефоні", "Según el teléfono", "Wie am Telefon") +
                            (detectedName?.let { " ($it)" } ?: "")
                        ),
                ) + Country.supported.map { it to Country.displayName(it) } +
                    listOf(Country.OTHER to tr6("Un autre pays", "Another country", "Inny kraj", "Інша країна", "Otro país", "Ein anderes Land"))
                choices.forEach { (code, label) ->
                    FilterChip(
                        selected = settings.country == code,
                        onClick = { actions.updateSettings { it.copy(country = code) } },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
            Muted(
                tr6(
                    "Sert seulement à afficher les remboursements et aides de ce pays dans « Comprendre ». Rien n'est envoyé.",
                    "Only used to show that country's reimbursements and support in \"Learn\". Nothing is sent.",
                    "Służy tylko do pokazania refundacji i pomocy w tym kraju w zakładce „Wiedza”. Nic nie jest wysyłane.",
                    "Використовується лише для показу відшкодувань і допомоги цієї країни в «Довіднику». Нічого не надсилається.",
                    "Solo sirve para mostrar los reembolsos y ayudas de ese país en «Aprender». No se envía nada.",
                    "Dient nur dazu, Erstattungen und Hilfen dieses Landes unter „Wissen“ anzuzeigen. Es wird nichts gesendet.",
                ),
            )
        }

        if (autoBackupAvailable && !actions.isDecoy) {
            SectionTitle(
                tr(
                    "Sauvegarde automatique",
                    "Automatic backup",
                    pl = "Automatyczna kopia zapasowa",
                    uk = "Автоматична резервна копія",
                    es = "Copia de seguridad automática",
                    de = "Automatische Sicherung",
                ),
            )
            LunaCard {
                AutoBackupSettings()
            }
        }

        SectionTitle(
            tr(
                "Dans la même démarche",
                "In the same spirit",
                pl = "W tym samym duchu",
                uk = "У тому ж дусі",
                es = "En la misma línea",
                de = "Im gleichen Sinne",
            ),
        )
        LunaCard {
            Text(
                tr(
                    "Applications libres, 100 % hors-ligne et respectueuses de votre santé.",
                    "Free, 100% offline apps that respect your health and attention.",
                    pl = "Wolne, w 100% działające offline aplikacje szanujące Twoje zdrowie i uwagę.",
                    uk = "Вільні, на 100% офлайн-програми, що поважають ваше здоров'я та увагу.",
                    es = "Aplicaciones libres, 100 % sin conexión que respetan tu salud y atención.",
                    de = "Freie, 100 % Offline-Apps, die Ihre Gesundheit und Aufmerksamkeit respektieren.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            CompanionAppRow(
                badge = "🌿",
                name = "Respire",
                description = tr(
                    "Pause de respiration & anti-doomscrolling, libre et sans compte",
                    "Breathing pause & anti-doomscrolling, free and offline",
                    pl = "Pauza oddechowa i ochrona przed doomscrollingiem, bez konta i offline",
                    uk = "Дихальна пауза та захист від думскролінгу, вільна та офлайн",
                    es = "Pausa de respiración y anti-doomscrolling, libre y sin conexión",
                    de = "Atempause & Anti-Doomscrolling, frei und offline",
                ),
                onClick = { openLink(context, "https://pilmil-studio.github.io/respire/") },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            CompanionAppRow(
                badge = "🛏️",
                name = "Sommelle",
                description = tr(
                    "Accompagnement de l'insomnie chronique par TCC-I, libre et sans compte",
                    "CBT-I accompaniment for chronic insomnia, free and offline",
                    pl = "Wsparcie w przewlekłej bezsenności metodą CBT-I, bez konta i offline",
                    uk = "Супровід при хронічному безсонні за методом КПТ-Б, вільна та офлайн",
                    es = "Acompañamiento del insomnio crónico con TCC-I, libre y sin conexión",
                    de = "KVT-I-Begleitung bei chronischer Schlaflosigkeit, frei und offline",
                ),
                onClick = { openLink(context, "https://pilmil-studio.github.io/sommelle/") },
            )
        }

        SectionTitle(tr("À propos", "About", pl = "O aplikacji", uk = "Про застосунок", es = "Acerca de", de = "Über die App"))
        LunaCard {
            Text("Lunaison $versionName", style = MaterialTheme.typography.titleSmall)
            Text(
                tr(
                    "100 % hors-ligne • Zéro pisteur, zéro compte • Code source libre et auditable",
                    "100% offline • Zero trackers, zero account • Open and auditable source code",
                    pl = "100% offline • Bez trackerów, bez konta • Otwarty i audytowalny kod źródłowy",
                    uk = "100% офлайн • Без трекерів, без облікового запису • Відкритий вихідний код",
                    es = "100 % sin conexión • Cero rastreadores, cero cuentas • Código abierto y auditable",
                    de = "100 % offline • Keine Tracker, kein Konto • Freier und auditierbarer Quellcode",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                tr(
                    "Libre (MPL-2.0), gratuit, sans publicité. Ce n'est ni un dispositif médical ni une méthode de contraception.",
                    "Free and open source (MPL-2.0), no ads. It is neither a medical device nor a method of contraception.",
                    pl = "Wolne i otwarte (MPL-2.0), darmowe, bez reklam. Nie jest to wyrób medyczny ani metoda antykoncepcji.",
                    uk = "Вільне та відкрите (MPL-2.0), без реклами. Це не медичний виріб і не метод контрацепції.",
                    es = "Libre y abierto (MPL-2.0), gratuito, sin anuncios. No es un producto sanitario ni un método anticonceptivo.",
                    de = "Frei und quelloffen (MPL-2.0), kostenlos, werbefrei. Weder Medizinprodukt noch Verhütungsmethode.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onArticle("previsions") }, modifier = Modifier.weight(1f)) {
                    Text(tr("Prévisions", "Predictions", pl = "Prognozy", uk = "Прогнози", es = "Previsiones", de = "Vorhersagen"), style = MaterialTheme.typography.labelMedium)
                }
                TextButton(onClick = { openLink(context, Links.PRIVACY) }, modifier = Modifier.weight(1f)) {
                    Text(tr("Confidentialité", "Privacy", pl = "Prywatność", uk = "Конфіденційність", es = "Privacidad", de = "Datenschutz"), style = MaterialTheme.typography.labelMedium)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { openLink(context, Links.SOURCE) }, modifier = Modifier.weight(1f)) {
                    Text(tr("Code source", "Source code", pl = "Kod źródłowy", uk = "Вихідний код", es = "Código fuente", de = "Quellcode"), style = MaterialTheme.typography.labelMedium)
                }
                TextButton(onClick = { openLink(context, Links.CONTACT) }, modifier = Modifier.weight(1f)) {
                    Text(tr("Nous écrire", "Contact us", pl = "Napisz do nas", uk = "Напишіть нам", es = "Escríbenos", de = "Schreib uns"), style = MaterialTheme.typography.labelMedium)
                }
            }
            TranslationFeedbackButton(
                place = tr("écran ou rubrique", "screen or section", pl = "ekran lub sekcja", uk = "екран або розділ", es = "pantalla o sección", de = "Bildschirm oder Rubrik"),
                versionName = versionName,
                modifier = Modifier.fillMaxWidth(),
            )
            // L'accueil de bienvenue appartient au profil principal.
            if (state.activeProfileId == Profile.MAIN_ID) {
                TextButton(onClick = onReplayWelcome, modifier = Modifier.fillMaxWidth()) {
                    Text(tr("Revoir l'accueil de bienvenue", "Replay the welcome tour", pl = "Zobacz ponownie ekran powitalny", uk = "Переглянути вітання ще раз", es = "Volver a ver la bienvenida", de = "Willkommen erneut ansehen"), style = MaterialTheme.typography.labelMedium)
                }
            }
            if (storePageAvailable) {
                TextButton(onClick = { openStore(context) }, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        tr(
                            "Laisser un avis sur le Play Store",
                            "Leave a review on Google Play",
                            pl = "Wystaw opinię w Google Play",
                            uk = "Залишити відгук у Google Play",
                            es = "Dejar una opinión en Google Play",
                            de = "Bewertung im Play Store abgeben",
                        ),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            PilmilLegalBlock()
        }
    }

    // Un code ne peut servir qu'à un seul verrouillage : principal, leurre et effacement sont tous différents.
    val pinTakenMessage = tr(
        "Ce code est déjà utilisé pour un autre verrouillage. Choisissez-en un différent.",
        "This code is already used for another lock. Choose a different one.",
        pl = "Ten kod jest już używany do innego zabezpieczenia. Wybierz inny.",
        uk = "Цей код уже використовується для іншого блокування. Оберіть інший.",
        es = "Este código ya se usa para otro bloqueo. Elige uno distinto.",
        de = "Dieser Code wird bereits für eine andere Sperre verwendet. Wähle einen anderen.",
    )
    if (showPinSetup) {
        val decoyHash = settings.decoyPinHash
        val wipeHash = settings.wipePinHash
        PinSetupDialog(
            onSavePin = { pin ->
                showPinSetup = false
                actions.updateSettings { it.copy(pinHash = AppSettings.hashPin(pin)) }
            },
            onDismiss = { showPinSetup = false },
            isRejected = { pin -> pinMatchesAny(pin, decoyHash, wipeHash) },
            rejectedMessage = pinTakenMessage,
        )
    }
    if (showDecoyPinSetup) {
        val mainHash = settings.pinHash
        val wipeHash = settings.wipePinHash
        PinSetupDialog(
            onSavePin = { pin ->
                showDecoyPinSetup = false
                actions.updateSettings { it.copy(decoyPinHash = AppSettings.hashPin(pin)) }
            },
            onDismiss = { showDecoyPinSetup = false },
            title = tr("Code PIN leurre", "Decoy PIN", pl = "Zastępczy kod PIN", uk = "Фальшивий PIN-код", es = "PIN señuelo", de = "Tarn-PIN"),
            description = tr(
                "Ce code ouvre Lunaison sur un journal factice, créé en mémoire et effacé au verrouillage : vos vraies données restent cachées. Choisissez un code différent de votre code de verrouillage.",
                "This code opens Lunaison on a dummy log, created in memory and erased when the app locks: your real data stays hidden. Choose a code different from your lock code.",
                pl = "Ten kod otwiera Lunaison na fikcyjnym dzienniku, tworzonym w pamięci i usuwanym przy blokadzie: Twoje prawdziwe dane pozostają ukryte. Wybierz kod inny niż kod blokady.",
                uk = "Цей код відкриває Lunaison на фіктивному щоденнику, створеному в пам'яті й стертому під час блокування: ваші справжні дані залишаються прихованими. Оберіть код, відмінний від коду блокування.",
                es = "Este código abre Lunaison en un diario ficticio, creado en memoria y borrado al bloquear: tus datos reales siguen ocultos. Elige un código distinto del código de bloqueo.",
                de = "Dieser Code öffnet Lunaison mit einem Beispieltagebuch, das im Speicher erzeugt und beim Sperren gelöscht wird: Deine echten Daten bleiben verborgen. Wähle einen Code, der sich vom Sperrcode unterscheidet.",
            ),
            isRejected = { pin -> pinMatchesAny(pin, mainHash, wipeHash) },
            rejectedMessage = pinTakenMessage,
        )
    }
    if (showWipeExplain) {
        AlertDialog(
            onDismissRequest = { showWipeExplain = false },
            title = { Text(tr("Activer l'effacement rapide ?", "Turn on quick wipe?", pl = "Włączyć szybkie usuwanie?", uk = "Увімкнути швидке видалення?", es = "¿Activar el borrado rápido?", de = "Schnelllöschung aktivieren?")) },
            text = {
                Text(
                    tr(
                        "Saisir ce code sur l'écran de verrouillage efface immédiatement et définitivement toutes les données de tous les profils de ce téléphone, sans demander de confirmation. Les fichiers de sauvegarde déjà écrits hors de l'appli (dossier de sauvegarde automatique, exports) ne sont pas effacés.",
                        "Entering this code on the lock screen immediately and permanently erases all the data of every profile on this phone, with no confirmation. Backup files already written outside the app (automatic backup folder, exports) are not erased.",
                        pl = "Wpisanie tego kodu na ekranie blokady natychmiast i bezpowrotnie usuwa wszystkie dane wszystkich profili na tym telefonie, bez potwierdzenia. Pliki kopii zapisane już poza aplikacją (folder automatycznej kopii, eksporty) nie są usuwane.",
                        uk = "Введення цього коду на екрані блокування негайно й назавжди стирає всі дані всіх профілів на цьому телефоні, без підтвердження. Файли копій, уже записані поза застосунком (тека автоматичної копії, експорти), не видаляються.",
                        es = "Introducir este código en la pantalla de bloqueo borra al instante y de forma definitiva todos los datos de todos los perfiles de este teléfono, sin pedir confirmación. Los archivos de copia ya escritos fuera de la app (carpeta de copia automática, exportaciones) no se borran.",
                        de = "Gibst du diesen Code auf dem Sperrbildschirm ein, werden sofort und endgültig alle Daten aller Profile auf diesem Telefon gelöscht, ohne Rückfrage. Bereits außerhalb der App geschriebene Sicherungsdateien (Ordner der automatischen Sicherung, Exporte) werden nicht gelöscht.",
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showWipeExplain = false
                    showWipePinSetup = true
                }) { Text(tr("Continuer", "Continue", pl = "Kontynuuj", uk = "Продовжити", es = "Continuar", de = "Weiter")) }
            },
            dismissButton = { TextButton(onClick = { showWipeExplain = false }) { Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen")) } },
        )
    }
    if (showWipePinSetup) {
        val mainHash = settings.pinHash
        val decoyHash = settings.decoyPinHash
        PinSetupDialog(
            onSavePin = { pin ->
                showWipePinSetup = false
                actions.updateSettings { it.copy(wipePinHash = AppSettings.hashPin(pin)) }
            },
            onDismiss = { showWipePinSetup = false },
            title = tr("Code d'effacement rapide", "Quick-wipe code", pl = "Kod szybkiego usuwania", uk = "Код швидкого видалення", es = "Código de borrado rápido", de = "Schnelllöschcode"),
            description = tr(
                "Choisissez un code à 4 chiffres, différent de votre code de verrouillage et du code leurre. Le saisir sur l'écran de verrouillage efface tout, sans confirmation.",
                "Choose a 4-digit code, different from your lock code and the decoy code. Entering it on the lock screen erases everything, with no confirmation.",
                pl = "Wybierz 4-cyfrowy kod, inny niż kod blokady i kod zastępczy. Wpisanie go na ekranie blokady usuwa wszystko, bez potwierdzenia.",
                uk = "Оберіть 4-значний код, відмінний від коду блокування та фальшивого коду. Введення його на екрані блокування стирає все, без підтвердження.",
                es = "Elige un código de 4 dígitos, distinto del código de bloqueo y del código señuelo. Introducirlo en la pantalla de bloqueo lo borra todo, sin confirmación.",
                de = "Wähle einen 4-stelligen Code, der sich vom Sperrcode und vom Tarncode unterscheidet. Gibst du ihn auf dem Sperrbildschirm ein, wird alles ohne Rückfrage gelöscht.",
            ),
            isRejected = { pin -> pinMatchesAny(pin, mainHash, decoyHash) },
            rejectedMessage = pinTakenMessage,
        )
    }
    if (showPregnancyDate) {
        PregnancyDateDialog(
            today = state.today,
            convention = TermConvention.forCurrentLanguage(),
            current = null,
            onConfirm = { lmp ->
                showPregnancyDate = false
                actions.updateSettings { it.startPregnancy(lmp) }
                // Un rappel de protection déjà posé ne doit pas arriver pendant la grossesse.
                scheduleProtectionReminder(context, null)
            },
            onDismiss = { showPregnancyDate = false },
        )
    }
    if (showPregnancyEndDate) {
        PregnancyEndDateDialog(
            today = state.today,
            lmp = settings.pregnancyLmpDate,
            initial = state.today,
            onConfirm = { endedOn ->
                showPregnancyEndDate = false
                pregnancyEndedOnDay = endedOn.toEpochDay()
                actions.updateSettings { it.endPregnancy() }
                scheduleProtectionReminder(context, null)
                showPostpartumOffer = true
            },
            onDismiss = { showPregnancyEndDate = false },
        )
    }
    if (showPostpartumOffer) {
        PostpartumOfferDialog(
            afterBirth = false,
            onKeepPaused = {
                showPostpartumOffer = false
                val endedOn = pregnancyEndedOnDay?.let { LocalDate.ofEpochDay(it) } ?: state.today
                actions.updateSettings { it.keepPostpartumPause(endedOn) }
            },
            onDismiss = { showPostpartumOffer = false },
        )
    }
    ImportDialogs(
        showSource = showImportSourceDialog,
        onDismiss = { showImportSourceDialog = false },
        actions = actions,
        onResult = { importResultMessage = it },
    )

    if (confirmFertility) {
        AlertDialog(
            onDismissRequest = { confirmFertility = false },
            title = { Text(tr("Afficher la fenêtre fertile ?", "Show the fertile window?", pl = "Pokazać dni płodne?", uk = "Показувати фертильне вікно?", es = "¿Mostrar la ventana fértil?", de = "Fruchtbares Fenster anzeigen?")) },
            text = { Text(tr("Cette estimation vient d'un calendrier : elle est souvent fausse, surtout si vos cycles sont irréguliers. Elle ne protège pas d'une grossesse et ne remplace pas une contraception.", "This estimate comes from a calendar: it is often wrong, especially if your cycles are irregular. It does not protect against pregnancy and does not replace contraception.", pl = "To szacunek kalendarzowy: często jest błędny, zwłaszcza przy nieregularnych cyklach. Nie chroni przed ciążą i nie zastępuje antykoncepcji.", uk = "Це календарна оцінка: вона часто буває хибною, особливо за нерегулярних циклів. Вона не захищає від вагітності й не замінює контрацепцію.", es = "Es una estimación de calendario: suele fallar, sobre todo si los ciclos son irregulares. No protege de un embarazo ni sustituye a un anticonceptivo.", de = "Das ist eine Kalenderschätzung: Sie ist oft falsch, besonders bei unregelmäßigen Zyklen. Sie schützt nicht vor einer Schwangerschaft und ersetzt keine Verhütung.")) },
            confirmButton = {
                TextButton(onClick = {
                    confirmFertility = false
                    actions.updateSettings { it.copy(showFertility = true) }
                }) { Text(tr("Activer", "Turn on", pl = "Włącz", uk = "Увімкнути", es = "Activar", de = "Aktivieren")) }
            },
            dismissButton = { TextButton(onClick = { confirmFertility = false }) { Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen")) } },
        )
    }

    if (confirmErase) {
        AlertDialog(
            onDismissRequest = { confirmErase = false },
            title = { Text(tr("Tout effacer ?", "Erase everything?", pl = "Usunąć wszystko?", uk = "Стерти все?", es = "¿Borrar todo?", de = "Alles löschen?")) },
            text = { Text(tr("Toutes vos journées et vos réglages seront supprimés de ce téléphone. Ce n'est pas réversible.", "All your days and settings will be deleted from this phone. This cannot be undone.", pl = "Wszystkie Twoje dni i ustawienia zostaną usunięte z tego telefonu. Tego nie można cofnąć.", uk = "Усі ваші дні та налаштування буде видалено з цього телефону. Це неможливо скасувати.", es = "Todos tus días y ajustes se eliminarán de este teléfono. No se puede deshacer.", de = "Alle deine Tage und Einstellungen werden von diesem Telefon gelöscht. Das lässt sich nicht rückgängig machen.") + eraseAllProfilesNote(state) + if (autoBackupAvailable) " " + tr("Les fichiers de sauvegarde déjà écrits hors de l'appli (dossier de sauvegarde automatique, exports) ne sont pas supprimés.", "Backup files already written outside the app (automatic backup folder, exports) are not deleted.", pl = "Pliki kopii zapisane już poza aplikacją (folder automatycznej kopii, eksporty) nie są usuwane.", uk = "Файли копій, уже записані поза застосунком (тека автоматичної копії, експорти), не видаляються.", es = "Los archivos de copia ya escritos fuera de la app (carpeta de copia automática, exportaciones) no se borran.", de = "Bereits außerhalb der App geschriebene Sicherungsdateien (Ordner der automatischen Sicherung, Exporte) werden nicht gelöscht.") else "") },
            confirmButton = {
                TextButton(onClick = {
                    confirmErase = false
                    actions.eraseAll()
                    // Avec le leurre, seules les données factices sont effacées : la vraie sauvegarde automatique n'est pas touchée.
                    if (!actions.isDecoy) onAllDataErased(context)
                }) { Text(tr("Effacer", "Erase", pl = "Usuń", uk = "Стерти", es = "Borrar", de = "Löschen")) }
            },
            dismissButton = { TextButton(onClick = { confirmErase = false }) { Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen")) } },
        )
    }
}

/** Vrai si [pin] correspond à l'un des codes déjà enregistrés (les absents sont ignorés). */
private fun pinMatchesAny(pin: String, vararg hashes: String?): Boolean =
    hashes.any { it != null && AppSettings.verifyPin(pin, it) }

/** Intertitre d'une carte de réglages : nomme ce que la personne veut faire, pas un format de fichier. */
@Composable
private fun DataSubtitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    // Toute la ligne est l'interrupteur (56 dp) ; le Switch lui-même n'est pas annoncé une seconde fois.
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
private fun CompanionAppRow(
    badge: String,
    name: String,
    description: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(badge, fontSize = 18.sp)
        }
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleSmall)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Pas de réglage de l'heure d'un rappel. */
private const val REMINDER_STEP_MINUTES = 15

private fun kotlinx.datetime.LocalTime.shiftMinutes(delta: Int): kotlinx.datetime.LocalTime {
    val seconds = (((toSecondOfDay() + delta * 60) % 86_400) + 86_400) % 86_400
    return kotlinx.datetime.LocalTime(seconds / 3600, (seconds % 3600) / 60)
}

/** « À 20:15 » : l'heure avec les minutes. */
private fun clockLabel(time: kotlinx.datetime.LocalTime): String {
    val hhmm = "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"
    return tr("À $hhmm", "At $hhmm", pl = "O $hhmm", uk = "О $hhmm", es = "A las $hhmm", de = "Um $hhmm Uhr")
}
