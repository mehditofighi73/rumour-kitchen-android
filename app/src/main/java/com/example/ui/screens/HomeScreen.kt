package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.lib.FaUtils
import com.example.ui.components.KitchenBackdrop
import com.example.ui.components.PrimaryKitchenButton
import com.example.ui.components.RubberStamp
import com.example.ui.components.SecondaryKitchenButton
import com.example.ui.components.SimmeringPotArt
import com.example.ui.theme.CreamText
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SmokeBorder
import com.example.ui.theme.WarmMuted

@Composable
fun HomeScreen(
    hasSavedGame: Boolean,
    savedRoundIndex: Int?,
    savedPlayerCount: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onStartNew: () -> Unit,
    onResumeSaved: () -> Unit,
    onOpenHelp: () -> Unit,
) {
    var mounted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { mounted = true }
    val potScale by animateFloatAsState(
        targetValue = if (mounted) 1f else 0.85f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "pot_entry",
    )

    KitchenBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar with mute button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = SaffronContainer,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, SaffronAmber.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = "۳ تا ۱۲ نفر  •  آفلاین",
                        style = MaterialTheme.typography.labelSmall,
                        color = SaffronAmber,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }

                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("home_sound_toggle"),
                ) {
                    Icon(
                        imageVector = if (soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = if (soundEnabled) "قطع صدا" else "وصل صدا",
                        tint = if (soundEnabled) SaffronAmber else WarmMuted,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            SimmeringPotArt(
                size = 168.dp,
                modifier = Modifier.scale(potScale),
            )

            Spacer(modifier = Modifier.height(8.dp))

            RubberStamp(
                text = "دستورِ پختِ دورهمی",
                color = SaffronAmber,
                rotationDegrees = -3f,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "آشپزخانهٔ شایعات",
                style = MaterialTheme.typography.displayLarge,
                color = CreamText,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "گوشی را بین جمع بچرخانید؛ هرکس یک جمله به شایعه اضافه می‌کند و خرابکار پنهانی یک جملهٔ ساختگی می‌نویسد. بعد با رأی‌گیری پیدایش کنید!",
                style = MaterialTheme.typography.bodyLarge,
                color = WarmMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 460.dp),
            )

            Spacer(modifier = Modifier.height(34.dp))

            PrimaryKitchenButton(
                text = "شروعِ سرو",
                icon = Icons.Rounded.RestaurantMenu,
                onClick = onStartNew,
                testTag = "start_new_button",
            )

            if (hasSavedGame) {
                Spacer(modifier = Modifier.height(12.dp))
                val resumeLabel = if (savedRoundIndex != null) {
                    "ادامهٔ بازی (دور ${FaUtils.toFaNumber(savedRoundIndex)} • ${FaUtils.toFaNumber(savedPlayerCount)} نفر)"
                } else {
                    "ادامهٔ بازی"
                }
                SecondaryKitchenButton(
                    text = resumeLabel,
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onResumeSaved,
                    borderColor = SaffronAmber,
                    contentColor = SaffronAmber,
                    testTag = "resume_saved_button",
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryKitchenButton(
                text = "راهنمای آشپزخانه",
                icon = Icons.AutoMirrored.Rounded.HelpOutline,
                onClick = onOpenHelp,
                borderColor = SmokeBorder,
                contentColor = CreamText,
                testTag = "open_help_button",
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "کاملاً روی همین گوشی اجرا می‌شود؛ بدون اینترنت و بدون هیچ کلید یا حساب کاربری.",
                style = MaterialTheme.typography.bodySmall,
                color = WarmMuted.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
            )
        }
    }
}
