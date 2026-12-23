package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R

object PariBrandInfo {
    const val BRAND_NAME = "PARI BOUTIQUE"
    const val FULL_NAME = "PARI BOUTIQUE NEEMUCH"
    const val FOUNDER = "Pinki Chouhan"
    const val ADDRESS = "Moolchand Marg, Neemuch, Madhya Pradesh"
    const val WHATSAPP_NUMBER = "9406869201"
    const val WHATSAPP_INTERNATIONAL = "919406869201"
    const val INSTAGRAM_HANDLE = "@PARI_BOUTIQUE_NEEMUCH_01"
    const val INSTAGRAM_URL = "https://instagram.com/PARI_BOUTIQUE_NEEMUCH_01"
    const val TAGLINE = "Your Style, Your Choice, Your Perfect Fit."
    const val MAPS_URL = "https://maps.app.goo.gl/FqxzSdEF3Rar3o7z5?g_st=ac"
    const val LOCAL_SHIPPING_INR = 0
    const val STANDARD_SHIPPING_INR = 99
    const val FREE_SHIPPING_THRESHOLD_INR = 2999

    val DEFAULT_CATEGORIES = listOf(
        "Sarees",
        "Designer Suits",
        "Kurtis",
        "Lehenga",
        "Gowns",
        "Anarkali Suits",
        "Naira Cut Dresses",
        "Rajputi Poshak",
        "Designer Blouses",
        "Palazzo",
        "Custom Stitching",
        "Boutique Special Collection"
    )

    fun drawableForKey(key: String): Int = when (key) {
        "img_bridal_lehenga" -> R.drawable.img_bridal_lehenga
        "img_anarkali_gown" -> R.drawable.img_anarkali_gown
        "img_festive_saree" -> R.drawable.img_festive_saree
        "img_heritage_jewelry" -> R.drawable.img_heritage_jewelry
        "img_pari_logo_banner" -> R.drawable.img_pari_logo_banner
        "img_pari_emblem" -> R.drawable.img_pari_emblem
        "img_royal_hero" -> R.drawable.img_royal_hero
        "img_card_arrivals" -> R.drawable.img_card_arrivals
        "img_card_sellers" -> R.drawable.img_card_sellers
        "img_card_offers" -> R.drawable.img_card_offers
        "img_look_1" -> R.drawable.img_look_1
        "img_look_2" -> R.drawable.img_look_2
        "img_look_3" -> R.drawable.img_look_3
        "img_look_4" -> R.drawable.img_look_4
        "img_look_5" -> R.drawable.img_look_5
        "img_look_6" -> R.drawable.img_look_6
        else -> R.drawable.img_bridal_lehenga
    }
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val description: String,
    val fabric: String,
    val priceInr: Int,
    val discountPriceInr: Int? = null,
    val sizesCsv: String = "S,M,L,XL,Custom Fit",
    val colorsCsv: String = "Blush Pink,Gold,Ivory",
    val imageRefsCsv: String = "img_bridal_lehenga",
    val stockCount: Int = 5,
    val inStock: Boolean = true,
    val isNewArrival: Boolean = false,
    val isTrending: Boolean = false,
    val isBestSeller: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val effectivePriceInr: Int get() = discountPriceInr?.takeIf { it in 1 until priceInr } ?: priceInr
    val sizes: List<String> get() = sizesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    val colors: List<String> get() = colorsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    val imageRefs: List<String> get() = imageRefsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        .ifEmpty { listOf("img_bridal_lehenga") }
    val discountPercent: Int
        get() = if (discountPriceInr != null && discountPriceInr < priceInr && priceInr > 0) {
            (((priceInr - discountPriceInr).toFloat() / priceInr) * 100).toInt()
        } else 0
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val name: String,
    val displayOrder: Int = 0,
    val coverImageKey: String = "img_bridal_lehenga"
)

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey val id: String,
    val title: String,
    val badge: String,
    val description: String,
    val validUntil: String,
    val active: Boolean = true
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val code: String,
    val description: String,
    val discountPercent: Int = 0,
    val flatDiscountInr: Int = 0,
    val minOrderInr: Int = 0,
    val active: Boolean = true
)

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String = "Shop Now",
    val imageRef: String = "img_pari_logo_banner",
    val isHero: Boolean = false
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val rating: Int,
    val comment: String,
    val productName: String,
    val verifiedPurchase: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cart_items", primaryKeys = ["productId", "size"])
data class CartItemEntity(
    val productId: String,
    val size: String,
    val quantity: Int
)

@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey val productId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderCode: String,
    val customerName: String,
    val customerPhone: String,
    val addressLine: String,
    val city: String,
    val isNeemuchLocal: Boolean,
    val itemsSummary: String,
    val subtotalInr: Int,
    val discountInr: Int,
    val shippingInr: Int,
    val totalInr: Int,
    val couponCode: String?,
    val paymentMethod: String,
    val paymentStatus: String,
    val shippingStatus: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "contact_inquiries")
data class ContactInquiryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val message: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "customer_profile")
data class CustomerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val city: String = "Neemuch",
    val isSignedIn: Boolean = false
)

data class CartItemDetail(
    val product: ProductEntity,
    val size: String,
    val quantity: Int
) {
    val lineTotalInr: Int get() = product.effectivePriceInr * quantity
}
