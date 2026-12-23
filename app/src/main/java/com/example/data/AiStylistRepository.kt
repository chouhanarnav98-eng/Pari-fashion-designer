package com.example.data

import kotlinx.coroutines.delay

data class StylistMessage(
    val id: String,
    val fromStylist: Boolean,
    val text: String,
    val recommendedProductIds: List<String> = emptyList(),
    val isSampleResponse: Boolean = false
)

interface AiStylistRepository {
    val isCloudAiEnabled: Boolean
    suspend fun askStylist(
        userPrompt: String,
        liveInventory: List<ProductEntity>
    ): StylistMessage
}

/**
 * Sample mode implementation used while Firebase AI Logic is not enabled.
 * Grounds outfit look suggestions solely in listed dress designs and never quotes prices or sales claims.
 */
class SampleAiStylistRepository : AiStylistRepository {
    override val isCloudAiEnabled: Boolean = false

    override suspend fun askStylist(
        userPrompt: String,
        liveInventory: List<ProductEntity>
    ): StylistMessage {
        delay(300)
        val q = userPrompt.lowercase()

        val matched = when {
            "wedding" in q || "bridal" in q || "shaadi" in q || "lehenga" in q ->
                liveInventory.filter {
                    it.category.contains("Lehenga", true) ||
                        it.category.contains("Rajputi", true) ||
                        it.category.contains("Boutique Special", true)
                }
            "saree" in q || "banarasi" in q || "silk" in q ->
                liveInventory.filter {
                    it.category.contains("Saree", true) ||
                        it.category.contains("Blouse", true)
                }
            "festive" in q || "diwali" in q || "karwa" in q || "party" in q || "sangeet" in q ->
                liveInventory.filter {
                    it.category.contains("Anarkali", true) ||
                        it.category.contains("Naira", true) ||
                        it.category.contains("Gown", true)
                }
            "office" in q || "daily" in q || "kurti" in q || "casual" in q ->
                liveInventory.filter {
                    it.category.contains("Kurti", true) ||
                        it.category.contains("Palazzo", true) ||
                        it.category.contains("Designer Suit", true)
                }
            "stitch" in q || "tailor" in q || "blouse" in q || "custom" in q ->
                liveInventory.filter {
                    it.category.contains("Custom Stitching", true) ||
                        it.category.contains("Blouse", true)
                }
            "pink" in q || "blush" in q || "ivory" in q || "gold" in q || "black" in q || "navy" in q ->
                liveInventory.filter { design ->
                    val colors = design.colorsCsv.lowercase()
                    ("pink" in q && "pink" in colors) ||
                        ("blush" in q && "blush" in colors) ||
                        ("ivory" in q && "ivory" in colors) ||
                        ("gold" in q && "gold" in colors) ||
                        ("black" in q && "black" in colors) ||
                        ("navy" in q && "navy" in colors)
                }
            else -> liveInventory.filter { it.isBestSeller || it.isNewArrival }
        }.ifEmpty { liveInventory.take(3) }.take(3)

        val replyText = buildString {
            appendLine("[Sample Style Guide — enable Firebase for live Gemini AI]")
            appendLine()
            if (matched.isEmpty()) {
                append("New dress designs are being added by Pinki Chouhan. You can message ${PariBrandInfo.WHATSAPP_NUMBER} on WhatsApp to share or ask about look photos.")
            } else {
                val colorTip = when {
                    "wedding" in q || "bridal" in q -> "Antique gold, champagne ivory, and blush rose pair wonderfully with heritage Kundan jewellery."
                    "festive" in q || "sangeet" in q -> "Try champagne gold earrings, an organza potli, and metallic juttis for a glowing festive look."
                    "office" in q || "casual" in q -> "Keep it airy with pearl studs, delicate gold bangles, and nude kolhapuris."
                    else -> "Balance royal navy, warm cream, and blush tones with champagne gold accents and pearl drop earrings."
                }
                appendLine("Namaste! I'm ANANYA, your Pari Boutique lookbook guide. Here are dress designs from our photo gallery to inspire your look:")
                appendLine()
                matched.forEachIndexed { idx, d ->
                    appendLine("${idx + 1}. ${d.name} (${d.category}) — ${d.fabric} • Colors: ${d.colorsCsv}")
                }
                appendLine()
                append("Styling Tip: $colorTip")
            }
        }

        return StylistMessage(
            id = "ai_${System.currentTimeMillis()}",
            fromStylist = true,
            text = replyText,
            recommendedProductIds = matched.map { it.id },
            isSampleResponse = true
        )
    }
}
