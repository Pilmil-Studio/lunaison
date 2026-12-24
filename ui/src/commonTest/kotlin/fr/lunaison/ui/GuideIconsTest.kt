package fr.lunaison.ui

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GuideIconsTest {
    @Test
    fun allGuideIconsHaveStandardDimensionsAndNonEmptyPaths() {
        val icons = listOf(
            GuideIcons.learnBook,
            GuideIcons.interactiveDiagrams,
            GuideIcons.respire,
            GuideIcons.sommelle,
        )
        assertEquals(4, icons.size)
        icons.forEach { icon ->
            assertEquals(24.dp, icon.defaultWidth, "${icon.name} defaultWidth")
            assertEquals(24.dp, icon.defaultHeight, "${icon.name} defaultHeight")
            assertEquals(24f, icon.viewportWidth, "${icon.name} viewportWidth")
            assertEquals(24f, icon.viewportHeight, "${icon.name} viewportHeight")
            assertTrue(icon.root.size > 0, "${icon.name} root should not be empty")
        }
    }
}
