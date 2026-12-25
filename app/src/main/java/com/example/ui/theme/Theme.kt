package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LegalLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE4F2),
    onPrimaryContainer = NavyMidnight,
    secondary = GoldBurnished,
    onSecondary = Color.White,
    secondaryContainer = GoldSoftLight,
    onSecondaryContainer = Color(0xFF4B350F),
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    tertiaryContainer = SuccessGreenContainer,
    onTertiaryContainer = Color(0xFF0E3F2D),
    background = ParchmentLight,
    onBackground = InkPrimary,
    surface = Color(0xFFFCFBF8),
    onSurface = InkPrimary,
    surfaceVariant = ParchmentContainer,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBF9F4),
    surfaceContainer = ParchmentContainer,
    surfaceContainerHigh = ParchmentHigh,
    surfaceContainerHighest = Color(0xFFDDD7C9),
    outline = DividerLight,
    outlineVariant = Color(0xFFE6E0D3),
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorCrimsonContainer,
    onErrorContainer = Color(0xFF5D1616)
)

private val LegalDarkColorScheme = darkColorScheme(
    primary = GoldChampagne,
    onPrimary = NavyMidnight,
    primaryContainer = NavyElevated,
    onPrimaryContainer = InkLight,
    secondary = Color(0xFF9FB4D6),
    onSecondary = NavyDeepDark,
    secondaryContainer = GoldSoftDark,
    onSecondaryContainer = GoldChampagne,
    tertiary = Color(0xFF5EC99F),
    onTertiary = Color(0xFF092A1E),
    tertiaryContainer = Color(0xFF133B2C),
    onTertiaryContainer = Color(0xFF9BE7C7),
    background = NavyDeepDark,
    onBackground = InkLight,
    surface = NavySurfaceDark,
    onSurface = InkLight,
    surfaceVariant = NavyCardDark,
    onSurfaceVariant = InkMutedDark,
    surfaceContainerLowest = Color(0xFF080E19),
    surfaceContainerLow = NavySurfaceDark,
    surfaceContainer = NavyCardDark,
    surfaceContainerHigh = Color(0xFF21314F),
    surfaceContainerHighest = Color(0xFF293C5E),
    outline = DividerDark,
    outlineVariant = Color(0xFF1E2D47),
    error = Color(0xFFF28B82),
    onError = Color(0xFF490D0D),
    errorContainer = Color(0xFF4B1F1F),
    onErrorContainer = Color(0xFFFFD6D3)
)

val LegalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LegalAssistantTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LegalDarkColorScheme else LegalLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = LegalShapes,
        content = content
    )
}
