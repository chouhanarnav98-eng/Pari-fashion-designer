package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CustomerProfileEntity
import com.example.data.PariBrandInfo
import com.example.ui.components.PariCrestLogo
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoutureGold
import com.example.ui.theme.GoldBorderLight
import com.example.ui.theme.GoldButtonBrush
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WhatsAppGreen
import com.example.util.ExternalActions

@Composable
fun ContactAndProfileScreen(
    profile: CustomerProfileEntity,
    customLogoPath: String?,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSubmitReview: (name: String, product: String, rating: Int, comment: String) -> Unit,
    onSubmitInquiry: (name: String, phone: String, message: String) -> Unit,
    onOpenOwnerPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var inqName by remember { mutableStateOf(profile.name) }
    var inqPhone by remember { mutableStateOf(profile.phone) }
    var inqMessage by remember { mutableStateOf("") }

    var revName by remember { mutableStateOf(profile.name) }
    var revProduct by remember { mutableStateOf("") }
    var revRating by remember { mutableIntStateOf(5) }
    var revComment by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Royal Midnight Navy Studio Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalNavy),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PariCrestLogo(customLogoPath = customLogoPath, size = 56.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        PariBrandInfo.FULL_NAME,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = ChampagneGold
                    )
                    Text(
                        "Founder: ${PariBrandInfo.FOUNDER}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Text(
                        PariBrandInfo.TAGLINE,
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = ChampagneGold.copy(alpha = 0.88f)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(GoldButtonBrush)
        )

        Column(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Studio Contact Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, GoldBorderLight)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Visit Our Neemuch Studio", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(PariBrandInfo.ADDRESS, style = MaterialTheme.typography.bodyMedium)
                    Text("WhatsApp / Call: ${PariBrandInfo.WHATSAPP_NUMBER}", style = MaterialTheme.typography.bodySmall)
                    Text("Instagram: ${PariBrandInfo.INSTAGRAM_HANDLE}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { ExternalActions.openWhatsAppMessage(context, "Hello ${PariBrandInfo.FULL_NAME}! I'd like to inquire about a dress design.") },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WhatsApp")
                        }
                        OutlinedButton(
                            onClick = { ExternalActions.openGoogleMaps(context) },
                            border = BorderStroke(1.dp, GoldBorderLight),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Maps")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { ExternalActions.openInstagram(context) },
                            border = BorderStroke(1.dp, GoldBorderLight),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Instagram")
                        }
                        OutlinedButton(
                            onClick = { ExternalActions.dialBoutique(context) },
                            border = BorderStroke(1.dp, GoldBorderLight),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call")
                        }
                    }
                }
            }

            // Theme toggle
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldBorderLight.copy(alpha = 0.72f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.DarkMode, contentDescription = null, tint = CoutureGold)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Velvet Noir Mode", style = MaterialTheme.typography.titleSmall)
                            Text("Switch Royal Cream & Navy vs Midnight Noir Gold", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(checked = isDarkTheme, onCheckedChange = onToggleDarkTheme)
                }
            }

            // Design Inquiry Form
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldBorderLight.copy(alpha = 0.72f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Send a Design Inquiry", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(inqName, { inqName = it }, label = { Text("Your Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(inqPhone, { inqPhone = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(inqMessage, { inqMessage = it }, label = { Text("Which dress look, fabric, or custom stitching?") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onSubmitInquiry(inqName, inqPhone, inqMessage)
                                inqMessage = ""
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Save Inquiry") }
                        OutlinedButton(
                            onClick = {
                                if (inqMessage.isNotBlank()) {
                                    ExternalActions.openWhatsAppMessage(context, "Design inquiry from $inqName ($inqPhone): $inqMessage")
                                }
                            },
                            border = BorderStroke(1.dp, GoldBorderLight)
                        ) { Text("Send WhatsApp") }
                    }
                }
            }

            // Write Client Review
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldBorderLight.copy(alpha = 0.72f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Share Your Boutique Experience", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Rating: ", style = MaterialTheme.typography.bodySmall)
                        (1..5).forEach { star ->
                            IconButton(onClick = { revRating = star }) {
                                Icon(
                                    Icons.Filled.Star,
                                    contentDescription = "$star stars",
                                    tint = if (star <= revRating) CoutureGold else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                    OutlinedTextField(revName, { revName = it }, label = { Text("Your Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(revProduct, { revProduct = it }, label = { Text("Dress Design Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(revComment, { revComment = it }, label = { Text("Share your feedback") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSubmitReview(revName, revProduct, revRating, revComment)
                            revComment = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Submit Review") }
                }
            }

            // Studio Info Accordion (pure lookbook — no shipping/checkout/refunds)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldBorderLight.copy(alpha = 0.72f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Studio Information", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    PolicyItem("About Our Studio", "Founded by Pinki Chouhan at Moolchand Marg, Neemuch, MP, PARI BOUTIQUE showcases curated Indian ethnic dress designs, bridal lehengas, sarees, Rajputi Poshak, and custom tailoring.")
                    PolicyItem("How to Inquire", "Browse our lookbook photos, save your favorite designs, and tap 'Inquire on WhatsApp' to discuss fabrics, colors, measurements, and fitting appointments directly with us.")
                    PolicyItem("Custom Stitching & Fitting", "We specialize in custom-stitched blouses, suits, Anarkalis, Naira cut dresses, and bridal outfits crafted to your measurements at our Neemuch studio.")
                    PolicyItem("Privacy Notice", "This lookbook keeps your saved designs and inquiries locally on your device. Tapping WhatsApp, Instagram, or Maps opens those apps directly.")
                }
            }

            // Owner Listing Portal Access
            OutlinedButton(
                onClick = onOpenOwnerPortal,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("more_owner_portal_button"),
                border = BorderStroke(1.2.dp, GoldBorderLight),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = CoutureGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Design Listing Portal (Secret Code Required)")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PolicyItem(title: String, body: String) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Icon(
                if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null
            )
        }
        if (expanded) {
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
