package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.PariBrandInfo
import com.example.data.ProductEntity
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder

object ExternalActions {

    fun openWhatsAppMessage(context: Context, message: String) {
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = Uri.parse("https://wa.me/${PariBrandInfo.WHATSAPP_INTERNATIONAL}?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            copyToClipboard(context, "WhatsApp Message", message)
            Toast.makeText(
                context,
                "Message copied! Send to WhatsApp ${PariBrandInfo.WHATSAPP_NUMBER}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun buildDesignShareCaption(
        customerName: String,
        design: ProductEntity,
        selectedSize: String
    ): String {
        val cleanName = customerName.trim()
        return buildString {
            appendLine("${PariBrandInfo.FULL_NAME} — Dress Design Look")
            appendLine("• Design: ${design.name}")
            appendLine("• Category: ${design.category}")
            if (design.fabric.isNotBlank()) appendLine("• Fabric: ${design.fabric}")
            if (design.colorsCsv.isNotBlank()) appendLine("• Colors: ${design.colorsCsv}")
            if (selectedSize.isNotBlank()) appendLine("• Preferred Fit / Size: $selectedSize")
            if (cleanName.isNotEmpty()) appendLine("• Shared by: $cleanName")
            appendLine()
            append("Design lookbook photo only (not for online sale). WhatsApp: ${PariBrandInfo.WHATSAPP_NUMBER}")
        }
    }

    fun openDesignWhatsAppInquiry(
        context: Context,
        customerName: String,
        design: ProductEntity,
        selectedSize: String
    ) {
        val caption = buildDesignShareCaption(customerName, design, selectedSize)
        val photoUri = prepareDesignShareUri(context, design)
        if (photoUri != null) {
            val waIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                setPackage("com.whatsapp")
                putExtra(Intent.EXTRA_STREAM, photoUri)
                putExtra(Intent.EXTRA_TEXT, caption)
                clipData = ClipData.newRawUri("Dress Design Photo", photoUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(waIntent)
                return
            } catch (_: Exception) {
                // Fallback to WhatsApp web/deep-link message when native WhatsApp isn't installed
            }
        }
        val cleanName = customerName.trim().ifEmpty { "Boutique Visitor" }
        val message = buildString {
            appendLine("Hello ${PariBrandInfo.FULL_NAME}!")
            appendLine("Sharing this dress design photo from your lookbook:")
            appendLine("• Name: $cleanName")
            appendLine("• Design: ${design.name}")
            appendLine("• Category: ${design.category}")
            if (design.fabric.isNotBlank()) appendLine("• Fabric: ${design.fabric}")
            if (design.colorsCsv.isNotBlank()) appendLine("• Colors: ${design.colorsCsv}")
            if (selectedSize.isNotBlank()) appendLine("• Preferred Fit / Size: $selectedSize")
            appendLine()
            append("Please share stitching & design customization details.")
        }
        openWhatsAppMessage(context, message)
    }

    fun shareDesignPhoto(
        context: Context,
        design: ProductEntity,
        customerName: String = "",
        selectedSize: String = ""
    ) {
        val caption = buildDesignShareCaption(customerName, design, selectedSize)
        val photoUri = prepareDesignShareUri(context, design)
        val shareIntent = if (photoUri != null) {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, photoUri)
                putExtra(Intent.EXTRA_TEXT, caption)
                clipData = ClipData.newRawUri("Dress Design Photo", photoUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, caption)
            }
        }
        val chooser = Intent.createChooser(shareIntent, "Send Dress Design Photo").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(chooser)
        }.onFailure {
            copyToClipboard(context, "Dress Design", caption)
            Toast.makeText(context, "Design details copied to clipboard.", Toast.LENGTH_SHORT).show()
        }
    }

    fun openSavedDesignsWhatsAppInquiry(
        context: Context,
        designs: List<ProductEntity>
    ) {
        if (designs.isEmpty()) return
        val message = buildString {
            appendLine("Hello ${PariBrandInfo.FULL_NAME}!")
            appendLine("Here are the dress designs I saved from your lookbook:")
            designs.forEachIndexed { index, item ->
                appendLine("${index + 1}. ${item.name} (${item.category})")
            }
            appendLine()
            append("Please share stitching & design customization details.")
        }
        openWhatsAppMessage(context, message)
    }

    fun openInstagram(context: Context) {
        openSafeUrl(context, PariBrandInfo.INSTAGRAM_URL)
    }

    fun openGoogleMaps(context: Context) {
        openSafeUrl(context, PariBrandInfo.MAPS_URL)
    }

    fun dialBoutique(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91${PariBrandInfo.WHATSAPP_NUMBER}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun prepareDesignShareUri(context: Context, design: ProductEntity): Uri? {
        val imageRef = design.imageRefs.firstOrNull()?.trim().orEmpty()
        if (imageRef.isEmpty()) return null
        return runCatching {
            val shareDir = File(context.cacheDir, "shared_designs").apply { mkdirs() }
            val safeId = design.id.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "look" }
            val targetFile = File(shareDir, "design_$safeId.jpg")

            val exported = if (imageRef.startsWith("/")) {
                val sourceFile = File(imageRef)
                if (!sourceFile.exists()) return null
                sourceFile.copyTo(targetFile, overwrite = true)
                true
            } else {
                val resId = context.resources.getIdentifier(imageRef, "drawable", context.packageName)
                if (resId == 0) return null
                val bitmap = BitmapFactory.decodeResource(context.resources, resId) ?: return null
                try {
                    FileOutputStream(targetFile).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                    }
                } finally {
                    bitmap.recycle()
                }
                true
            }

            if (!exported || !targetFile.exists()) null
            else FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", targetFile)
        }.getOrNull()
    }

    private fun openSafeUrl(context: Context, url: String) {
        val parsed = Uri.parse(url)
        val scheme = parsed.scheme?.lowercase()
        if (scheme != "https" && scheme != "http") return
        val intent = Intent(Intent.ACTION_VIEW, parsed).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "Could not open link: $url", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
