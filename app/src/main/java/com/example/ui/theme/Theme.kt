package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val RumourDarkColorScheme = darkColorScheme(
    primary = SaffronAmber,
    onPrimary = CharcoalDeep,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = SaffronBright,
    secondary = BurntCopper,
    onSecondary = CreamText,
    secondaryContainer = WalnutSurface,
    onSecondaryContainer = CreamText,
    tertiary = HerbMint,
    onTertiary = CharcoalDeep,
    background = CharcoalBase,
    onBackground = CreamText,
    surface = SkilletSurface,
    onSurface = CreamText,
    surfaceVariant = WalnutSurface,
    onSurfaceVariant = WarmMuted,
    outline = SmokeBorder,
    error = ChiliError,
    onError = CharcoalDeep,
    errorContainer = ChiliErrorBg,
    onErrorContainer = CreamText,
)

private val RumourShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RumourKitchenTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = RumourDarkColorScheme,
            typography = RumourTypography,
            shapes = RumourShapes,
            content = content,
        )
    }
}
