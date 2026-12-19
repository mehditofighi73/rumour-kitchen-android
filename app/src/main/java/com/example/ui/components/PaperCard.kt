package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ParchmentEdge
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentMid
import com.example.ui.theme.RecipeLine
import com.example.ui.theme.SkilletSurface
import com.example.ui.theme.SmokeBorder

/**
 * Vintage aged recipe-paper card with dashed border and subtle ruled lines.
 */
@Composable
fun ParchmentCard(
    modifier: Modifier = Modifier,
    rotationDegrees: Float = 0f,
    showRuledLines: Boolean = false,
    padding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .rotate(rotationDegrees)
            .shadow(elevation = 10.dp, shape = shape, clip = false)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(ParchmentLight, ParchmentMid),
                ),
                shape = shape,
            )
            .border(width = 2.dp, color = ParchmentEdge, shape = shape)
            .drawBehind {
                val inset = 10.dp.toPx()
                val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                drawRoundRect(
                    color = RecipeLine,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2, size.height - inset * 2),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(width = 1.4.dp.toPx(), pathEffect = dash),
                )
                if (showRuledLines) {
                    val step = 30.dp.toPx()
                    var y = 44.dp.toPx()
                    while (y < size.height - 24.dp.toPx()) {
                        drawLine(
                            color = Color(0x286E5743),
                            start = Offset(22.dp.toPx(), y),
                            end = Offset(size.width - 22.dp.toPx(), y),
                            strokeWidth = 1.dp.toPx(),
                        )
                        y += step
                    }
                }
            }
            .padding(padding),
    ) {
        Column(content = content)
    }
}

@Composable
fun DarkKitchenCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SmokeBorder,
    containerColor: Color = SkilletSurface,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.2.dp, borderColor),
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(padding),
            content = content,
        )
    }
}

/**
 * Vintage double-bordered ink rubber stamp badge.
 */
@Composable
fun RubberStamp(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    rotationDegrees: Float = -4f,
) {
    Box(
        modifier = modifier
            .rotate(rotationDegrees)
            .background(color = color.copy(alpha = 0.08f), shape = RoundedCornerShape(8.dp))
            .border(width = 2.dp, color = color, shape = RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = color,
        )
    }
}
