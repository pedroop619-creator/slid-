package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.ui.i18n.AppLanguage

private val SlideQuestColorScheme = darkColorScheme(
    primary = RadiantGold,
    onPrimary = ColorTokens.DarkOnGold,
    primaryContainer = RadiantGoldContainer,
    onPrimaryContainer = RadiantGoldLight,
    secondary = ElectricCyan,
    onSecondary = NightIndigoBg,
    secondaryContainer = ColorTokens.CyanContainer,
    onSecondaryContainer = ElectricCyanLight,
    tertiary = CoralFlame,
    onTertiary = CrispWhite,
    tertiaryContainer = ColorTokens.CoralContainer,
    onTertiaryContainer = CoralFlameLight,
    background = NightIndigoBg,
    onBackground = CrispWhite,
    surface = DeepSpaceSurface,
    onSurface = CrispWhite,
    surfaceVariant = ElevatedCardSurface,
    onSurfaceVariant = MutedLavender,
    outline = SubtleOutline,
    outlineVariant = BoardCellBorder,
    error = ErrorCoral,
    onError = NightIndigoBg
)

private object ColorTokens {
    val DarkOnGold = androidx.compose.ui.graphics.Color(0xFF2B1C00)
    val CyanContainer = androidx.compose.ui.graphics.Color(0xFF0A3A47)
    val CoralContainer = androidx.compose.ui.graphics.Color(0xFF4A1822)
}

val SlideQuestShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun SlideQuestTheme(
    language: AppLanguage = AppLanguage.ARABIC,
    content: @Composable () -> Unit
) {
    val layoutDirection = if (language == AppLanguage.ARABIC) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }
    val typography = buildGameTypography(isArabic = language == AppLanguage.ARABIC)

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = SlideQuestColorScheme,
            typography = typography,
            shapes = SlideQuestShapes,
            content = content
        )
    }
}
