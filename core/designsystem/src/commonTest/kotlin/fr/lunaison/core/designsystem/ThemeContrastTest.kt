package fr.lunaison.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.test.assertEquals
import kotlin.test.Test
import kotlin.test.assertTrue

/** Contraste WCAG 2 des paires de couleurs déclarées dans Theme.kt : 4,5:1 pour le texte, 3:1 pour bordures et états. */
class ThemeContrastTest {

    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private fun textPairs(c: ColorScheme) = listOf(
        "onBackground/background" to (c.onBackground to c.background),
        "onSurface/surface" to (c.onSurface to c.surface),
        "onPrimary/primary" to (c.onPrimary to c.primary),
        "onSecondary/secondary" to (c.onSecondary to c.secondary),
        "onPrimaryContainer/primaryContainer" to (c.onPrimaryContainer to c.primaryContainer),
        "onSecondaryContainer/secondaryContainer" to (c.onSecondaryContainer to c.secondaryContainer),
        "onSurfaceVariant/surfaceVariant" to (c.onSurfaceVariant to c.surfaceVariant),
        "onSurfaceVariant/surface" to (c.onSurfaceVariant to c.surface),
        "onSurfaceVariant/background" to (c.onSurfaceVariant to c.background),
        "primary/surface" to (c.primary to c.surface),
        "secondary/background" to (c.secondary to c.background),
        "onError/error" to (c.onError to c.error),
        "error/surface" to (c.error to c.surface),
        "error/background" to (c.error to c.background),
        "onErrorContainer/errorContainer" to (c.onErrorContainer to c.errorContainer),
        "onTertiary/tertiary" to (c.onTertiary to c.tertiary),
        "onTertiaryContainer/tertiaryContainer" to (c.onTertiaryContainer to c.tertiaryContainer),
    ) + containerPairs(c)

    /** Surfaces tonales : texte et texte secondaire lisibles sur toute l'échelle surfaceContainerLowest..Highest. */
    private fun containerPairs(c: ColorScheme) = listOf(
        "Lowest" to c.surfaceContainerLowest,
        "Low" to c.surfaceContainerLow,
        "" to c.surfaceContainer,
        "High" to c.surfaceContainerHigh,
        "Highest" to c.surfaceContainerHighest,
    ).flatMap { (name, bg) ->
        listOf(
            "onSurface/surfaceContainer$name" to (c.onSurface to bg),
            "onSurfaceVariant/surfaceContainer$name" to (c.onSurfaceVariant to bg),
        )
    }

    private fun stateAndBorderPairs(c: ColorScheme) = listOf(
        "outline/surface" to (c.outline to c.surface),
        "outline/background" to (c.outline to c.background),
        "outline/surfaceVariant" to (c.outline to c.surfaceVariant),
        "primary/surface (bordure sélectionnée)" to (c.primary to c.surface),
        "primary/surfaceContainerLow (puce choisie sur carte)" to (c.primary to c.surfaceContainerLow),
        "primary/surfaceContainer (bordure puce choisie)" to (c.primary to c.surfaceContainer),
        "primary/background (anneau aujourd'hui)" to (c.primary to c.background),
        "primary/primaryContainer" to (c.primary to c.primaryContainer),
        "outline/surfaceContainerLow (carte)" to (c.outline to c.surfaceContainerLow),
        "primary/surfaceContainerHigh (onglets)" to (c.primary to c.surfaceContainerHigh),
        "tertiary/background (filet fertile)" to (c.tertiary to c.background),
        "tertiary/surface (filet fertile)" to (c.tertiary to c.surface),
        "secondary/background (contour des traces)" to (c.secondary to c.background),
        "secondary/surface (contour des traces)" to (c.secondary to c.surface),
        // Bords en pointillés des jours prévus, dessinés sur leur teinte de fond (alpha 0,10 dans CalendarScreen).
        "secondary/fond prévu teinté (pointillés)" to (c.secondary to blend(c.secondary, 0.10f, c.background)),
        "phaseColor(FOLLICULAR)/surface" to (lerp(c.primary, c.primaryContainer, 0.35f) to c.surface),
        "phaseColor(FOLLICULAR)/background" to (lerp(c.primary, c.primaryContainer, 0.35f) to c.background),
    )

    /** Mélange [fg] translucide (opacité [alpha]) sur [bg] opaque : couleur réellement perçue. */
    private fun blend(fg: Color, alpha: Float, bg: Color) = Color(
        red = fg.red * alpha + bg.red * (1 - alpha),
        green = fg.green * alpha + bg.green * (1 - alpha),
        blue = fg.blue * alpha + bg.blue * (1 - alpha),
    )

    @Test
    fun textPairsReach4Point5() {
        val failures = AllColorSchemes.flatMap { (name, dark, scheme) ->
            textPairs(scheme).filter { contrast(it.second.first, it.second.second) < 4.5 }
                .map { "$name${if (dark) " sombre" else ""} ${it.first} = ${(kotlin.math.round(contrast(it.second.first, it.second.second) * 100) / 100).toString()}" }
        }
        assertTrue(failures.isEmpty(), "Texte sous 4,5:1 : $failures")
    }

    @Test
    fun bordersAndStatesReach3() {
        val failures = AllColorSchemes.flatMap { (name, dark, scheme) ->
            stateAndBorderPairs(scheme).filter { contrast(it.second.first, it.second.second) < 3.0 }
                .map { "$name${if (dark) " sombre" else ""} ${it.first} = ${(kotlin.math.round(contrast(it.second.first, it.second.second) * 100) / 100).toString()}" }
        }
        assertTrue(failures.isEmpty(), "Bordure ou état sous 3:1 : $failures")
    }

    @Test
    fun tonalChipContrastsReach4Point5() {
        AllColorSchemes.forEach { (name, dark, c) ->
            val tag = if (dark) "$name sombre" else "$name clair"
            assertEquals(dark, c.surface.luminance() < 0.5f, "$tag : détection clair/sombre par luminance")
            assertTrue(
                contrast(c.onSurface, c.surfaceContainer) >= 4.5,
                "$tag : onSurface/surfaceContainer < 4,5",
            )
            assertTrue(
                contrast(c.onSurfaceVariant, c.surfaceContainer) >= 4.5,
                "$tag : onSurfaceVariant/surfaceContainer < 4,5",
            )
            assertTrue(
                contrast(c.onPrimaryContainer, c.primaryContainer) >= 4.5,
                "$tag : onPrimaryContainer/primaryContainer < 4,5",
            )
        }
    }

    @Test
    fun skyAndWarmPageStayReadable() {
        AllColorSchemes.forEach { (name, dark, c) ->
            nightSky(c).forEach { assertTrue(contrast(Color(0xFFFFF7EC), it) >= 4.5, "$name $dark : texte du ciel") }
            assertTrue(contrast(c.onSurfaceVariant, pageColor(c)) >= 4.5, "$name $dark : texte secondaire sur la page")
            assertTrue(contrast(c.onBackground, pageColor(c)) >= 4.5, "$name $dark : texte sur la page")
        }
    }

    @Test
    fun blendEndpoints() {
        val fg = Color(0xFF204060)
        val bg = Color(0xFFF0F0F0)
        assertEquals(fg.red, blend(fg, 1f, bg).red, 0.01f)
        assertEquals(bg.blue, blend(fg, 0f, bg).blue, 0.01f)
    }

    // Thème dynamique Android (Material You) : couleurs tirées du fond d'écran, donc non testables hors appareil.
    // Le calendrier n'y utilise que des rôles du jeu (tertiary, secondary…) : à contrôler à la main sur un appareil.
}
