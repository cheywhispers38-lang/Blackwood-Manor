package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BlackwoodDarkColorScheme = darkColorScheme(
    primary = CandlelightGold,
    onPrimary = ObsidianVoid,
    primaryContainer = CryptSlate,
    onPrimaryContainer = PaleAmber,
    secondary = EctoplasmTeal,
    onSecondary = ObsidianVoid,
    secondaryContainer = VelvetPlum,
    onSecondaryContainer = BoneParchment,
    tertiary = CrimsonGlow,
    onTertiary = BoneParchment,
    tertiaryContainer = CrimsonBlood,
    onTertiaryContainer = BoneParchment,
    background = ObsidianVoid,
    onBackground = BoneParchment,
    surface = ShadowManor,
    onSurface = BoneParchment,
    surfaceVariant = VelvetPlum,
    onSurfaceVariant = MutedAsh,
    outline = IronBorder,
    outlineVariant = TarnishedBrass,
    error = CrimsonGlow,
    onError = ObsidianVoid
)

val BlackwoodShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BlackwoodManorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BlackwoodDarkColorScheme,
        typography = BlackwoodTypography,
        shapes = BlackwoodShapes,
        content = content
    )
}
