package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.lib.FaUtils
import com.example.ui.theme.BurntCopper
import com.example.ui.theme.ChiliError
import com.example.ui.theme.CreamText
import com.example.ui.theme.HerbMint
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SaffronBright
import com.example.ui.theme.SmokeBorder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Hand-crafted Canvas illustration of a simmering copper pot with animated steam clouds and gas flames.
 */
@Composable
fun SimmeringPotArt(
    modifier: Modifier = Modifier,
    size: Dp = 156.dp,
    reduceMotion: Boolean = false,
) {
    val transition = rememberInfiniteTransition(label = "pot_steam")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (reduceMotion) 10000 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "steam_phase",
    )
    val flicker by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (reduceMotion) 4000 else 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flame_flicker",
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f

        // Warm burner glow behind pot
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x45F0A533), Color.Transparent),
                center = Offset(cx, h * 0.65f),
                radius = w * 0.50f,
            ),
            radius = w * 0.50f,
            center = Offset(cx, h * 0.65f),
        )

        // Steam whisper curls
        val steamAlphaBase = 0.55f
        for (i in 0..2) {
            val p = (phase + i * 0.33f) % 1f
            val baseX = cx + (i - 1) * (w * 0.14f)
            val steamY = h * 0.42f - (p * h * 0.32f)
            val sway = sin((p * 2f * PI + i).toDouble()).toFloat() * (w * 0.045f)
            val r = (w * 0.06f) + (p * w * 0.075f)
            val alpha = (1f - p) * steamAlphaBase
            drawCircle(
                color = ParchmentLight.copy(alpha = alpha),
                radius = r,
                center = Offset(baseX + sway, steamY),
            )
        }

        // Gas flame tongues underneath pot
        val flameY = h * 0.84f
        for (i in -2..2) {
            val fx = cx + i * (w * 0.095f)
            val fh = (if (i == 0) h * 0.11f else h * 0.085f) * flicker
            val path = Path().apply {
                moveTo(fx - w * 0.036f, flameY)
                quadraticTo(fx, flameY - fh, fx + w * 0.036f, flameY)
                close()
            }
            drawPath(path = path, color = if (i % 2 == 0) SaffronBright else BurntCopper)
        }

        // Pot handles
        drawLine(
            color = BurntCopper,
            start = Offset(w * 0.17f, h * 0.52f),
            end = Offset(w * 0.28f, h * 0.55f),
            strokeWidth = w * 0.048f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = BurntCopper,
            start = Offset(w * 0.83f, h * 0.52f),
            end = Offset(w * 0.72f, h * 0.55f),
            strokeWidth = w * 0.048f,
            cap = StrokeCap.Round,
        )

        // Pot body
        val bodyLeft = w * 0.24f
        val bodyTop = h * 0.48f
        val bodyW = w * 0.52f
        val bodyH = h * 0.30f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFC85D2A), SaffronAmber, Color(0xFFB64F20)),
                startX = bodyLeft,
                endX = bodyLeft + bodyW,
            ),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
        )

        // Pot rim
        drawRoundRect(
            color = Color(0xFF9C3E1A),
            topLeft = Offset(bodyLeft - w * 0.025f, bodyTop - h * 0.03f),
            size = Size(bodyW + w * 0.05f, h * 0.06f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        )

        // Slightly ajar lid
        rotate(degrees = -9f, pivot = Offset(bodyLeft, bodyTop - h * 0.04f)) {
            drawArc(
                color = SaffronBright,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(bodyLeft, bodyTop - h * 0.18f),
                size = Size(bodyW, h * 0.22f),
            )
            // Lid knob
            drawCircle(
                color = SaffronAmber,
                radius = w * 0.04f,
                center = Offset(cx, bodyTop - h * 0.19f),
            )
        }

        // Specular highlight stripe on pot
        drawRoundRect(
            color = Color(0x45FFF4D8),
            topLeft = Offset(bodyLeft + w * 0.06f, bodyTop + h * 0.06f),
            size = Size(w * 0.045f, bodyH * 0.65f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
        )
    }
}

/**
 * Circular 90-second countdown ring timer with amber -> copper -> crimson feedback.
 */
@Composable
fun CircularCookTimer(
    secondsRemaining: Int,
    totalSeconds: Int = 90,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp,
) {
    val progress = (secondsRemaining.toFloat() / totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
    val arcColor = when {
        secondsRemaining <= 15 -> ChiliError
        secondsRemaining <= 35 -> BurntCopper
        else -> SaffronAmber
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeW = 6.dp.toPx()
            val inset = strokeW / 2f
            val arcSize = Size(this.size.width - strokeW, this.size.height - strokeW)
            drawArc(
                color = SmokeBorder,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round),
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round),
            )
            val endAngleRad = ((-90f + 360f * progress) * PI / 180.0)
            val r = arcSize.width / 2f
            val dotX = (this.size.width / 2f) + (r * cos(endAngleRad)).toFloat()
            val dotY = (this.size.height / 2f) + (r * sin(endAngleRad)).toFloat()
            drawCircle(color = arcColor, radius = 4.5.dp.toPx(), center = Offset(dotX, dotY))
        }
        Text(
            text = FaUtils.formatDurationTimer(secondsRemaining),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = if (secondsRemaining <= 15) ChiliError else CreamText,
        )
    }
}

private data class ConfettiPiece(
    val xFrac: Float,
    val speed: Float,
    val delay: Float,
    val width: Float,
    val height: Float,
    val spinSpeed: Float,
    val color: Color,
)

@Composable
fun ConfettiOverlay(
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false,
) {
    if (reduceMotion) return
    val pieces = remember {
        val rng = Random(1379)
        val palette = listOf(SaffronAmber, SaffronBright, BurntCopper, HerbMint, ParchmentLight, ChiliError)
        List(56) {
            ConfettiPiece(
                xFrac = rng.nextFloat(),
                speed = 0.65f + rng.nextFloat() * 0.85f,
                delay = rng.nextFloat(),
                width = 8f + rng.nextFloat() * 12f,
                height = 6f + rng.nextFloat() * 10f,
                spinSpeed = (rng.nextFloat() - 0.5f) * 6f,
                color = palette[rng.nextInt(palette.size)],
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confetti_t",
    )

    Canvas(modifier = modifier) {
        val w = this.size.width
        val h = this.size.height
        pieces.forEach { p ->
            val progress = ((t * p.speed + p.delay) % 1f)
            val x = p.xFrac * w + sin((progress * 6.28f + p.delay * 10f).toDouble()).toFloat() * 24f
            val y = -30f + progress * (h + 60f)
            val angle = progress * 360f * p.spinSpeed
            rotate(degrees = angle, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color.copy(alpha = (1f - progress * 0.35f).coerceIn(0f, 1f)),
                    topLeft = Offset(x - p.width / 2f, y - p.height / 2f),
                    size = Size(p.width, p.height),
                )
            }
        }
    }
}
