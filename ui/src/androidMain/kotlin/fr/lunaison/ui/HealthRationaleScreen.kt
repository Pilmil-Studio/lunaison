package fr.lunaison.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.lunaison.core.model.tr

/**
 * Écran de justification des permissions Health Connect (ACTION_SHOW_PERMISSIONS_RATIONALE,
 * VIEW_PERMISSION_USAGE). Explique en clair ce que Lunaison lit, pourquoi, et ce qu'elle ne fait pas.
 */
@Composable
fun HealthRationaleScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                tr("Pourquoi Lunaison lit Health Connect", "Why Lunaison reads Health Connect", pl = "Dlaczego Lunaison czyta Health Connect", uk = "Чому Lunaison читає Health Connect", es = "Por qué Lunaison lee Health Connect", de = "Warum Lunaison Health Connect liest"),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                tr(
                    fr = "Lunaison demande deux autorisations, en lecture seule. La première porte sur les données de règles (périodes et flux). La seconde, facultative, porte sur leur historique : sans elle, seuls les 30 jours qui précèdent l'autorisation sont lus.",
                    en = "Lunaison asks for two read-only permissions. The first covers menstruation data (periods and flow). The second, optional, covers its history: without it, only the 30 days before the permission was granted are read.",
                    pl = "Lunaison prosi o dwa uprawnienia, tylko do odczytu. Pierwsze dotyczy danych o miesiączkach (okresy i natężenie). Drugie, opcjonalne, dotyczy ich historii: bez niego odczytywane jest tylko 30 dni sprzed przyznania zgody.",
                    uk = "Lunaison просить два дозволи, лише на читання. Перший стосується даних про менструації (періоди й інтенсивність). Другий, необов'язковий, стосується їхньої історії: без нього читаються лише 30 днів перед наданням дозволу.",
                    es = "Lunaison pide dos permisos, solo de lectura. El primero es para los datos de menstruación (periodos y flujo). El segundo, opcional, es para su historial: sin él, solo se leen los 30 días anteriores a la concesión del permiso.",
                    de = "Lunaison fragt zwei Berechtigungen an, beide nur zum Lesen. Die erste betrifft Menstruationsdaten (Perioden und Stärke). Die zweite, freiwillige, betrifft deren Verlauf: Ohne sie werden nur die 30 Tage vor der Berechtigung gelesen.",
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                tr(
                    fr = "Elles servent uniquement à importer votre historique depuis une autre appli. La lecture n'a lieu que lorsque vous la lancez depuis l'écran d'import, jamais en arrière-plan.",
                    en = "They are only used to import your history from another app. Reading only happens when you start it from the import screen, never in the background.",
                    pl = "Służą tylko do zaimportowania historii z innej aplikacji. Odczyt następuje wyłącznie wtedy, gdy uruchomisz go z ekranu importu, nigdy w tle.",
                    uk = "Вони потрібні лише для імпорту вашої історії з іншого застосунку. Читання відбувається тільки тоді, коли ви запускаєте його з екрана імпорту, ніколи у фоновому режимі.",
                    es = "Solo sirven para importar tu historial desde otra aplicación. La lectura solo se hace cuando la inicias desde la pantalla de importación, nunca en segundo plano.",
                    de = "Sie dienen allein dazu, deinen Verlauf aus einer anderen App zu importieren. Gelesen wird nur, wenn du es auf dem Importbildschirm startest, nie im Hintergrund.",
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                tr(
                    fr = "Avant toute écriture, Lunaison vous montre un aperçu et vous demande confirmation. Vos saisies dans Lunaison ne sont jamais écrasées. Lunaison n'écrit rien dans Health Connect.",
                    en = "Before anything is written, Lunaison shows you a preview and asks for your confirmation. What you logged in Lunaison is never overwritten. Lunaison writes nothing to Health Connect.",
                    pl = "Zanim cokolwiek zostanie zapisane, Lunaison pokazuje podgląd i prosi o potwierdzenie. To, co zapisano w Lunaison, nigdy nie jest nadpisywane. Lunaison nic nie zapisuje w Health Connect.",
                    uk = "Перш ніж щось записати, Lunaison показує попередній перегляд і просить підтвердження. Ваші записи в Lunaison ніколи не перезаписуються. Lunaison нічого не записує в Health Connect.",
                    es = "Antes de escribir nada, Lunaison te muestra una vista previa y pide confirmación. Lo que anotaste en Lunaison nunca se sobrescribe. Lunaison no escribe nada en Health Connect.",
                    de = "Bevor etwas geschrieben wird, zeigt Lunaison eine Vorschau und bittet um Bestätigung. Was du in Lunaison eingetragen hast, wird nie überschrieben. Lunaison schreibt nichts in Health Connect.",
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                tr(
                    fr = "Lunaison n'a pas d'accès à Internet : les données lues restent sur ce téléphone et Lunaison ne les envoie à personne. Une fois importées, elles font partie de votre journal, y compris des sauvegardes, exports et partages que vous activez ou lancez. Vous pouvez retirer l'autorisation à tout moment dans les réglages de Health Connect.",
                    en = "Lunaison has no Internet access: the data it reads stays on this phone and Lunaison does not send it to anyone. Once imported, it is part of your journal, including the backups, exports and shares that you turn on or start. You can remove the permission at any time in Health Connect settings.",
                    pl = "Lunaison nie ma dostępu do internetu: odczytane dane zostają na tym telefonie, a Lunaison nikomu ich nie wysyła. Po zaimportowaniu są częścią Twojego dziennika, także w kopiach zapasowych, eksportach i udostępnieniach, które włączasz lub uruchamiasz. Zgodę możesz cofnąć w każdej chwili w ustawieniach Health Connect.",
                    uk = "Lunaison не має доступу до інтернету: прочитані дані залишаються на цьому телефоні, і Lunaison нікому їх не надсилає. Після імпорту вони є частиною вашого щоденника, зокрема в резервних копіях, експортах і поширеннях, які ви вмикаєте або запускаєте. Дозвіл можна відкликати будь-коли в налаштуваннях Health Connect.",
                    es = "Lunaison no tiene acceso a Internet: los datos leídos se quedan en este teléfono y Lunaison no los envía a nadie. Una vez importados, forman parte de tu diario, incluidas las copias de seguridad, las exportaciones y lo que compartas, que tú activas o inicias. Puedes retirar el permiso en cualquier momento en los ajustes de Health Connect.",
                    de = "Lunaison hat keinen Internetzugriff: Die gelesenen Daten bleiben auf diesem Telefon und Lunaison sendet sie an niemanden. Nach dem Import gehören sie zu deinem Tagebuch, auch in Sicherungen, Exporten und Freigaben, die du aktivierst oder startest. Du kannst die Berechtigung jederzeit in den Health-Connect-Einstellungen entziehen.",
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedButton(onClick = { openLink(context, Links.PRIVACY) }) {
                Text(tr("Lire la politique de confidentialité", "Read the privacy policy", pl = "Przeczytaj politykę prywatności", uk = "Прочитати політику конфіденційності", es = "Leer la política de privacidad", de = "Datenschutzerklärung lesen"))
            }
            TextButton(onClick = onClose) {
                Text(tr("Fermer", "Close", pl = "Zamknij", uk = "Закрити", es = "Cerrar", de = "Schließen"))
            }
        }
    }
}
