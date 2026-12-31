package fr.lunaison.ui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AccessibilityStaticAuditTest {

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")).absoluteFile
        while (dir.parentFile != null && !File(dir, "settings.gradle.kts").exists()) {
            dir = dir.parentFile
        }
        return dir
    }

    @Test
    fun `nouveaux composants Pilmil respectent zero Card zero ombre zero emoji et cibles 48dp`() {
        val root = repoRoot()
        val auditedFiles = listOf(
            "ui/src/commonMain/kotlin/fr/lunaison/ui/backup/BackupComparisonUi.kt",
            "ui/src/commonMain/kotlin/fr/lunaison/ui/PlatformParityUi.kt",
            "ui/src/commonMain/kotlin/fr/lunaison/ui/SymptothermalUi.kt",
            "ui/src/commonMain/kotlin/fr/lunaison/ui/CycleVariabilityUi.kt",
            "ui/src/androidMain/kotlin/fr/lunaison/ui/ImportDialogs.kt",
        )
        val emojiRegex = Regex("[\\x{1F300}-\\x{1FAFF}\\x{2600}-\\x{27BF}]")
        val forbiddenShadow = Regex("""shadowElevation\s*=\s*[1-9]""")
        val forbiddenCard = Regex("""\b(ElevatedCard|Card)\s*\(""")

        for (rel in auditedFiles) {
            val file = File(root, rel)
            assertTrue(file.exists(), "Fichier manquant : $rel")
            val text = file.readText()
            assertFalse(forbiddenCard.containsMatchIn(text), "Card interdite dans $rel")
            assertFalse(forbiddenShadow.containsMatchIn(text), "shadowElevation > 0 dans $rel")
            assertFalse(emojiRegex.containsMatchIn(text), "Emoji interdit dans $rel")
            assertTrue("heightIn(min = 48.dp)" in text, "Cible tactile 48.dp absente de $rel")
        }
    }

    @Test
    fun `configuration iOS declare les six langues PrivacyInfo et orientations`() {
        val root = repoRoot()
        val languages = listOf("fr", "en", "de", "es", "pl", "uk")
        val requiredKeys = listOf(
            "NSCameraUsageDescription",
            "NSFaceIDUsageDescription",
            "NSHealthShareUsageDescription",
        )
        for (lang in languages) {
            val stringsFile = File(root, "iosApp/Lunaison/$lang.lproj/InfoPlist.strings")
            assertTrue(stringsFile.exists(), "InfoPlist.strings manquant pour $lang")
            val content = stringsFile.readText()
            for (key in requiredKeys) {
                assertTrue("\"$key\"" in content, "Clé $key absente pour $lang")
            }
        }

        val infoPlist = File(root, "iosApp/Lunaison/Info.plist").readText()
        assertTrue("UIInterfaceOrientationPortrait" in infoPlist)
        assertTrue("UIInterfaceOrientationLandscapeLeft" in infoPlist)
        assertTrue("UIInterfaceOrientationLandscapeRight" in infoPlist)
        assertTrue("ITSAppUsesNonExemptEncryption" in infoPlist)

        val privacy = File(root, "iosApp/Lunaison/PrivacyInfo.xcprivacy").readText()
        assertTrue("<key>NSPrivacyTracking</key>\n\t<false/>" in privacy)
        assertTrue("CA92.1" in privacy)
        assertTrue("35F9.1" in privacy)
        assertTrue("C617.1" in privacy)
    }
}
