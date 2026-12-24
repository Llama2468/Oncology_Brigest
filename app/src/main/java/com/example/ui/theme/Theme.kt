package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class EditorialColors(
    val isDark: Boolean,
    val guidelineBg: Color,
    val guidelineInk: Color,
    val metaAnalysisBg: Color,
    val metaAnalysisInk: Color,
    val sysReviewBg: Color,
    val sysReviewInk: Color,
    val rctBg: Color,
    val rctInk: Color,
    val phase12Bg: Color,
    val phase12Ink: Color,
    val reviewBg: Color,
    val reviewInk: Color,
    val openAccessBg: Color,
    val openAccessInk: Color,
    val ifCrownBg: Color,
    val ifCrownInk: Color,
    val heroScrimStart: Color,
    val heroScrimEnd: Color,
    val heroInk: Color,
    val heroInkMuted: Color,
    val domainAccents: Map<String, Color>,
) {
    fun domainColor(slug: String?): Color =
        domainAccents[slug] ?: if (isDark) PlumPrimaryDark else PlumPrimaryLight
}

private val LightStreamAccents = mapOf(
    "tho" to StreamThoLight,
    "br" to StreamBrLight,
    "gi" to StreamGiLight,
    "gu" to StreamGuLight,
    "gyn" to StreamGynLight,
    "mel" to StreamMelLight,
    "hnc" to StreamHncLight,
    "sar" to StreamSarLight,
    "hem-l" to StreamHemLLight,
    "hem-m" to StreamHemMLight,
)

private val DarkStreamAccents = mapOf(
    "tho" to StreamThoDark,
    "br" to StreamBrDark,
    "gi" to StreamGiDark,
    "gu" to StreamGuDark,
    "gyn" to StreamGynDark,
    "mel" to StreamMelDark,
    "hnc" to StreamHncDark,
    "sar" to StreamSarDark,
    "hem-l" to StreamHemLDark,
    "hem-m" to StreamHemMDark,
)

val LocalEditorialColors = staticCompositionLocalOf {
    EditorialColors(
        isDark = false,
        guidelineBg = GuidelineBgLight,
        guidelineInk = GuidelineInkLight,
        metaAnalysisBg = MetaBgLight,
        metaAnalysisInk = MetaInkLight,
        sysReviewBg = SysReviewBgLight,
        sysReviewInk = SysReviewInkLight,
        rctBg = Phase3BgLight,
        rctInk = Phase3InkLight,
        phase12Bg = Phase12BgLight,
        phase12Ink = Phase12InkLight,
        reviewBg = PlumContainerLight,
        reviewInk = OnPlumContainerLight,
        openAccessBg = SageContainerLight,
        openAccessInk = OnSageContainerLight,
        ifCrownBg = IfCrownBgLight,
        ifCrownInk = IfCrownInkLight,
        heroScrimStart = HeroOverlayScrimStart,
        heroScrimEnd = HeroOverlayScrimEnd,
        heroInk = HeroInk,
        heroInkMuted = HeroInkMuted,
        domainAccents = LightStreamAccents,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = PlumPrimaryLight,
    onPrimary = OnPlumPrimaryLight,
    primaryContainer = PlumContainerLight,
    onPrimaryContainer = OnPlumContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = OnSlateSecondaryLight,
    secondaryContainer = SlateContainerLight,
    onSecondaryContainer = OnSlateContainerLight,
    tertiary = SageTertiaryLight,
    onTertiary = OnSageTertiaryLight,
    tertiaryContainer = SageContainerLight,
    onTertiaryContainer = OnSageContainerLight,
    background = CanvasLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = MutedInkLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = PlumPrimaryDark,
    onPrimary = OnPlumPrimaryDark,
    primaryContainer = PlumContainerDark,
    onPrimaryContainer = OnPlumContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = OnSlateSecondaryDark,
    secondaryContainer = SlateContainerDark,
    onSecondaryContainer = OnSlateContainerDark,
    tertiary = SageTertiaryDark,
    onTertiary = OnSageTertiaryDark,
    tertiaryContainer = SageContainerDark,
    onTertiaryContainer = OnSageContainerDark,
    background = CanvasDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = MutedInkDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
)

private val EditorialShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

enum class AppThemeMode(val label: String) {
    PAPER("Porcelain"),
    NIGHT("Obsidian"),
    SYSTEM("System"),
}

@Composable
fun EndoDigestTheme(
    themeMode: AppThemeMode = AppThemeMode.PAPER,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.PAPER -> false
        AppThemeMode.NIGHT -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val editorialColors = if (darkTheme) {
        EditorialColors(
            isDark = true,
            guidelineBg = GuidelineBgDark,
            guidelineInk = GuidelineInkDark,
            metaAnalysisBg = MetaBgDark,
            metaAnalysisInk = MetaInkDark,
            sysReviewBg = SysReviewBgDark,
            sysReviewInk = SysReviewInkDark,
            rctBg = Phase3BgDark,
            rctInk = Phase3InkDark,
            phase12Bg = Phase12BgDark,
            phase12Ink = Phase12InkDark,
            reviewBg = PlumContainerDark,
            reviewInk = OnPlumContainerDark,
            openAccessBg = SageContainerDark,
            openAccessInk = OnSageContainerDark,
            ifCrownBg = IfCrownBgDark,
            ifCrownInk = IfCrownInkDark,
            heroScrimStart = HeroOverlayScrimStart,
            heroScrimEnd = HeroOverlayScrimEnd,
            heroInk = HeroInk,
            heroInkMuted = HeroInkMuted,
            domainAccents = DarkStreamAccents,
        )
    } else {
        EditorialColors(
            isDark = false,
            guidelineBg = GuidelineBgLight,
            guidelineInk = GuidelineInkLight,
            metaAnalysisBg = MetaBgLight,
            metaAnalysisInk = MetaInkLight,
            sysReviewBg = SysReviewBgLight,
            sysReviewInk = SysReviewInkLight,
            rctBg = Phase3BgLight,
            rctInk = Phase3InkLight,
            phase12Bg = Phase12BgLight,
            phase12Ink = Phase12InkLight,
            reviewBg = PlumContainerLight,
            reviewInk = OnPlumContainerLight,
            openAccessBg = SageContainerLight,
            openAccessInk = OnSageContainerLight,
            ifCrownBg = IfCrownBgLight,
            ifCrownInk = IfCrownInkLight,
            heroScrimStart = HeroOverlayScrimStart,
            heroScrimEnd = HeroOverlayScrimEnd,
            heroInk = HeroInk,
            heroInkMuted = HeroInkMuted,
            domainAccents = LightStreamAccents,
        )
    }

    CompositionLocalProvider(LocalEditorialColors provides editorialColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = EditorialShapes,
            content = content,
        )
    }
}
