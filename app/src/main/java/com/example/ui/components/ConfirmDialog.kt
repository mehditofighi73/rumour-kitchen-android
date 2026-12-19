package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChiliError
import com.example.ui.theme.CreamText
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SkilletSurface
import com.example.ui.theme.WarmMuted

@Composable
fun ResetOrHomeDialog(
    onDismiss: () -> Unit,
    onReturnHomeKeep: () -> Unit,
    onResetCompletely: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SkilletSurface,
        title = {
            Text(
                text = "بازگشت به منو / شروعِ نو",
                style = MaterialTheme.typography.titleLarge,
                color = CreamText,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "می‌خواهی به صفحهٔ خانه برگردی و بازی فعلی برای ادامه ذخیره بماند، یا همه‌چیز را پاک کنی و بازی تازه بسازی؟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmMuted,
                )
                Spacer(modifier = Modifier.height(6.dp))
                SecondaryKitchenButton(
                    text = "بازگشت به خانه (ذخیره بماند)",
                    onClick = onReturnHomeKeep,
                    borderColor = SaffronAmber,
                    contentColor = SaffronAmber,
                    testTag = "dialog_keep_home_button",
                )
                SecondaryKitchenButton(
                    text = "شروعِ نو (پاک کردن بازی)",
                    onClick = onResetCompletely,
                    borderColor = ChiliError,
                    contentColor = ChiliError,
                    testTag = "dialog_reset_confirm_button",
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_cancel_button"),
            ) {
                Text(text = "ادامهٔ بازی", color = CreamText)
            }
        },
    )
}
