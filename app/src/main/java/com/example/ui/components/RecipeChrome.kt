package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.lib.FaUtils
import com.example.ui.theme.CharcoalBase
import com.example.ui.theme.CharcoalDeep
import com.example.ui.theme.CreamText
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SkilletSurface
import com.example.ui.theme.SmokeBorder
import com.example.ui.theme.WarmMuted

@Composable
fun KitchenBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(CharcoalDeep, CharcoalBase, Color(0xFF231912)),
                ),
            )
            .drawBehind {
                // Warm gas-stove amber radial glow at top
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x28F0A533),
                            Color(0x0CD9683A),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.08f),
                        radius = size.maxDimension * 0.55f,
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(size.width * 0.5f, size.height * 0.08f),
                )
                // Subtle warm bottom hearth glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x18D9683A),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.15f, size.height * 0.92f),
                        radius = size.maxDimension * 0.4f,
                    ),
                    radius = size.maxDimension * 0.4f,
                    center = Offset(size.width * 0.15f, size.height * 0.92f),
                )
                // Subtle recipe-table dot texture
                val step = 44f
                val dotColor = Color(0x0ACBB89E)
                var y = step / 2f
                while (y < size.height) {
                    var x = step / 2f
                    while (x < size.width) {
                        drawCircle(color = dotColor, radius = 1.4f, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
        content = content,
    )
}

@Composable
fun KitchenTopBar(
    title: String,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenHelp: (() -> Unit)? = null,
    onRequestHomeOrReset: (() -> Unit)? = null,
    roundBadge: Int? = null,
    totalRounds: Int = 3,
    showResetIcon: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            if (onRequestHomeOrReset != null) {
                IconButton(
                    onClick = onRequestHomeOrReset,
                    modifier = Modifier.testTag(if (showResetIcon) "reset_button" else "home_button"),
                ) {
                    Icon(
                        imageVector = if (showResetIcon) Icons.Rounded.Refresh else Icons.Rounded.Home,
                        contentDescription = if (showResetIcon) "شروع دوباره" else "بازگشت به خانه",
                        tint = WarmMuted,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CreamText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (roundBadge != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = SkilletSurface,
                    shape = MaterialTheme.shapes.small,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SmokeBorder),
                ) {
                    Text(
                        text = "دور ${FaUtils.toFaNumber(roundBadge)} از ${FaUtils.toFaNumber(totalRounds)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SaffronAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onOpenHelp != null) {
                IconButton(
                    onClick = onOpenHelp,
                    modifier = Modifier.testTag("help_icon_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "راهنمای بازی",
                        tint = WarmMuted,
                        modifier = Modifier.size(23.dp),
                    )
                }
            }
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("sound_toggle_button"),
            ) {
                Icon(
                    imageVector = if (soundEnabled) {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    },
                    contentDescription = if (soundEnabled) "قطع صدا" else "وصل صدا",
                    tint = if (soundEnabled) SaffronAmber else WarmMuted,
                    modifier = Modifier.size(23.dp),
                )
            }
        }
    }
}

@Composable
fun ScreenScaffold(
    title: String,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenHelp: (() -> Unit)? = null,
    onRequestHomeOrReset: (() -> Unit)? = null,
    roundBadge: Int? = null,
    totalRounds: Int = 3,
    showResetIcon: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    KitchenBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KitchenTopBar(
                title = title,
                soundEnabled = soundEnabled,
                onToggleSound = onToggleSound,
                onOpenHelp = onOpenHelp,
                onRequestHomeOrReset = onRequestHomeOrReset,
                roundBadge = roundBadge,
                totalRounds = totalRounds,
                showResetIcon = showResetIcon,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                content = content,
            )
        }
    }
}
