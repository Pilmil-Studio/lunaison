package fr.lunaison.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.foundation.clickable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import fr.lunaison.core.model.tr
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class LunaButtonStyle { Primary, Accent, Outlined, Quiet }

/** Bouton toujours libellé, avec une hauteur généreuse pour les actions principales. */
@Composable
fun LunaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: LunaButtonStyle = LunaButtonStyle.Primary,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
    val colors = MaterialTheme.colorScheme
    when (style) {
        LunaButtonStyle.Primary -> Button(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().heightIn(min = 58.dp),
            enabled = enabled,
            shape = CircleShape,
            content = content,
        )
        LunaButtonStyle.Accent -> Button(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().heightIn(min = 58.dp),
            enabled = enabled,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = colors.secondary, contentColor = colors.onSecondary),
            content = content,
        )
        LunaButtonStyle.Outlined -> OutlinedButton(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
            enabled = enabled,
            shape = CircleShape,
            border = BorderStroke(2.dp, colors.primary),
            content = content,
        )
        LunaButtonStyle.Quiet -> TextButton(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
            enabled = enabled,
            content = content,
        )
    }
}

/** Titre de section, annoncé comme tel par TalkBack. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.semantics { heading() },
    )
}

/**
 * Carte de contenu : papier clair à ombre douce le jour, surface tonale cernée d'un filet la nuit, coins de 26 dp.
 * Avec [featured], la carte est mise en avant sur `primaryContainer` (information principale de l'écran).
 * [container] permet une autre teinte tonale (par exemple `secondaryContainer`) ; le texte s'y adapte seul.
 */
@Composable
fun LunaCard(
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    container: Color = if (featured) MaterialTheme.colorScheme.primaryContainer else paperColor(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = container, contentColor = contentColorFor(container)),
        elevation = cardShadow(),
        border = cardBorder(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

private val CardShape = RoundedCornerShape(26.dp)

/** Surface d'une carte : papier clair et ombre douce le jour, surface tonale et filet la nuit. */
@Composable
fun paperColor(): Color {
    val colors = MaterialTheme.colorScheme
    return if (colors.surface.luminance() < 0.5f) colors.surfaceContainerLow else colors.surface
}

@Composable
private fun cardShadow() = CardDefaults.cardElevation(
    defaultElevation = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) 0.dp else 4.dp,
)
private val ChipShape = RoundedCornerShape(16.dp)

@Composable
private fun cardBorder(): BorderStroke? {
    val colors = MaterialTheme.colorScheme
    return if (colors.surface.luminance() < 0.5f) BorderStroke(1.dp, colors.onSurface.copy(alpha = 0.08f)) else null
}

/**
 * Carte tonale repliable. Fermée, elle montre le [title] et un [summary] d'une ligne ; ouverte, elle révèle [content].
 * L'état est porté par l'appelant ([expanded], [onExpandedChange]). Accessible : rôle bouton, état « déplié » ou « replié »
 * annoncé, zone tactile d'au moins 64 dp. Le changement de taille est animé.
 */
@Composable
fun CollapsibleSection(
    title: String,
    summary: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    content: @Composable ColumnScope.() -> Unit,
) {
    val haptics = rememberHaptics()
    val stateText = if (expanded) {
        tr("Déplié", "Expanded", pl = "Rozwinięte", uk = "Розгорнуто", es = "Desplegado", de = "Aufgeklappt")
    } else {
        tr("Replié", "Collapsed", pl = "Zwinięte", uk = "Згорнуто", es = "Plegado", de = "Zugeklappt")
    }
    val actionText = if (expanded) {
        tr("Replier", "Collapse", pl = "Zwiń", uk = "Згорнути", es = "Plegar", de = "Zuklappen")
    } else {
        tr("Déplier", "Expand", pl = "Rozwiń", uk = "Розгорнути", es = "Desplegar", de = "Aufklappen")
    }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f)
    Card(
        modifier = modifier.fillMaxWidth().animateContentSize(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = container, contentColor = contentColorFor(container)),
        elevation = cardShadow(),
        border = cardBorder(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = actionText, role = Role.Button) {
                    haptics.selection()
                    onExpandedChange(!expanded)
                }
                .semantics(mergeDescendants = true) { stateDescription = stateText }
                .heightIn(min = 64.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (!expanded && summary.isNotBlank()) {
                    Text(
                        summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(28.dp).rotate(rotation))
        }
        if (expanded) {
            Column(
                Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content,
            )
        }
    }
}

/** Variante de [CollapsibleSection] qui garde elle-même son état (conservé à la rotation de l'écran). */
@Composable
fun CollapsibleSection(
    title: String,
    summary: String,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    container: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    content: @Composable ColumnScope.() -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    CollapsibleSection(title, summary, expanded, { expanded = it }, modifier, container, content)
}

/**
 * Barre segmentée à choix unique (2 à 4 options courtes). Un second toucher sur l'option choisie la désélectionne
 * ([onSelect] reçoit alors null) sauf si [allowDeselect] est faux. La sélection est signalée par la couleur, la bordure
 * et, sans [leading], une coche. [leading] ajoute un pictogramme facultatif devant chaque option.
 */
@Composable
fun <T> SegmentedChoice(
    options: List<T>,
    selected: T?,
    onSelect: (T?) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    allowDeselect: Boolean = true,
    leading: (@Composable (T) -> Unit)? = null,
) {
    val haptics = rememberHaptics()
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    val itemShape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerHigh)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val background by animateColorAsState(if (isSelected) colors.primaryContainer else Color.Transparent)
            val content = if (isSelected) colors.onPrimaryContainer else colors.onSurface
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = if (leading != null) 64.dp else 48.dp)
                    .clip(itemShape)
                    .background(background)
                    .then(if (isSelected) Modifier.border(2.dp, colors.primary, itemShape) else Modifier)
                    .selectable(selected = isSelected, role = Role.RadioButton) {
                        haptics.selection()
                        onSelect(if (isSelected && allowDeselect) null else option)
                    }
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalContentColor provides content) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        when {
                            leading != null -> leading(option)
                            isSelected -> Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        SingleLineLabel(label(option))
                    }
                }
            }
        }
    }
}

/** Libellé sur une seule ligne, jamais coupé au milieu d'un mot : la taille diminue (jusqu'à 9 sp) puis, en dernier recours, une ellipse. */
@Composable
private fun SingleLineLabel(text: String) {
    val base = MaterialTheme.typography.labelMedium
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val available = constraints.maxWidth
        // Mesure à la composition (et non après coup) pour que la taille soit juste dès la première image.
        var scale = 1f
        while (scale > MIN_LABEL_SCALE) {
            val width = measurer.measure(text, base.copy(fontSize = base.fontSize * scale), maxLines = 1, softWrap = false).size.width
            if (width <= available) break
            scale -= 0.04f
        }
        Text(
            text,
            style = base.copy(fontSize = base.fontSize * scale),
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private const val MIN_LABEL_SCALE = 0.75f

/**
 * Onglets segmentés pleine largeur pour passer d'une sous-vue à l'autre (par exemple Jour / Semaine / Mois).
 * Toujours une option active : choisir l'onglet actif ne fait rien. Rôle « onglet » pour TalkBack.
 */
@Composable
fun <T> SegmentedTabs(
    tabs: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(colors.surfaceContainerHigh)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tabs.forEach { tab ->
            val isSelected = tab == selected
            val background by animateColorAsState(if (isSelected) colors.primary else Color.Transparent)
            val content by animateColorAsState(if (isSelected) colors.onPrimary else colors.onSurfaceVariant)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(background)
                    .selectable(selected = isSelected, role = Role.Tab) {
                        if (!isSelected) {
                            haptics.selection()
                            onSelect(tab)
                        }
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label(tab),
                    style = MaterialTheme.typography.labelMedium,
                    color = content,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }
        }
    }
}

/** Petite pastille tonale pour résumer une donnée (« 28 jours », « Flux moyen »), avec une icône facultative. */
@Composable
fun InfoPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    container: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(container)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColorFor(container), modifier = Modifier.size(16.dp))
        }
        Text(text, style = MaterialTheme.typography.labelMedium, color = contentColorFor(container))
    }
}

/** Pastilles tonales à choix, une ou plusieurs selon l'usage. La sélection ne repose pas sur la couleur seule : coche visible et bordure de 1,5 dp. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChoiceChips(
    options: List<T>,
    label: (T) -> String,
    isSelected: (T) -> Boolean,
    onToggle: (T) -> Unit,
    modifier: Modifier = Modifier,
    showCheckmark: Boolean = true,
) {
    val haptics = rememberHaptics()
    val colors = MaterialTheme.colorScheme
    FlowRow(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { option ->
            val selected = isSelected(option)
            FilterChip(
                selected = selected,
                onClick = {
                    haptics.selection()
                    onToggle(option)
                },
                label = { Text(label(option), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(vertical = 10.dp)) },
                leadingIcon = if (selected && showCheckmark) {
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                } else {
                    null
                },
                shape = ChipShape,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = colors.outlineVariant.copy(alpha = 0.45f),
                    selectedBorderColor = colors.primary,
                    borderWidth = 1.dp,
                    selectedBorderWidth = 1.5.dp,
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = colors.surfaceContainer,
                    labelColor = colors.onSurface,
                    iconColor = colors.onSurfaceVariant,
                    selectedContainerColor = colors.primaryContainer,
                    selectedLabelColor = colors.onPrimaryContainer,
                    selectedLeadingIconColor = colors.onPrimaryContainer,
                ),
            )
        }
    }
}
