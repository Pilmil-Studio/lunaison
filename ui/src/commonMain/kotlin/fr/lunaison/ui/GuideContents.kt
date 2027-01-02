package fr.lunaison.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import fr.lunaison.core.content.Section
import kotlinx.coroutines.launch

@Composable
internal fun rememberGuideContents(headings: List<String>): GuideContents =
    remember(headings) { GuideContents(headings) }

@OptIn(ExperimentalFoundationApi::class)
internal class GuideContents(private val headings: List<String>) {
    private val destinations = headings.map { BringIntoViewRequester() }

    @Composable
    fun Menu(initiallyExpanded: Boolean = false) {
        if (headings.size < 2) return
        var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
        val scope = rememberCoroutineScope()
        // Inclut le début du texte qui suit le titre dans la partie amenée à l’écran.
        val readingArea = Rect(0f, 0f, 1f, with(LocalDensity.current) { 200.dp.toPx() })
        val expansionStatus = if (expanded) {
            tr6("Déplié", "Expanded", "Rozwinięty", "Розгорнуто", "Desplegado", "Ausgeklappt")
        } else {
            tr6("Replié", "Collapsed", "Zwinięty", "Згорнуто", "Plegado", "Eingeklappt")
        }

        Column {
            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth().semantics { stateDescription = expansionStatus },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(tr6("Sommaire", "Contents", "Spis treści", "Зміст", "Contenido", "Inhalt"))
                    Icon(
                        if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                    )
                }
            }
            if (expanded) {
                headings.forEachIndexed { index, heading ->
                    TextButton(
                        onClick = { scope.launch { destinations[index].bringIntoView(readingArea) } },
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp).heightIn(min = 48.dp),
                    ) {
                        Text(heading, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }

    @Composable
    fun Heading(index: Int) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            headings[index],
            modifier = Modifier.bringIntoViewRequester(destinations[index]).padding(vertical = 8.dp).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
internal fun GuideContents.Paragraphs(sections: List<Section>) {
    sections.forEachIndexed { index, section ->
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Heading(index)
            section.paragraphs.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
        }
    }
}
