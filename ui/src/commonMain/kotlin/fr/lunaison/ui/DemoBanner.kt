package fr.lunaison.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.lunaison.core.model.tr

internal fun demoLauncherLabel(): String = tr(
    "Découvrir avec des données fictives",
    "Explore with sample data",
    pl = "Wypróbuj na przykładowych danych",
    uk = "Переглянути приклад",
    es = "Explorar con datos ficticios",
    de = "Mit Beispieldaten entdecken",
)

/**
 * Bandeau permanent affiché en haut de l'application pendant le mode « Données fictives ».
 * Un seul bouton permet de quitter la session en mémoire et de revenir immédiatement aux données d'avant.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DemoBanner(
    mainOnboarded: Boolean,
    onExit: () -> Unit,
) {
    val exitLabel = if (mainOnboarded) {
        tr(
            "Revenir à mes données",
            "Return to my data",
            pl = "Wróć do moich danych",
            uk = "Повернутися до моїх даних",
            es = "Volver a mis datos",
            de = "Zurück zu meinen Daten",
        )
    } else {
        tr(
            "Revenir à l'accueil",
            "Return to welcome",
            pl = "Wróć do powitania",
            uk = "Повернутися до вітання",
            es = "Volver al inicio",
            de = "Zurück zum Start",
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            Text(
                tr(
                    "Données fictives",
                    "Sample data",
                    pl = "Dane przykładowe",
                    uk = "Вигадані дані",
                    es = "Datos ficticios",
                    de = "Beispieldaten",
                ),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
            TextButton(
                onClick = onExit,
                modifier = Modifier.align(Alignment.CenterVertically),
                colors = ButtonDefaults.textButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
            ) {
                Text(exitLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
