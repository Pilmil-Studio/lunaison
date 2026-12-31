package fr.lunaison.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertTrue

class PilmilAccessibilityAuditTest {

    private fun contrastRatio(a: Color, b: Color): Double {
        val l1 = a.luminance().toDouble()
        val l2 = b.luminance().toDouble()
        val light = maxOf(l1, l2)
        val dark = minOf(l1, l2)
        return (light + 0.05) / (dark + 0.05)
    }

    @Test
    fun `toutes les palettes respectent WCAG AA pour le texte et les contours fonctionnels`() {
        for ((name, isDark, scheme) in AllColorSchemes) {
            val tag = "$name/${if (isDark) "dark" else "light"}"
            assertTrue(contrastRatio(scheme.onBackground, scheme.background) >= 4.5, "$tag onBackground/background")
            assertTrue(contrastRatio(scheme.onSurface, scheme.surface) >= 4.5, "$tag onSurface/surface")
            assertTrue(contrastRatio(scheme.onSurfaceVariant, scheme.surface) >= 4.5, "$tag onSurfaceVariant/surface")
            assertTrue(contrastRatio(scheme.onPrimary, scheme.primary) >= 4.5, "$tag onPrimary/primary")
            assertTrue(contrastRatio(scheme.onSecondary, scheme.secondary) >= 4.5, "$tag onSecondary/secondary")
            assertTrue(contrastRatio(scheme.primary, scheme.background) >= 3.0, "$tag primary/background")
            assertTrue(contrastRatio(scheme.primary, scheme.surface) >= 3.0, "$tag primary/surface")
            assertTrue(contrastRatio(scheme.outline, scheme.surface) >= 3.0, "$tag outline/surface")
        }
    }

    @Test
    fun `surfaces Pilmil et widget clair et sombre respectent WCAG AA`() {
        // Clair : encre #141413, muted #5A5854, accent #4A2C4F sur fond #F9F8F6
        val lightBg = Color(0xFFF9F8F6)
        assertTrue(contrastRatio(Color(0xFF141413), lightBg) >= 4.5)
        assertTrue(contrastRatio(Color(0xFF5A5854), lightBg) >= 4.5)
        assertTrue(contrastRatio(Color(0xFF4A2C4F), lightBg) >= 4.5)
        assertTrue(contrastRatio(lightBg, Color(0xFF4A2C4F)) >= 4.5)

        // Sombre : encre #F2F0EB, muted #B8B4AC, accent #E8C9DA sur fond #111110
        val darkBg = Color(0xFF111110)
        assertTrue(contrastRatio(Color(0xFFF2F0EB), darkBg) >= 4.5)
        assertTrue(contrastRatio(Color(0xFFB8B4AC), darkBg) >= 4.5)
        assertTrue(contrastRatio(Color(0xFFE8C9DA), darkBg) >= 4.5)
        assertTrue(contrastRatio(darkBg, Color(0xFFE8C9DA)) >= 4.5)
    }
}
