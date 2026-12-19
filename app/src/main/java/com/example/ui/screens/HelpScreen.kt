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
                        "۲. شایعهٔ پایه و قانونِ اجباریِ دور را بلند بخوانید.\n" +
                        "۳. به نوبت، یک ادویه (جزئیِ تازه) بنویسید یا از پیشنهادها انتخاب و ویرایش کنید.\n" +
                        "۴. در ۳ مرحله رأی بدهید: کدام واقعی‌تر بود؟ کدام دروغ بود؟ بهترین ادویه کدام بود؟\n" +
                        "۵. افشای امتیازها و منوی امشب را ببینید و تصویر یا متنش را برای جمع بفرستید.\n" +
                        "۶. بعد از ۳ دور، کارنامهٔ نهایی و لقب‌های طنز اعلام می‌شود.",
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
                Text(text = RolesData.WITNESS_DESC, style = MaterialTheme.typography.bodyMedium, color = WarmMuted)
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
                    text = "• رأی «باور کردم» ← ۲ امتیاز به نویسندهٔ همان ادویه\n" +
                        "• رأی «دروغ بود» درست ← ۱ امتیاز به تشخیص‌دهنده\n" +
                        "• رأی «بهترین ادویه» ← ۳ امتیاز به نویسنده\n" +
                        "• لو نرفتن دروغ خرابکار ← ۲ امتیاز اضافه\n" +
                        "• لو رفتن دروغ خرابکار ← ۱ امتیاز منفی از خرابکار\n" +
                        "• سریع‌ترین پاسخِ هر دور ← ۱ امتیاز بونوس",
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
