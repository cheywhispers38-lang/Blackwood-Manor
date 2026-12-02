package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.domain.GameDifficulty
import com.example.domain.HiddenClue
import com.example.ui.theme.CandlelightGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PaleAmber
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Interactive Dynamic Candlelight Lighting Viewport.
 * Players drag or tap across the gothic room artwork to sweep their flickering lantern
 * and illuminate hidden clues etched in the shadows.
 */
@Composable
fun CandlelightSceneViewport(
    @DrawableRes sceneDrawable: Int,
    sceneDescription: String,
    hiddenClues: List<HiddenClue>,
    difficulty: GameDifficulty,
    modifier: Modifier = Modifier
) {
    // Store normalized position (0f..1f) so it adapts cleanly across screen sizes/rotations
    var lanternNorm by remember(sceneDrawable, hiddenClues) {
        mutableStateOf(Offset(0.5f, 0.5f))
    }

    val infiniteTransition = rememberInfiniteTransition(label = "candle_flicker")
    val flicker by infiniteTransition.animateFloat(
        initialValue = 0.93f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flicker_radius"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (size.width > 0 && size.height > 0) {
                            lanternNorm = Offset(
                                x = (offset.x / size.width).coerceIn(0.05f, 0.95f),
                                y = (offset.y / size.height).coerceIn(0.05f, 0.95f)
                            )
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        if (size.width > 0 && size.height > 0) {
                            lanternNorm = Offset(
                                x = (change.position.x / size.width).coerceIn(0.05f, 0.95f),
                                y = (change.position.y / size.height).coerceIn(0.05f, 0.95f)
                            )
                        }
                    }
                }
        ) {
            val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
            val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
            val minDimPx = minOf(widthPx, heightPx).coerceAtLeast(1f)
            val lanternRadiusPx = minDimPx * difficulty.lanternRadiusFraction * flicker

            Image(
                painter = painterResource(id = sceneDrawable),
                contentDescription = sceneDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Hidden clues underneath the darkness veil: become legible when illuminated
            hiddenClues.forEach { clue ->
                val cx = clue.xFraction * widthPx
                val cy = clue.yFraction * heightPx
                val lx = lanternNorm.x * widthPx
                val ly = lanternNorm.y * heightPx
                val dist = hypot(cx - lx, cy - ly)
                val visibility = (1f - (dist / (lanternRadiusPx * 1.05f))).coerceIn(0f, 1f)

                if (visibility > 0.06f) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.85f * visibility),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            PaleAmber.copy(alpha = (0.9f * visibility).coerceIn(0f, 1f))
                        ),
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (cx - 46.dp.toPx()).roundToInt().coerceIn(8, (widthPx - 110.dp.toPx()).roundToInt().coerceAtLeast(8)),
                                    y = (cy - 22.dp.toPx()).roundToInt().coerceIn(8, (heightPx - 48.dp.toPx()).roundToInt().coerceAtLeast(8))
                                )
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = clue.symbol,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PaleAmber.copy(alpha = visibility)
                            )
                            Text(
                                text = clue.caption,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFEAE0D5).copy(alpha = visibility * 0.9f)
                            )
                        }
                    }
                }
            }

            // Dynamic radial candlelight darkness veil
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(lanternNorm.x * size.width, lanternNorm.y * size.height)
                val radius = minOf(size.width, size.height) * difficulty.lanternRadiusFraction * flicker

                // Warm amber candle tint inside the beam + deep gothic shadow outside
                drawRect(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to CandlelightGold.copy(alpha = 0.08f),
                            0.42f to Color.Transparent,
                            0.78f to ObsidianVoid.copy(alpha = difficulty.darknessAlpha * 0.65f),
                            1.0f to ObsidianVoid.copy(alpha = difficulty.darknessAlpha)
                        ),
                        center = center,
                        radius = radius.coerceAtLeast(24f)
                    )
                )

                // Soft flame core ring
                drawCircle(
                    color = PaleAmber.copy(alpha = 0.22f),
                    radius = 12.dp.toPx() * flicker,
                    center = center
                )
            }

            Surface(
                color = ObsidianVoid.copy(alpha = 0.72f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "Drag lantern across shadows (${hiddenClues.size} clues hidden)",
                    style = MaterialTheme.typography.labelSmall,
                    color = PaleAmber,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
