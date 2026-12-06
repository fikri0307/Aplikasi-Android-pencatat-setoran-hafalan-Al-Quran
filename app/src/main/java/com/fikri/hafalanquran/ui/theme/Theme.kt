package com.fikri.hafalanquran.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    inversePrimary = InversePrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceTint = SurfaceTint,
    surfaceDim = SurfaceDim,
    surfaceBright = SurfaceBright,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    inverseSurface = InverseSurface,
    inverseOnSurface = InverseOnSurface,
    outline = Outline,
    outlineVariant = OutlineVariant,
    error = Error,
    onError = OnError,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

// Token radius sudut dari Stitch ("Mushaf Al-Bayan")
val HafalanShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),  // sm: 0.25rem
    small = RoundedCornerShape(8.dp),       // DEFAULT: 0.5rem
    medium = RoundedCornerShape(12.dp),     // md: 0.75rem (kartu, input, tombol)
    large = RoundedCornerShape(16.dp),      // lg: 1rem
    extraLarge = RoundedCornerShape(24.dp)  // xl: 1.5rem
)

// Token spasi dari Stitch ("Mushaf Al-Bayan")
object HafalanSpacing {
    val SpaceXs = 4.dp    // 0.25rem
    val SpaceSm = 8.dp    // 0.5rem
    val GutterSm = 12.dp  // 0.75rem
    val SpaceMd = 16.dp   // 1rem
    val Gutter = 16.dp    // 1rem
    val MarginSm = 16.dp  // 1rem
    val Margin = 20.dp    // 1.25rem
    val SpaceLg = 24.dp   // 1.5rem
    val SpaceXl = 32.dp   // 2rem
}

@Composable
fun HafalanQuranTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        shapes = HafalanShapes,
        content = content
    )
}
