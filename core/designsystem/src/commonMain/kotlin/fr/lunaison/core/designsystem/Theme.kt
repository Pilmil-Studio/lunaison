package fr.lunaison.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Palette « nuit de lune » : prune profonde, rose terre et crème. Contrastes de texte de 4,5:1 minimum.
 * Le rouge vif est évité : les règles ne sont ni une alerte ni une erreur.
 */
object LunaColors {
    val Plum = Color(0xFF4A2C4F)
    val PlumSoft = Color(0xFFF1E2EA)
    val Clay = Color(0xFFA8473F)
    val ClaySoft = Color(0xFFF6DCD6)
    val Cream = Color(0xFFFBF5F2)
    val Paper = Color(0xFFFFFCFA)
    val Ink = Color(0xFF2A1F2D)
    val InkMuted = Color(0xFF5E5162)
    /** Terre cuite sobre : réservée à l'effacement et à l'erreur de code PIN, toujours avec un texte. */
    val Error = Color(0xFF9C3B2B)
    val OnError = Color(0xFFFFFBF8)
    val ErrorContainer = Color(0xFFF6DCD6)
    val ErrorNight = Color(0xFFF2A99B)
    val OnErrorNight = Color(0xFF2A0F0A)
    val ErrorContainerNight = Color(0xFF4A2A2C)
    val Line = Color(0xFFE7DCE0)
    val Outline = Color(0xFF85738A)

    val Night = Color(0xFF1A1220)
    val NightSurface = Color(0xFF241A2B)
    val NightContainer = Color(0xFF34263C)
    val Moon = Color(0xFFE8C9DA)
    val ClayNight = Color(0xFFE39A8F)
    val ClayNightSoft = Color(0xFF4A2A2C)
    val TextNight = Color(0xFFF1E6EC)
    val TextNightMuted = Color(0xFFC2B2C0)
}

private val LightColors: ColorScheme = lightColorScheme(
    primary = LunaColors.Plum,
    onPrimary = LunaColors.Paper,
    primaryContainer = LunaColors.PlumSoft,
    onPrimaryContainer = LunaColors.Plum,
    secondary = LunaColors.Clay,
    onSecondary = LunaColors.Paper,
    secondaryContainer = LunaColors.ClaySoft,
    onSecondaryContainer = LunaColors.Ink,
    // Fertile : bleu-vert/bleu/vert, teinte distincte de primary et secondary. Contraste tertiary/background / surface 5,66 / 5,98 ; onTertiary 5,98 ; conteneur 8,21.
    tertiary = Color(0xFF2F6B6B),
    onTertiary = Color(0xFFFFFCFA),
    tertiaryContainer = Color(0xFFD6EAE8),
    onTertiaryContainer = Color(0xFF1D4747),
    background = LunaColors.Cream,
    onBackground = LunaColors.Ink,
    surface = LunaColors.Paper,
    onSurface = LunaColors.Ink,
    surfaceVariant = LunaColors.PlumSoft,
    onSurfaceVariant = LunaColors.InkMuted,
    outline = LunaColors.Outline,
    outlineVariant = LunaColors.Line,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6ECEE),
    surfaceContainer = Color(0xFFF3E6EC),
    surfaceContainerHigh = Color(0xFFE7D9E1),
    surfaceContainerHighest = Color(0xFFDBCED5),
    surfaceDim = Color(0xFFD4C7CE),
    surfaceBright = Color(0xFFFFFFFF),
    error = LunaColors.Error,
    onError = LunaColors.OnError,
    errorContainer = LunaColors.ErrorContainer,
    onErrorContainer = LunaColors.Ink,
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = LunaColors.Moon,
    onPrimary = LunaColors.Night,
    primaryContainer = LunaColors.NightContainer,
    onPrimaryContainer = LunaColors.Moon,
    secondary = LunaColors.ClayNight,
    onSecondary = LunaColors.Night,
    secondaryContainer = LunaColors.ClayNightSoft,
    onSecondaryContainer = LunaColors.TextNight,
    // Fertile : bleu-vert/bleu/vert, teinte distincte de primary et secondary. Contraste tertiary/background / surface 9,76 / 8,94 ; onTertiary 9,76 ; conteneur 8,56.
    tertiary = Color(0xFF7FCBC4),
    onTertiary = Color(0xFF1A1220),
    tertiaryContainer = Color(0xFF1F4545),
    onTertiaryContainer = Color(0xFFCBEFEA),
    background = LunaColors.Night,
    onBackground = LunaColors.TextNight,
    surface = LunaColors.NightSurface,
    onSurface = LunaColors.TextNight,
    surfaceVariant = LunaColors.NightContainer,
    onSurfaceVariant = LunaColors.TextNightMuted,
    outline = LunaColors.TextNightMuted,
    outlineVariant = LunaColors.NightContainer,
    surfaceContainerLowest = Color(0xFF150E1A),
    surfaceContainerLow = Color(0xFF241A2B),
    surfaceContainer = Color(0xFF2C2034),
    surfaceContainerHigh = Color(0xFF3C2F44),
    surfaceContainerHighest = Color(0xFF463A4E),
    surfaceDim = Color(0xFF1A1220),
    surfaceBright = Color(0xFF4C4053),
    error = LunaColors.ErrorNight,
    onError = LunaColors.OnErrorNight,
    errorContainer = LunaColors.ErrorContainerNight,
    onErrorContainer = LunaColors.TextNight,
)

private val SageLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF2E5443),
    onPrimary = Color(0xFFFAFBF8),
    primaryContainer = Color(0xFFDCE9E1),
    onPrimaryContainer = Color(0xFF1F3B2E),
    secondary = Color(0xFF8C4F38),
    onSecondary = Color(0xFFFAFBF8),
    secondaryContainer = Color(0xFFF3DDD4),
    onSecondaryContainer = Color(0xFF2B221E),
    // Fertile : bleu-vert/bleu/vert, teinte distincte de primary et secondary. Contraste tertiary/background / surface 6,16 / 6,46 ; onTertiary 6,46 ; conteneur 8,85.
    tertiary = Color(0xFF35607F),
    onTertiary = Color(0xFFFAFBF8),
    tertiaryContainer = Color(0xFFD7E5F0),
    onTertiaryContainer = Color(0xFF1F3D52),
    background = Color(0xFFF4F6F1),
    onBackground = Color(0xFF1E2923),
    surface = Color(0xFFFAFBF8),
    onSurface = Color(0xFF1E2923),
    surfaceVariant = Color(0xFFDCE9E1),
    onSurfaceVariant = Color(0xFF495950),
    outline = Color(0xFF6F8277),
    outlineVariant = Color(0xFFD8E0DA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFE8F0E9),
    surfaceContainer = Color(0xFFE1ECE4),
    surfaceContainerHigh = Color(0xFFD3E0D8),
    surfaceContainerHighest = Color(0xFFC8D4CD),
    surfaceDim = Color(0xFFC2CDC6),
    surfaceBright = Color(0xFFFFFFFF),
    error = LunaColors.Error,
    onError = LunaColors.OnError,
    errorContainer = LunaColors.ErrorContainer,
    onErrorContainer = LunaColors.Ink,
)

private val SageDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFB4D6C4),
    onPrimary = Color(0xFF121C17),
    primaryContainer = Color(0xFF24382E),
    onPrimaryContainer = Color(0xFFB4D6C4),
    secondary = Color(0xFFE0A189),
    onSecondary = Color(0xFF121C17),
    secondaryContainer = Color(0xFF472C22),
    onSecondaryContainer = Color(0xFFE8EFEA),
    // Fertile : bleu-vert/bleu/vert, teinte distincte de primary et secondary. Contraste tertiary/background / surface 8,31 / 7,45 ; onTertiary 8,31 ; conteneur 8,19.
    tertiary = Color(0xFF8DB8DA),
    onTertiary = Color(0xFF121C17),
    tertiaryContainer = Color(0xFF24425A),
    onTertiaryContainer = Color(0xFFD3E6F4),
    background = Color(0xFF121C17),
    onBackground = Color(0xFFE8EFEA),
    surface = Color(0xFF1A2620),
    onSurface = Color(0xFFE8EFEA),
    surfaceVariant = Color(0xFF24382E),
    onSurfaceVariant = Color(0xFFB1C2B8),
    outline = Color(0xFFB1C2B8),
    outlineVariant = Color(0xFF24382E),
    surfaceContainerLowest = Color(0xFF0E1612),
    surfaceContainerLow = Color(0xFF192720),
    surfaceContainer = Color(0xFF1F3027),
    surfaceContainerHigh = Color(0xFF2D4036),
    surfaceContainerHighest = Color(0xFF384A41),
    surfaceDim = Color(0xFF121C17),
    surfaceBright = Color(0xFF3E5047),
    error = LunaColors.ErrorNight,
    onError = LunaColors.OnErrorNight,
    errorContainer = LunaColors.ErrorContainerNight,
    onErrorContainer = LunaColors.TextNight,
)

private val OceanLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF234A63),
    onPrimary = Color(0xFFFAFCFE),
    primaryContainer = Color(0xFFD9E7F2),
    onPrimaryContainer = Color(0xFF183547),
    secondary = Color(0xFF8E4B42),
    onSecondary = Color(0xFFFAFCFE),
    secondaryContainer = Color(0xFFF4DCD8),
    onSecondaryContainer = Color(0xFF2B1F1D),
    // Fertile : bleu-vert/bleu/vert, teinte distincte de primary et secondary. Contraste tertiary/background / surface 5,73 / 6,01 ; onTertiary 6,01 ; conteneur 8,73.
    tertiary = Color(0xFF3D6B4A),
    onTertiary = Color(0xFFFAFCFE),
    tertiaryContainer = Color(0xFFDBEBDF),
    onTertiaryContainer = Color(0xFF24442F),
    background = Color(0xFFF3F7FA),
    onBackground = Color(0xFF1B2630),
    surface = Color(0xFFFAFCFE),
    onSurface = Color(0xFF1B2630),
    surfaceVariant = Color(0xFFD9E7F2),
    onSurfaceVariant = Color(0xFF495866),
    outline = Color(0xFF6F8391),
    outlineVariant = Color(0xFFD8E1E8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFE6EFF6),
    surfaceContainer = Color(0xFFDEEAF4),
    surfaceContainerHigh = Color(0xFFD0DEE8),
    surfaceContainerHighest = Color(0xFFC5D2DC),
    surfaceDim = Color(0xFFBFCBD5),
    surfaceBright = Color(0xFFFFFFFF),
    error = LunaColors.Error,
    onError = LunaColors.OnError,
    errorContainer = LunaColors.ErrorContainer,
    onErrorContainer = LunaColors.Ink,
)

private val OceanDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFB3D1E8),
    onPrimary = Color(0xFF111A22),
    primaryContainer = Color(0xFF213445),
    onPrimaryContainer = Color(0xFFB3D1E8),
    secondary = Color(0xFFE39E94),
    onSecondary = Color(0xFF111A22),
    secondaryContainer = Color(0xFF4A2B27),
    onSecondaryContainer = Color(0xFFE6EEF5),
    // Fertile : bleu-vert/bleu/vert, teinte distincte de primary et secondary. Contraste tertiary/background / surface 9,89 / 8,86 ; onTertiary 9,89 ; conteneur 8,54.
    tertiary = Color(0xFF98CFA6),
    onTertiary = Color(0xFF111A22),
    tertiaryContainer = Color(0xFF28472F),
    onTertiaryContainer = Color(0xFFD6F0DC),
    background = Color(0xFF111A22),
    onBackground = Color(0xFFE6EEF5),
    surface = Color(0xFF19242E),
    onSurface = Color(0xFFE6EEF5),
    surfaceVariant = Color(0xFF213445),
    onSurfaceVariant = Color(0xFFB0C0CE),
    outline = Color(0xFFB0C0CE),
    outlineVariant = Color(0xFF213445),
    surfaceContainerLowest = Color(0xFF0E151B),
    surfaceContainerLow = Color(0xFF172430),
    surfaceContainer = Color(0xFF1C2C3A),
    surfaceContainerHigh = Color(0xFF2A3C4C),
    surfaceContainerHighest = Color(0xFF354656),
    surfaceDim = Color(0xFF111A22),
    surfaceBright = Color(0xFF3C4C5B),
    error = LunaColors.ErrorNight,
    onError = LunaColors.OnErrorNight,
    errorContainer = LunaColors.ErrorContainerNight,
    onErrorContainer = LunaColors.TextNight,
)

private val TerracottaLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF6E3828),
    onPrimary = Color(0xFFFFFBF8),
    primaryContainer = Color(0xFFF5DFD6),
    onPrimaryContainer = Color(0xFF4D2519),
    secondary = Color(0xFF5A4632),
    onSecondary = Color(0xFFFFFBF8),
    secondaryContainer = Color(0xFFEFE3D5),
    onSecondaryContainer = Color(0xFF2B2118),
    // Fertile : bleu-vert/bleu/vert, teinte distincte de primary et secondary. Contraste tertiary/background / surface 6,12 / 6,37 ; onTertiary 6,37 ; conteneur 8,74.
    tertiary = Color(0xFF2F6663),
    onTertiary = Color(0xFFFFFBF8),
    tertiaryContainer = Color(0xFFD5E9E6),
    onTertiaryContainer = Color(0xFF1C4240),
    background = Color(0xFFFCF6F2),
    onBackground = Color(0xFF2B201C),
    surface = Color(0xFFFFFBF8),
    onSurface = Color(0xFF2B201C),
    surfaceVariant = Color(0xFFF5DFD6),
    onSurfaceVariant = Color(0xFF635049),
    outline = Color(0xFF937D76),
    outlineVariant = Color(0xFFE8DAD4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8EAE4),
    surfaceContainer = Color(0xFFF6E4DC),
    surfaceContainerHigh = Color(0xFFEBD6CD),
    surfaceContainerHighest = Color(0xFFDFCBC3),
    surfaceDim = Color(0xFFD8C4BC),
    surfaceBright = Color(0xFFFFFFFF),
    error = LunaColors.Error,
    onError = LunaColors.OnError,
    errorContainer = LunaColors.ErrorContainer,
    onErrorContainer = LunaColors.Ink,
)

private val TerracottaDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFEBBBA8),
    onPrimary = Color(0xFF1F1410),
    primaryContainer = Color(0xFF3D261E),
    onPrimaryContainer = Color(0xFFEBBBA8),
    secondary = Color(0xFFD9C3AC),
    onSecondary = Color(0xFF1F1410),
    secondaryContainer = Color(0xFF3B3024),
    onSecondaryContainer = Color(0xFFF2E8E4),
    // Fertile : bleu-vert/bleu/vert, teinte distincte de primary et secondary. Contraste tertiary/background / surface 9,04 / 8,28 ; onTertiary 9,04 ; conteneur 8,61.
    tertiary = Color(0xFF7FC4BD),
    onTertiary = Color(0xFF1F1410),
    tertiaryContainer = Color(0xFF1F4440),
    onTertiaryContainer = Color(0xFFCDEDE8),
    background = Color(0xFF1F1410),
    onBackground = Color(0xFFF2E8E4),
    surface = Color(0xFF291C17),
    onSurface = Color(0xFFF2E8E4),
    surfaceVariant = Color(0xFF3D261E),
    onSurfaceVariant = Color(0xFFC7B4AC),
    outline = Color(0xFFC7B4AC),
    outlineVariant = Color(0xFF3D261E),
    surfaceContainerLowest = Color(0xFF19100D),
    surfaceContainerLow = Color(0xFF2B1B16),
    surfaceContainer = Color(0xFF34211A),
    surfaceContainerHigh = Color(0xFF452F27),
    surfaceContainerHighest = Color(0xFF4E3A32),
    surfaceDim = Color(0xFF1F1410),
    surfaceBright = Color(0xFF544039),
    error = LunaColors.ErrorNight,
    onError = LunaColors.OnErrorNight,
    errorContainer = LunaColors.ErrorContainerNight,
    onErrorContainer = LunaColors.TextNight,
)

/**
 * Rôles de couleur du calendrier, lus depuis le jeu courant : une seule source de vérité pour les cases et la légende.
 * Thème dynamique Android : jeu tiré du fond d'écran, non testable hors appareil ; `tertiary` y vient du système.
 */
object CalendarColors {
    /** Règles notées : bande pleine. */
    val period: Color @Composable get() = MaterialTheme.colorScheme.secondary
    val onPeriod: Color @Composable get() = MaterialTheme.colorScheme.onSecondary
    /** Traces : fond doux, toujours cerné d'un contour [spottingOutline] de [SpottingOutlineWidth]. */
    val spotting: Color @Composable get() = MaterialTheme.colorScheme.secondaryContainer
    val onSpotting: Color @Composable get() = MaterialTheme.colorScheme.onSecondaryContainer
    val spottingOutline: Color @Composable get() = MaterialTheme.colorScheme.secondary
    /** Jours prévus : hachures et tirets de cette couleur. */
    val predicted: Color @Composable get() = MaterialTheme.colorScheme.secondary
    /** Fenêtre fertile : filet opaque. */
    val fertile: Color @Composable get() = MaterialTheme.colorScheme.tertiary
    /** Aujourd'hui : pastille pleine. */
    val today: Color @Composable get() = MaterialTheme.colorScheme.primary
    val onToday: Color @Composable get() = MaterialTheme.colorScheme.onPrimary
    /** Jour noté : petit point. */
    val logged: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
    val SpottingOutlineWidth = 1.5.dp
}

/** Tous les jeux de couleurs, pour le test de contraste (WCAG 2) : nom, clair ou sombre, jeu. */
internal val AllColorSchemes: List<Triple<String, Boolean, ColorScheme>> = listOf(
    Triple("PLUM", false, LightColors), Triple("PLUM", true, DarkColors),
    Triple("SAGE", false, SageLightColors), Triple("SAGE", true, SageDarkColors),
    Triple("OCEAN", false, OceanLightColors), Triple("OCEAN", true, OceanDarkColors),
    Triple("TERRACOTTA", false, TerracottaLightColors), Triple("TERRACOTTA", true, TerracottaDarkColors),
)

private val NightBase = Color(0xFF1C1230)

/** Ciel du soir de l'accueil, teinté par la palette. Les deux premières teintes portent du texte clair. */
fun nightSky(colors: ColorScheme): List<Color> = listOf(
    lerp(NightBase, colors.primary, 0.18f),
    lerp(NightBase, colors.primary, 0.34f),
    lerp(NightBase, colors.secondary, 0.65f),
)

/** Fond de page : le fond de la palette, réchauffé d'un soupçon de terre cuite. */
fun pageColor(colors: ColorScheme): Color = colors.secondary.copy(alpha = 0.07f).compositeOver(colors.background)

/** Vrai si le système fournit des couleurs dynamiques (Android 12 et plus) ; faux sur iOS et Android plus ancien. */
expect val dynamicColorsSupported: Boolean

/** Jeu de couleurs Material You tiré du fond d'écran, ou null si [dynamicColorsSupported] est faux. */
@Composable
internal expect fun dynamicColorScheme(dark: Boolean): ColorScheme?

/** Atkinson Hyperlegible Next (Braille Institute, licence SIL OFL 1.1, voir FONT-LICENSE.txt). */
@Composable
internal expect fun atkinsonFamily(): FontFamily

/** Active les chiffres à chasse fixe (« tnum ») : les chiffres gardent la même largeur et les colonnes ne dansent pas. */
private const val TABULAR_FIGURES = "tnum"

/**
 * Chiffres à chasse fixe, à utiliser pour les dates, durées, jours de cycle et compteurs
 * (par exemple `MaterialTheme.typography.titleLarge.tabular()`). Sans effet sur les lettres.
 */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = TABULAR_FIGURES)

/** Même réglage pour un texte enrichi (`AnnotatedString`, `withStyle`). */
val TabularFigures: SpanStyle = SpanStyle(fontFeatureSettings = TABULAR_FIGURES)

/** Gros chiffre mis en avant (jour du cycle, compte à rebours) : displayLarge à chasse fixe. */
val Typography.numberLarge: TextStyle get() = displayLarge.tabular()

/** Chiffre de taille intermédiaire (statistiques, durées) : displaySmall à chasse fixe. */
val Typography.numberMedium: TextStyle get() = displaySmall.tabular()

/** Chiffre courant (dates, compteurs dans une ligne) : titleLarge à chasse fixe. */
val Typography.numberSmall: TextStyle get() = titleLarge.tabular()

private fun style(
    family: FontFamily,
    size: Int,
    weight: FontWeight,
    lineHeight: Int = (size * 1.3).toInt(),
    letterSpacing: Double = 0.0,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
)

/**
 * Échelle éditoriale chaleureuse : grands chiffres et titres d'écran en empattements doux (`FontFamily.Serif`),
 * titres de cartes, corps aéré (17 sp, jamais sous 14 sp) et libellés en Atkinson Hyperlegible Next.
 */
private fun lunaTypography(family: FontFamily) = Typography(
    displayLarge = style(FontFamily.Serif, 64, FontWeight.SemiBold, 68, -0.8),
    displayMedium = style(FontFamily.Serif, 48, FontWeight.SemiBold, 54, -0.5),
    displaySmall = style(FontFamily.Serif, 36, FontWeight.SemiBold, 42, -0.25),
    headlineLarge = style(FontFamily.Serif, 32, FontWeight.SemiBold, 38, -0.25),
    headlineMedium = style(FontFamily.Serif, 28, FontWeight.SemiBold, 34, -0.15),
    headlineSmall = style(FontFamily.Serif, 24, FontWeight.SemiBold, 30),
    titleLarge = style(family, 22, FontWeight.ExtraBold, 28),
    titleMedium = style(family, 18, FontWeight.Bold, 24),
    titleSmall = style(family, 16, FontWeight.Bold, 22),
    bodyLarge = style(family, 18, FontWeight.Normal, 27, 0.1),
    bodyMedium = style(family, 17, FontWeight.Normal, 25, 0.1),
    bodySmall = style(family, 15, FontWeight.Normal, 22, 0.1),
    labelLarge = style(family, 18, FontWeight.Bold, 24),
    labelMedium = style(family, 15, FontWeight.SemiBold, 20, 0.1),
    labelSmall = style(family, 14, FontWeight.SemiBold, 19, 0.2),
)

private val LunaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun LunaisonTheme(
    dark: Boolean = isSystemInDarkTheme(),
    palette: String = "PLUM",
    content: @Composable () -> Unit,
) {
    // « DYNAMIC » : couleurs du fond d'écran (Android 12 et plus). Ailleurs, on retombe sur Prune.
    val dynamic = if (palette == "DYNAMIC") dynamicColorScheme(dark) else null
    val scheme = dynamic ?: when (palette) {
        "SAGE" -> if (dark) SageDarkColors else SageLightColors
        "OCEAN" -> if (dark) OceanDarkColors else OceanLightColors
        "TERRACOTTA" -> if (dark) TerracottaDarkColors else TerracottaLightColors
        else -> if (dark) DarkColors else LightColors
    }
    val family = atkinsonFamily()
    val typography = remember(family) { lunaTypography(family) }
    MaterialTheme(
        colorScheme = scheme,
        typography = typography,
        shapes = LunaShapes,
        content = content,
    )
}
