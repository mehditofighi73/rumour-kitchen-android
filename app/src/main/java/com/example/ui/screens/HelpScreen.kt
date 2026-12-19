package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ConstraintsData
import com.example.data.RolesData
import com.example.ui.components.DarkKitchenCard
import com.example.ui.components.PrimaryKitchenButton
import com.example.ui.components.ScreenScaffold
import com.example.ui.theme.BurntCopper
import com.example.ui.theme.CreamText
import com.example.ui.theme.HerbMint
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.WarmMuted

@Composable
fun HelpScreen(
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    ScreenScaffold(
        title = "راهنمای آشپزخانهٔ شایعات",
        soundEnabled = soundEnabled,
        onToggleSound = onToggleSound,
        onRequestHomeOrReset = onClose,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DarkKitchenCard(borderColor = SaffronAmber.copy(alpha = 0.5f)) {
                Text(
                    text = "چطور بازی کنیم؟",
                    style = MaterialTheme.typography.titleMedium,
                    color = SaffronAmber,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "۱. گوشی را بین ۳ تا ۱۲ نفر بچرخانید و کارتِ مخفیِ خودتان را ۳ ثانیه ببینید.\n" +
                        "۲. شایعهٔ اصلی و قانونِ جمله‌سازیِ این دور را با صدای بلند بخوانید.\n" +
                        "۳. به نوبت، هر بازیکن یک جمله به شایعه اضافه می‌کند؛ جمله باید قانون دور را رعایت کند. خرابکار یک جملهٔ ساختگی می‌نویسد و بقیه جمله‌ای باورپذیر.\n" +
                        "۴. همه به‌ترتیب رأی می‌دهند: باورپذیرترین جمله، جملهٔ ساختگیِ خرابکار، و بهترین جمله. تا وقتی همه رأی نداده‌اند، مرحله جلو نمی‌رود.\n" +
                        "۵. هر رأیِ «باورپذیرترین» ۲ امتیاز به نویسنده می‌دهد؛ کشف خرابکار ۱ امتیاز به حدس‌زننده، و رأی «بهترین جمله» ۳ امتیاز به نویسنده می‌دهد.\n" +
                        "۶. نتیجه و نقش خرابکار را ببینید. بعد از ۳ دور، کارنامهٔ نهایی اعلام می‌شود.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CreamText,
                )
            }

            DarkKitchenCard(borderColor = BurntCopper.copy(alpha = 0.5f)) {
                Text(
                    text = "نقش‌های مخفی",
                    style = MaterialTheme.typography.titleMedium,
                    color = BurntCopper,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = RolesData.SABOTEUR_DESC, style = MaterialTheme.typography.bodyMedium, color = CreamText)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "بقیهٔ بازیکن‌ها سرآشپز هستند: یک جملهٔ باورپذیر به شایعه اضافه کنند و خرابکار را پیدا کنند.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmMuted,
                )
            }

            DarkKitchenCard(borderColor = HerbMint.copy(alpha = 0.5f)) {
                Text(
                    text = "جدول امتیازدهی",
                    style = MaterialTheme.typography.titleMedium,
                    color = HerbMint,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• رأی «باورپذیرترین جمله» ← ۲ امتیاز به نویسنده\n" +
                        "• حدس درستِ جملهٔ خرابکار ← ۱ امتیاز به حدس‌زننده\n" +
                        "• رأی «بهترین جمله» ← ۳ امتیاز به نویسنده\n" +
                        "• اگر خرابکار لو نرود، ۲ امتیاز می‌گیرد؛ اگر لو برود، ۱ امتیاز از دست می‌دهد\n" +
                        "• سریع‌ترین نویسندهٔ هر دور ← ۱ امتیاز اضافه",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CreamText,
                )
            }

            DarkKitchenCard {
                Text(
                    text = "نمونهٔ قوانین اجباری",
                    style = MaterialTheme.typography.titleMedium,
                    color = SaffronAmber,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                ConstraintsData.allConstraints.forEach { c ->
                    Text(
                        text = "• ${c.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMuted,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            PrimaryKitchenButton(
                text = "فهمیدم، برگردیم",
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                onClick = onClose,
                testTag = "close_help_button",
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
