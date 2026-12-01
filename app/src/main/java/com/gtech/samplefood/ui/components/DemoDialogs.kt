package com.gtech.samplefood.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gtech.samplefood.data.mock.MockData
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens

/** Shows what a WhatsApp order message would look like. Nothing is sent. */
@Composable
fun WhatsAppPreviewDialog(message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { IconCircle(Icons.AutoMirrored.Rounded.Chat, tint = Color.White, background = Color(0xFF1F8F55)) },
        title = { Text("Order via WhatsApp", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Message preview to ${MockData.restaurant.name} (${MockData.restaurant.whatsapp})", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
                Text(
                    message,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFDCF8C6), RoundedCornerShape(topStart = 14.dp, topEnd = 4.dp, bottomStart = 14.dp, bottomEnd = 14.dp))
                        .padding(12.dp),
                )
                DemoNotice(showDisclaimer = false)
                Text("Demo only — WhatsApp is not opened and no message is sent.", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Got it", color = BrandColors.Primary, style = MaterialTheme.typography.labelLarge) } },
        containerColor = Color.White,
        shape = RoundedCornerShape(Dimens.RadiusL),
    )
}

/** Simulated "call the restaurant" action. No call is placed. */
@Composable
fun ContactRestaurantDialog(onDismiss: () -> Unit, onWhatsApp: (() -> Unit)? = null) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { IconCircle(Icons.Rounded.Call) },
        title = { Text("Contact restaurant", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(MockData.restaurant.name, style = MaterialTheme.typography.titleMedium)
                Row { Text("Phone: ", color = BrandColors.TextMuted); Text(MockData.restaurant.phone, style = MaterialTheme.typography.titleSmall) }
                Text("Open ${MockData.restaurant.openingTime} – ${MockData.restaurant.closingTime}", color = BrandColors.TextMuted, style = MaterialTheme.typography.bodySmall)
                Text("In the live app this would start a phone call. In this demo no call is placed.", style = MaterialTheme.typography.bodySmall, color = BrandColors.AccentDark)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = BrandColors.Primary, style = MaterialTheme.typography.labelLarge) } },
        dismissButton = onWhatsApp?.let { { TextButton(onClick = it) { Text("WhatsApp (demo)", color = BrandColors.TextMuted) } } },
        containerColor = Color.White,
        shape = RoundedCornerShape(Dimens.RadiusL),
    )
}
