package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.AppFontPreset
import com.example.data.model.BrowserThemeMode
import com.example.data.model.UiDensityMode

@Immutable
data class OretmExtendedColors(
    val isDark: Boolean = false,
    val isGlass: Boolean = false,
    val isCyberpunk: Boolean = false,
    val isOcean: Boolean = false,
    val isNewYear: Boolean = false,
    val isAurora: Boolean = false,
    val isIncognito: Boolean = false,
    val glassBorder: Color = Color.Transparent,
    val barBackground: Color = GoogleLightSurface,
    val gradientStart: Color = GoogleBlue,
    val gradientEnd: Color = Color(0xFF5D6AC4),
    val shieldGreen: Color = Color(0xFF3E9B77),
    // Unified dynamic tokens
    val bgPrimary: Color = GoogleLightBg,
    val bgCard: Color = GoogleLightSurface,
    val bgElevated: Color = GoogleLightSurfaceVariant,
    val accent: Color = GoogleBlue,
    val border: Color = GoogleLightOutline,
    val textPrimary: Color = GoogleLightText,
    val textSecondary: Color = GoogleLightTextSecondary,
    val cardCornerRadiusDp: Int = 20,
    val densityScale: Float = 1.0f
)

val LocalOretmColors = staticCompositionLocalOf { OretmExtendedColors() }

private val GoogleLightScheme = lightColorScheme(
    primary = GoogleBlue,
    onPrimary = Color.White,
    primaryContainer = GoogleBlueContainer,
    onPrimaryContainer = GoogleOnBlueContainer,
    secondary = Color(0xFF5D6AC4),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE4E7F7),
    onSecondaryContainer = Color(0xFF252A54),
    tertiary = Color(0xFF3E8E85),
    background = GoogleLightBg,
    onBackground = GoogleLightText,
    surface = GoogleLightSurface,
    onSurface = GoogleLightText,
    surfaceVariant = GoogleLightSurfaceVariant,
    onSurfaceVariant = GoogleLightTextSecondary,
    outline = GoogleLightOutline,
    outlineVariant = Color(0xFFE2E5EC)
)

private val AmoledDarkScheme = darkColorScheme(
    primary = AmoledPrimary,
    onPrimary = Color(0xFF0A1B33),
    primaryContainer = AmoledPrimaryContainer,
    onPrimaryContainer = Color(0xFFDCE7FA),
    secondary = Color(0xFF939FD6),
    onSecondary = Color(0xFF141733),
    secondaryContainer = Color(0xFF222642),
    onSecondaryContainer = Color(0xFFE2E6F7),
    tertiary = Color(0xFF6CB5A8),
    background = AmoledBlack,
    onBackground = Color(0xFFE6E9F0),
    surface = AmoledSurface,
    onSurface = Color(0xFFE6E9F0),
    surfaceVariant = AmoledSurfaceVariant,
    onSurfaceVariant = Color(0xFF969EB0),
    outline = AmoledOutline,
    outlineVariant = Color(0xFF1C212C)
)

private val ChromeDarkScheme = darkColorScheme(
    primary = ChromeDarkPrimary,
    onPrimary = Color(0xFF0D213D),
    primaryContainer = ChromeDarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFD5E3FA),
    secondary = Color(0xFF9AA1AD),
    onSecondary = Color(0xFF1F2229),
    secondaryContainer = Color(0xFF3A3E47),
    onSecondaryContainer = Color(0xFFE4E7ED),
    tertiary = Color(0xFF83B896),
    background = ChromeDarkBg,
    onBackground = Color(0xFFE4E7ED),
    surface = ChromeDarkSurface,
    onSurface = Color(0xFFE4E7ED),
    surfaceVariant = ChromeDarkSurfaceVariant,
    onSurfaceVariant = Color(0xFF9AA1AD),
    outline = ChromeDarkOutline,
    outlineVariant = Color(0xFF383C45)
)

private val OceanBlueScheme = darkColorScheme(
    primary = OceanPrimary,
    onPrimary = Color(0xFF0A2036),
    primaryContainer = Color(0xFF1B3452),
    onPrimaryContainer = Color(0xFFDCEBF9),
    secondary = OceanSecondary,
    onSecondary = Color(0xFF141A3B),
    secondaryContainer = Color(0xFF263059),
    onSecondaryContainer = Color(0xFFE1E6F9),
    tertiary = Color(0xFF6CB8AF),
    background = OceanBg,
    onBackground = Color(0xFFE4ECF5),
    surface = OceanSurface,
    onSurface = Color(0xFFE4ECF5),
    surfaceVariant = OceanSurfaceVariant,
    onSurfaceVariant = Color(0xFF97ABC4),
    outline = OceanBorder,
    outlineVariant = Color(0x2674A8DF)
)

private val LiquidGlassScheme = darkColorScheme(
    primary = GlassPrimary,
    onPrimary = Color(0xFF0B2236),
    primaryContainer = Color(0xFF1C354D),
    onPrimaryContainer = Color(0xFFDCEBF7),
    secondary = GlassSecondary,
    onSecondary = Color(0xFF171D3D),
    secondaryContainer = Color(0xFF293259),
    onSecondaryContainer = Color(0xFFE2E6F7),
    tertiary = GlassTertiary,
    background = GlassBg,
    onBackground = Color(0xFFE5EAF2),
    surface = GlassSurface,
    onSurface = Color(0xFFE5EAF2),
    surfaceVariant = GlassSurfaceVariant,
    onSurfaceVariant = Color(0xFF9EAAC0),
    outline = GlassBorder,
    outlineVariant = Color(0x22FFFFFF)
)

private val CyberpunkNeonScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = Color(0xFF0D2830),
    primaryContainer = Color(0xFF1F3C47),
    onPrimaryContainer = Color(0xFFD6EEF2),
    secondary = CyberMagenta,
    onSecondary = Color(0xFF331120),
    secondaryContainer = Color(0xFF4A2034),
    onSecondaryContainer = Color(0xFFF5D8E5),
    tertiary = CyberLime,
    background = CyberBg,
    onBackground = Color(0xFFEAE5F0),
    surface = CyberSurface,
    onSurface = Color(0xFFEAE5F0),
    surfaceVariant = CyberSurfaceVariant,
    onSurfaceVariant = Color(0xFFB39EC4),
    outline = CyberBorder,
    outlineVariant = Color(0x2C6CC2D4)
)

private val IncognitoScheme = darkColorScheme(
    primary = IncognitoAccent,
    onPrimary = Color(0xFF171B38),
    primaryContainer = Color(0xFF2A2F4A),
    onPrimaryContainer = Color(0xFFE0E5F5),
    secondary = Color(0xFF9AA2B3),
    background = IncognitoBg,
    onBackground = Color(0xFFE4E7EE),
    surface = IncognitoSurface,
    onSurface = Color(0xFFE4E7EE),
    surfaceVariant = IncognitoSurfaceVariant,
    onSurfaceVariant = Color(0xFF9CA2B3),
    outline = IncognitoOutline,
    outlineVariant = Color(0xFF2E313F)
)

private val NewYearScheme = darkColorScheme(
    primary = NewYearIceCyan,
    onPrimary = Color(0xFF0C2336),
    primaryContainer = Color(0xFF1B354D),
    onPrimaryContainer = Color(0xFFDCECF7),
    secondary = NewYearFestiveCrimson,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF42212A),
    onSecondaryContainer = Color(0xFFF5DCE2),
    tertiary = NewYearSpruceGreen,
    background = NewYearBg,
    onBackground = Color(0xFFE6EDF5),
    surface = NewYearSurface,
    onSurface = Color(0xFFE6EDF5),
    surfaceVariant = NewYearSurfaceVariant,
    onSurfaceVariant = Color(0xFF9EB3C7),
    outline = NewYearBorder,
    outlineVariant = Color(0x297AB6DE)
)

private val RoyalGoldScheme = darkColorScheme(
    primary = RoyalGoldPrimary,
    onPrimary = Color(0xFF261C0B),
    primaryContainer = Color(0xFF3D301C),
    onPrimaryContainer = Color(0xFFF5E9D3),
    secondary = RoyalGoldSecondary,
    onSecondary = Color(0xFF241908),
    secondaryContainer = Color(0xFF3B2B14),
    onSecondaryContainer = Color(0xFFF2DFC2),
    tertiary = Color(0xFF6FB094),
    background = RoyalBg,
    onBackground = Color(0xFFEDE8DF),
    surface = RoyalSurface,
    onSurface = Color(0xFFEDE8DF),
    surfaceVariant = RoyalSurfaceVariant,
    onSurfaceVariant = Color(0xFFB3A48E),
    outline = RoyalGoldBorder,
    outlineVariant = Color(0x28D9B26F)
)

private val EmeraldForestScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF0B261C),
    primaryContainer = Color(0xFF1D3B30),
    onPrimaryContainer = Color(0xFFD8EDE3),
    secondary = EmeraldSecondary,
    onSecondary = Color(0xFF0A2422),
    secondaryContainer = Color(0xFF1B3835),
    onSecondaryContainer = Color(0xFFD4EBE8),
    tertiary = Color(0xFF72AACF),
    background = EmeraldBg,
    onBackground = Color(0xFFE2EDE8),
    surface = EmeraldSurface,
    onSurface = Color(0xFFE2EDE8),
    surfaceVariant = EmeraldSurfaceVariant,
    onSurfaceVariant = Color(0xFF93B3A5),
    outline = EmeraldBorder,
    outlineVariant = Color(0x286EB896)
)

private val AuroraTwilightScheme = darkColorScheme(
    primary = AuroraPrimary,
    onPrimary = Color(0xFF241736),
    primaryContainer = Color(0xFF35284D),
    onPrimaryContainer = Color(0xFFE9E0F7),
    secondary = AuroraSecondary,
    onSecondary = Color(0xFF0C2236),
    secondaryContainer = Color(0xFF1D354D),
    onSecondaryContainer = Color(0xFFDCEBF7),
    tertiary = Color(0xFF6EB8AD),
    background = AuroraBg,
    onBackground = Color(0xFFE8E5F2),
    surface = AuroraSurface,
    onSurface = Color(0xFFE8E5F2),
    surfaceVariant = AuroraSurfaceVariant,
    onSurfaceVariant = Color(0xFFA79EC2),
    outline = AuroraBorder,
    outlineVariant = Color(0x29B39AD9)
)

private val EmeraldContrastScheme = darkColorScheme(
    primary = EmeraldContrastPrimary,
    onPrimary = Color(0xFF07261A),
    primaryContainer = Color(0xFF183D2F),
    onPrimaryContainer = Color(0xFFD6F0E4),
    secondary = EmeraldContrastSecondary,
    onSecondary = Color(0xFF072420),
    secondaryContainer = Color(0xFF183A36),
    onSecondaryContainer = Color(0xFFD2EBE8),
    tertiary = Color(0xFF6DAFD6),
    background = EmeraldContrastBg,
    onBackground = Color(0xFFE2EEE9),
    surface = EmeraldContrastSurface,
    onSurface = Color(0xFFE2EEE9),
    surfaceVariant = EmeraldContrastSurfaceVariant,
    onSurfaceVariant = Color(0xFF8FB8A6),
    outline = EmeraldContrastBorder,
    outlineVariant = Color(0x2B5DC498)
)

private val CosmicVioletScheme = darkColorScheme(
    primary = CosmicVioletPrimary,
    onPrimary = Color(0xFF201438),
    primaryContainer = Color(0xFF342454),
    onPrimaryContainer = Color(0xFFE8E0F7),
    secondary = CosmicVioletSecondary,
    onSecondary = Color(0xFF2F1436),
    secondaryContainer = Color(0xFF47244F),
    onSecondaryContainer = Color(0xFFF2DFF7),
    tertiary = Color(0xFF72B0DB),
    background = CosmicVioletBg,
    onBackground = Color(0xFFEAE5F2),
    surface = CosmicVioletSurface,
    onSurface = Color(0xFFEAE5F2),
    surfaceVariant = CosmicVioletSurfaceVariant,
    onSurfaceVariant = Color(0xFFAC9DC4),
    outline = CosmicVioletBorder,
    outlineVariant = Color(0x2BA890DC)
)

private val AmberSunsetScheme = darkColorScheme(
    primary = AmberSunsetPrimary,
    onPrimary = Color(0xFF2B190B),
    primaryContainer = Color(0xFF452B18),
    onPrimaryContainer = Color(0xFFF5E3D5),
    secondary = AmberSunsetSecondary,
    onSecondary = Color(0xFF2E160E),
    secondaryContainer = Color(0xFF47261C),
    onSecondaryContainer = Color(0xFFF2DDD5),
    tertiary = Color(0xFFD6B574),
    background = AmberSunsetBg,
    onBackground = Color(0xFFEDE5DF),
    surface = AmberSunsetSurface,
    onSurface = Color(0xFFEDE5DF),
    surfaceVariant = AmberSunsetSurfaceVariant,
    onSurfaceVariant = Color(0xFFB8A091),
    outline = AmberSunsetBorder,
    outlineVariant = Color(0x2BE09E6E)
)

private val OceanSapphireScheme = darkColorScheme(
    primary = OceanSapphirePrimary,
    onPrimary = Color(0xFF0A2233),
    primaryContainer = Color(0xFF19364D),
    onPrimaryContainer = Color(0xFFD8ECF7),
    secondary = OceanSapphireSecondary,
    onSecondary = Color(0xFF0E1D3B),
    secondaryContainer = Color(0xFF1E3054),
    onSecondaryContainer = Color(0xFFDCE6F7),
    tertiary = Color(0xFF6AB8B0),
    background = OceanSapphireBg,
    onBackground = Color(0xFFE2EBF2),
    surface = OceanSapphireSurface,
    onSurface = Color(0xFFE2EBF2),
    surfaceVariant = OceanSapphireSurfaceVariant,
    onSurfaceVariant = Color(0xFF93AAC2),
    outline = OceanSapphireBorder,
    outlineVariant = Color(0x2B6CB8E6)
)

private val PureAmoledScheme = darkColorScheme(
    primary = PureAmoledPrimary,
    onPrimary = Color(0xFF111318),
    primaryContainer = Color(0xFF23262E),
    onPrimaryContainer = Color(0xFFEAECEF),
    secondary = PureAmoledSecondary,
    onSecondary = Color(0xFF0B1E38),
    secondaryContainer = Color(0xFF1B2B45),
    onSecondaryContainer = Color(0xFFDCE7FA),
    tertiary = Color(0xFF70B598),
    background = PureAmoledBg,
    onBackground = Color(0xFFE6E8EE),
    surface = PureAmoledSurface,
    onSurface = Color(0xFFE6E8EE),
    surfaceVariant = PureAmoledSurfaceVariant,
    onSurfaceVariant = Color(0xFF9BA1B0),
    outline = PureAmoledBorder,
    outlineVariant = Color(0x24E2E5EC)
)

private val LightPearlScheme = lightColorScheme(
    primary = LightPearlPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3E5F7),
    onPrimaryContainer = Color(0xFF26285C),
    secondary = LightPearlSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDEBF5),
    onSecondaryContainer = Color(0xFF1B3C54),
    tertiary = Color(0xFF428A7D),
    background = LightPearlBg,
    onBackground = GoogleLightText,
    surface = LightPearlSurface,
    onSurface = GoogleLightText,
    surfaceVariant = LightPearlSurfaceVariant,
    onSurfaceVariant = GoogleLightTextSecondary,
    outline = LightPearlBorder,
    outlineVariant = Color(0xFFDCE0E8)
)

// --- 5 NEW SIGNATURE MATTE SCHEMES ---

private val NordicSlateScheme = darkColorScheme(
    primary = NordicSlatePrimary,
    onPrimary = Color(0xFF0F1A30),
    primaryContainer = Color(0xFF26334F),
    onPrimaryContainer = Color(0xFFDDE7FC),
    secondary = NordicSlateSecondary,
    onSecondary = Color(0xFF132236),
    secondaryContainer = Color(0xFF253447),
    onSecondaryContainer = Color(0xFFDBE6F5),
    tertiary = Color(0xFF7AC2B4),
    background = NordicSlateBg,
    onBackground = Color(0xFFE1E6F0),
    surface = NordicSlateSurface,
    onSurface = Color(0xFFE1E6F0),
    surfaceVariant = NordicSlateSurfaceVariant,
    onSurfaceVariant = Color(0xFF96A1B5),
    outline = NordicSlateBorder,
    outlineVariant = Color(0x287AA2F7)
)

private val MatchaMistScheme = darkColorScheme(
    primary = MatchaMistPrimary,
    onPrimary = Color(0xFF142416),
    primaryContainer = Color(0xFF283B29),
    onPrimaryContainer = Color(0xFFDFEFE0),
    secondary = MatchaMistSecondary,
    onSecondary = Color(0xFF1E2618),
    secondaryContainer = Color(0xFF2E3827),
    onSecondaryContainer = Color(0xFFE6EDE0),
    tertiary = Color(0xFFC9B98B),
    background = MatchaMistBg,
    onBackground = Color(0xFFE3E8E3),
    surface = MatchaMistSurface,
    onSurface = Color(0xFFE3E8E3),
    surfaceVariant = MatchaMistSurfaceVariant,
    onSurfaceVariant = Color(0xFF9BA99D),
    outline = MatchaMistBorder,
    outlineVariant = Color(0x288FBC8F)
)

private val MochaVelvetScheme = darkColorScheme(
    primary = MochaVelvetPrimary,
    onPrimary = Color(0xFF291B0E),
    primaryContainer = Color(0xFF423020),
    onPrimaryContainer = Color(0xFFF5E6D6),
    secondary = MochaVelvetSecondary,
    onSecondary = Color(0xFF261A13),
    secondaryContainer = Color(0xFF3D2D24),
    onSecondaryContainer = Color(0xFFF0DFD5),
    tertiary = Color(0xFFA3B899),
    background = MochaVelvetBg,
    onBackground = Color(0xFFECE5DF),
    surface = MochaVelvetSurface,
    onSurface = Color(0xFFECE5DF),
    surfaceVariant = MochaVelvetSurfaceVariant,
    onSurfaceVariant = Color(0xFFB3A398),
    outline = MochaVelvetBorder,
    outlineVariant = Color(0x28D4A373)
)

private val LavenderDuskScheme = darkColorScheme(
    primary = LavenderDuskPrimary,
    onPrimary = Color(0xFF211A33),
    primaryContainer = Color(0xFF362F4D),
    onPrimaryContainer = Color(0xFFEBE6F7),
    secondary = LavenderDuskSecondary,
    onSecondary = Color(0xFF182236),
    secondaryContainer = Color(0xFF2A354F),
    onSecondaryContainer = Color(0xFFE0E8F5),
    tertiary = Color(0xFF9CC2B8),
    background = LavenderDuskBg,
    onBackground = Color(0xFFEAE6F0),
    surface = LavenderDuskSurface,
    onSurface = Color(0xFFEAE6F0),
    surfaceVariant = LavenderDuskSurfaceVariant,
    onSurfaceVariant = Color(0xFFA89FB8),
    outline = LavenderDuskBorder,
    outlineVariant = Color(0x28B4A7D6)
)

private val PaperDaylightScheme = lightColorScheme(
    primary = PaperDaylightPrimary,
    onPrimary = Color(0xFFFAF8F4),
    primaryContainer = Color(0xFFD9E0DC),
    onPrimaryContainer = Color(0xFF23302B),
    secondary = PaperDaylightSecondary,
    onSecondary = Color(0xFFFAF8F4),
    secondaryContainer = Color(0xFFE8DED1),
    onSecondaryContainer = Color(0xFF3B2E22),
    tertiary = Color(0xFF6B8071),
    background = PaperDaylightBg,
    onBackground = PaperDaylightText,
    surface = PaperDaylightSurface,
    onSurface = PaperDaylightText,
    surfaceVariant = PaperDaylightSurfaceVariant,
    onSurfaceVariant = PaperDaylightTextSecondary,
    outline = PaperDaylightBorder,
    outlineVariant = Color(0xFFD9D3C7)
)

val OretmShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun OretmBrowserTheme(
    themeMode: BrowserThemeMode,
    fontPreset: AppFontPreset = AppFontPreset.INTER,
    isIncognito: Boolean = false,
    customAccentHex: Long = 0L,
    cardCornerRadiusDp: Int = 20,
    uiDensityMode: UiDensityMode = UiDensityMode.COMFORTABLE,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveMode = if (themeMode == BrowserThemeMode.SYSTEM_DEFAULT) {
        if (systemDark) BrowserThemeMode.CHROME_DARK else BrowserThemeMode.GOOGLE_LIGHT
    } else themeMode

    val (colorScheme, extended) = when {
        isIncognito -> IncognitoScheme to OretmExtendedColors(
            isDark = true,
            isIncognito = true,
            glassBorder = Color(0x28A5B2DF),
            barBackground = IncognitoSurface,
            gradientStart = IncognitoAccent,
            gradientEnd = Color(0xFF6F768C),
            shieldGreen = Color(0xFF6EB896)
        )

        effectiveMode == BrowserThemeMode.GOOGLE_LIGHT -> GoogleLightScheme to OretmExtendedColors(
            isDark = false,
            glassBorder = Color(0x1C1C1E26),
            barBackground = GoogleLightSurface,
            gradientStart = GoogleBlue,
            gradientEnd = Color(0xFF5D6AC4),
            shieldGreen = Color(0xFF3E8E72)
        )

        effectiveMode == BrowserThemeMode.CHROME_DARK -> ChromeDarkScheme to OretmExtendedColors(
            isDark = true,
            glassBorder = Color(0x22E4E7ED),
            barBackground = ChromeDarkSurface,
            gradientStart = ChromeDarkPrimary,
            gradientEnd = Color(0xFF83B896),
            shieldGreen = Color(0xFF83B896)
        )

        effectiveMode == BrowserThemeMode.AMOLED_DARK -> AmoledDarkScheme to OretmExtendedColors(
            isDark = true,
            glassBorder = Color(0x22E6E9F0),
            barBackground = AmoledSurface,
            gradientStart = AmoledPrimary,
            gradientEnd = Color(0xFF939FD6),
            shieldGreen = Color(0xFF6EB896)
        )

        effectiveMode == BrowserThemeMode.OCEAN_BLUE -> OceanBlueScheme to OretmExtendedColors(
            isDark = true,
            isOcean = true,
            glassBorder = OceanBorder,
            barBackground = OceanSurface,
            gradientStart = OceanPrimary,
            gradientEnd = OceanSecondary,
            shieldGreen = Color(0xFF6CB8AF)
        )

        effectiveMode == BrowserThemeMode.LIQUID_GLASS -> LiquidGlassScheme to OretmExtendedColors(
            isDark = true,
            isGlass = true,
            glassBorder = GlassBorder,
            barBackground = GlassSurface,
            gradientStart = GlassPrimary,
            gradientEnd = GlassSecondary,
            shieldGreen = Color(0xFF6BC0B4)
        )

        effectiveMode == BrowserThemeMode.CYBERPUNK_NEON -> CyberpunkNeonScheme to OretmExtendedColors(
            isDark = true,
            isCyberpunk = true,
            glassBorder = CyberBorder,
            barBackground = CyberSurface,
            gradientStart = CyberCyan,
            gradientEnd = CyberMagenta,
            shieldGreen = CyberLime
        )

        effectiveMode == BrowserThemeMode.NEW_YEAR -> NewYearScheme to OretmExtendedColors(
            isDark = true,
            isNewYear = true,
            glassBorder = NewYearBorder,
            barBackground = NewYearSurface,
            gradientStart = NewYearIceCyan,
            gradientEnd = NewYearWarmGold,
            shieldGreen = NewYearSpruceGreen
        )

        effectiveMode == BrowserThemeMode.ROYAL_GOLD -> RoyalGoldScheme to OretmExtendedColors(
            isDark = true,
            glassBorder = RoyalGoldBorder,
            barBackground = RoyalSurface,
            gradientStart = RoyalGoldPrimary,
            gradientEnd = RoyalGoldSecondary,
            shieldGreen = Color(0xFF6FB094)
        )

        effectiveMode == BrowserThemeMode.EMERALD_FOREST -> EmeraldForestScheme to OretmExtendedColors(
            isDark = true,
            glassBorder = EmeraldBorder,
            barBackground = EmeraldSurface,
            gradientStart = EmeraldPrimary,
            gradientEnd = EmeraldSecondary,
            shieldGreen = EmeraldPrimary
        )

        effectiveMode == BrowserThemeMode.EMERALD_CONTRAST -> EmeraldContrastScheme to OretmExtendedColors(
            isDark = true,
            glassBorder = EmeraldContrastBorder,
            barBackground = EmeraldContrastSurface,
            gradientStart = EmeraldContrastPrimary,
            gradientEnd = EmeraldContrastSecondary,
            shieldGreen = EmeraldContrastPrimary
        )

        effectiveMode == BrowserThemeMode.COSMIC_VIOLET -> CosmicVioletScheme to OretmExtendedColors(
            isDark = true,
            isAurora = true,
            glassBorder = CosmicVioletBorder,
            barBackground = CosmicVioletSurface,
            gradientStart = CosmicVioletPrimary,
            gradientEnd = CosmicVioletSecondary,
            shieldGreen = Color(0xFF6EB896)
        )

        effectiveMode == BrowserThemeMode.AMBER_SUNSET -> AmberSunsetScheme to OretmExtendedColors(
            isDark = true,
            glassBorder = AmberSunsetBorder,
            barBackground = AmberSunsetSurface,
            gradientStart = AmberSunsetPrimary,
            gradientEnd = AmberSunsetSecondary,
            shieldGreen = Color(0xFF70B598)
        )

        effectiveMode == BrowserThemeMode.OCEAN_SAPPHIRE -> OceanSapphireScheme to OretmExtendedColors(
            isDark = true,
            isOcean = true,
            glassBorder = OceanSapphireBorder,
            barBackground = OceanSapphireSurface,
            gradientStart = OceanSapphirePrimary,
            gradientEnd = OceanSapphireSecondary,
            shieldGreen = Color(0xFF6AB8B0)
        )

        effectiveMode == BrowserThemeMode.PURE_AMOLED -> PureAmoledScheme to OretmExtendedColors(
            isDark = true,
            glassBorder = PureAmoledBorder,
            barBackground = PureAmoledSurface,
            gradientStart = PureAmoledPrimary,
            gradientEnd = PureAmoledSecondary,
            shieldGreen = Color(0xFF70B598)
        )

        effectiveMode == BrowserThemeMode.LIGHT_PEARL -> LightPearlScheme to OretmExtendedColors(
            isDark = false,
            glassBorder = LightPearlBorder,
            barBackground = LightPearlSurface,
            gradientStart = LightPearlPrimary,
            gradientEnd = LightPearlSecondary,
            shieldGreen = Color(0xFF428A7D)
        )

        effectiveMode == BrowserThemeMode.NORDIC_SLATE -> NordicSlateScheme to OretmExtendedColors(
            isDark = true,
            glassBorder = NordicSlateBorder,
            barBackground = NordicSlateSurface,
            gradientStart = NordicSlatePrimary,
            gradientEnd = NordicSlateSecondary,
            shieldGreen = Color(0xFF7AC2B4)
        )

        effectiveMode == BrowserThemeMode.MATCHA_MIST -> MatchaMistScheme to OretmExtendedColors(
            isDark = true,
            glassBorder = MatchaMistBorder,
            barBackground = MatchaMistSurface,
            gradientStart = MatchaMistPrimary,
            gradientEnd = MatchaMistSecondary,
            shieldGreen = MatchaMistPrimary
        )

        effectiveMode == BrowserThemeMode.MOCHA_VELVET -> MochaVelvetScheme to OretmExtendedColors(
            isDark = true,
            glassBorder = MochaVelvetBorder,
            barBackground = MochaVelvetSurface,
            gradientStart = MochaVelvetPrimary,
            gradientEnd = MochaVelvetSecondary,
            shieldGreen = Color(0xFFA3B899)
        )

        effectiveMode == BrowserThemeMode.LAVENDER_DUSK -> LavenderDuskScheme to OretmExtendedColors(
            isDark = true,
            isAurora = true,
            glassBorder = LavenderDuskBorder,
            barBackground = LavenderDuskSurface,
            gradientStart = LavenderDuskPrimary,
            gradientEnd = LavenderDuskSecondary,
            shieldGreen = Color(0xFF9CC2B8)
        )

        effectiveMode == BrowserThemeMode.PAPER_DAYLIGHT -> PaperDaylightScheme to OretmExtendedColors(
            isDark = false,
            glassBorder = PaperDaylightBorder,
            barBackground = PaperDaylightSurface,
            gradientStart = PaperDaylightPrimary,
            gradientEnd = PaperDaylightSecondary,
            shieldGreen = Color(0xFF546B62)
        )

        else -> AuroraTwilightScheme to OretmExtendedColors(
            isDark = true,
            isAurora = true,
            glassBorder = AuroraBorder,
            barBackground = AuroraSurface,
            gradientStart = AuroraPrimary,
            gradientEnd = AuroraSecondary,
            shieldGreen = Color(0xFF6EB8AD)
        )
    }

    val hasCustomAccent = !isIncognito && customAccentHex != 0L
    val customAccent = if (hasCustomAccent) Color(customAccentHex) else colorScheme.primary
    val targetScheme: ColorScheme = if (hasCustomAccent) {
        colorScheme.copy(
            primary = customAccent,
            primaryContainer = customAccent.copy(alpha = if (extended.isDark) 0.24f else 0.16f),
            outline = customAccent.copy(alpha = if (extended.isDark) 0.38f else 0.28f)
        )
    } else colorScheme

    val colorAnimSpec = tween<Color>(durationMillis = 320)
    val animBg by animateColorAsState(targetScheme.background, colorAnimSpec, label = "theme_bg")
    val animSurface by animateColorAsState(targetScheme.surface, colorAnimSpec, label = "theme_surface")
    val animSurfaceVar by animateColorAsState(targetScheme.surfaceVariant, colorAnimSpec, label = "theme_surface_var")
    val animPrimary by animateColorAsState(targetScheme.primary, colorAnimSpec, label = "theme_primary")
    val animPrimaryCont by animateColorAsState(targetScheme.primaryContainer, colorAnimSpec, label = "theme_primary_cont")
    val animSecondary by animateColorAsState(targetScheme.secondary, colorAnimSpec, label = "theme_secondary")
    val animOnBg by animateColorAsState(targetScheme.onBackground, colorAnimSpec, label = "theme_on_bg")
    val animOnSurface by animateColorAsState(targetScheme.onSurface, colorAnimSpec, label = "theme_on_surface")
    val animOnSurfaceVar by animateColorAsState(targetScheme.onSurfaceVariant, colorAnimSpec, label = "theme_on_surface_var")
    val animOutline by animateColorAsState(targetScheme.outline, colorAnimSpec, label = "theme_outline")
    val animBarBg by animateColorAsState(extended.barBackground, colorAnimSpec, label = "theme_bar_bg")
    val animGlassBorder by animateColorAsState(
        if (hasCustomAccent) customAccent.copy(alpha = if (extended.isDark) 0.34f else 0.24f) else extended.glassBorder,
        colorAnimSpec,
        label = "theme_glass_border"
    )

    val finalColorScheme = targetScheme.copy(
        background = animBg,
        surface = animSurface,
        surfaceVariant = animSurfaceVar,
        primary = animPrimary,
        primaryContainer = animPrimaryCont,
        secondary = animSecondary,
        onBackground = animOnBg,
        onSurface = animOnSurface,
        onSurfaceVariant = animOnSurfaceVar,
        outline = animOutline
    )

    val finalExtended = extended.copy(
        barBackground = animBarBg,
        gradientStart = animPrimary,
        glassBorder = animGlassBorder,
        bgPrimary = animBg,
        bgCard = animSurface,
        bgElevated = animSurfaceVar,
        accent = animPrimary,
        border = animOutline,
        textPrimary = animOnSurface,
        textSecondary = animOnSurfaceVar,
        cardCornerRadiusDp = cardCornerRadiusDp.coerceIn(8, 28),
        densityScale = uiDensityMode.paddingScale
    )

    // Keep system status bar & navigation bar icon luminance in sync with theme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !extended.isDark
                controller.isAppearanceLightNavigationBars = !extended.isDark
            }
        }
    }

    val rad = cardCornerRadiusDp.coerceIn(8, 28)
    val dynamicShapes = remember(rad) {
        Shapes(
            extraSmall = RoundedCornerShape((rad * 0.45f).coerceAtLeast(6f).dp),
            small = RoundedCornerShape((rad * 0.65f).coerceAtLeast(8f).dp),
            medium = RoundedCornerShape(rad.dp),
            large = RoundedCornerShape((rad + 4).coerceAtMost(32).dp),
            extraLarge = RoundedCornerShape((rad + 8).coerceAtMost(36).dp)
        )
    }
    val typography = remember(fontPreset) { buildOretmTypography(fontPreset) }

    CompositionLocalProvider(LocalOretmColors provides finalExtended) {
        MaterialTheme(
            colorScheme = finalColorScheme,
            typography = typography,
            shapes = dynamicShapes,
            content = content
        )
    }
}
