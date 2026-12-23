package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductEntity::class,
        CategoryEntity::class,
        OfferEntity::class,
        CouponEntity::class,
        BannerEntity::class,
        ReviewEntity::class,
        CartItemEntity::class,
        WishlistEntity::class,
        OrderEntity::class,
        ContactInquiryEntity::class,
        CustomerProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PariBoutiqueDatabase : RoomDatabase() {
    abstract fun dao(): PariBoutiqueDao

    companion object {
        @Volatile
        private var INSTANCE: PariBoutiqueDatabase? = null

        fun getInstance(context: Context): PariBoutiqueDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PariBoutiqueDatabase::class.java,
                    "pari_boutique_neemuch.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object PariSeedData {
    val categories = listOf(
        CategoryEntity("Sarees", 1, "img_festive_saree"),
        CategoryEntity("Designer Suits", 2, "img_anarkali_gown"),
        CategoryEntity("Kurtis", 3, "img_anarkali_gown"),
        CategoryEntity("Lehenga", 4, "img_bridal_lehenga"),
        CategoryEntity("Gowns", 5, "img_anarkali_gown"),
        CategoryEntity("Anarkali Suits", 6, "img_anarkali_gown"),
        CategoryEntity("Naira Cut Dresses", 7, "img_bridal_lehenga"),
        CategoryEntity("Rajputi Poshak", 8, "img_bridal_lehenga"),
        CategoryEntity("Designer Blouses", 9, "img_festive_saree"),
        CategoryEntity("Palazzo", 10, "img_anarkali_gown"),
        CategoryEntity("Custom Stitching", 11, "img_heritage_jewelry"),
        CategoryEntity("Boutique Special Collection", 12, "img_bridal_lehenga")
    )

    val products = listOf(
        ProductEntity(
            id = "pb-saree-01",
            name = "Neelambari Banarasi Silk Saree",
            category = "Sarees",
            description = "Pure handwoven Banarasi katan silk saree with antique gold zari border and heirloom paisley pallu. Ideal for weddings and Karwa Chauth.",
            fabric = "Handloom Katan Silk",
            priceInr = 7499,
            discountPriceInr = 5999,
            sizesCsv = "Free Size (5.5m + Blouse)",
            colorsCsv = "Sapphire Navy,Blush Pink,Gold",
            imageRefsCsv = "img_festive_saree|img_heritage_jewelry",
            stockCount = 6,
            isNewArrival = true,
            isBestSeller = true,
            isTrending = true
        ),
        ProductEntity(
            id = "pb-suit-02",
            name = "Gulab Zari Designer Suit Set",
            category = "Designer Suits",
            description = "Three-piece boutique embroidered salwar suit in silk blend with scalloped organza dupatta and hand-worked neckline.",
            fabric = "Silk Blend & Organza",
            priceInr = 3899,
            discountPriceInr = 3199,
            sizesCsv = "S,M,L,XL,XXL,Custom Fit",
            colorsCsv = "Blush Pink,Ivory,Wine",
            imageRefsCsv = "img_anarkali_gown",
            stockCount = 9,
            isNewArrival = true,
            isTrending = true
        ),
        ProductEntity(
            id = "pb-kurti-03",
            name = "Ivory Chikankari Festive Kurti",
            category = "Kurtis",
            description = "Straight-cut ivory festive kurti with fine thread work and delicate gold gota cuffs for effortless elegance.",
            fabric = "Pure Cotton Silk",
            priceInr = 1699,
            discountPriceInr = 1299,
            sizesCsv = "S,M,L,XL,XXL",
            colorsCsv = "Ivory,Blush Pink,Sage",
            imageRefsCsv = "img_anarkali_gown",
            stockCount = 14,
            isBestSeller = true
        ),
        ProductEntity(
            id = "pb-lehenga-04",
            name = "Noor-e-Sahar Bridal Lehenga",
            category = "Lehenga",
            description = "Handcrafted bridal lehenga featuring rich zardozi, dabka, and sequin motifs with a shimmering net dupatta.",
            fabric = "Raw Silk & Velvet",
            priceInr = 24999,
            discountPriceInr = 19999,
            sizesCsv = "S,M,L,XL,Custom Fit",
            colorsCsv = "Midnight Navy,Blush Rose,Crimson",
            imageRefsCsv = "img_bridal_lehenga|img_heritage_jewelry",
            stockCount = 3,
            isNewArrival = true,
            isBestSeller = true,
            isTrending = true
        ),
        ProductEntity(
            id = "pb-gown-05",
            name = "Champagne Shimmer Reception Gown",
            category = "Gowns",
            description = "Floor-length flared evening gown tailored for reception nights and sangeet celebrations with subtle gold shimmer.",
            fabric = "Georgette & Satin Lining",
            priceInr = 6999,
            discountPriceInr = 5499,
            sizesCsv = "S,M,L,XL,Custom Fit",
            colorsCsv = "Champagne Gold,Blush Pink,Black",
            imageRefsCsv = "img_anarkali_gown",
            stockCount = 5,
            isTrending = true
        ),
        ProductEntity(
            id = "pb-anarkali-06",
            name = "Chandni Ivory Floor Anarkali",
            category = "Anarkali Suits",
            description = "24-kali regal Anarkali suit with floral zari work along the yoke and hem, paired with a gossamer organza dupatta.",
            fabric = "Chanderi Silk & Organza",
            priceInr = 5499,
            discountPriceInr = 4499,
            sizesCsv = "XS,S,M,L,XL,Custom Fit",
            colorsCsv = "Ivory Gold,Rose Pink",
            imageRefsCsv = "img_anarkali_gown|img_bridal_lehenga",
            stockCount = 7,
            isNewArrival = true,
            isBestSeller = true
        ),
        ProductEntity(
            id = "pb-naira-07",
            name = "Aarya Festive Naira Cut Dress",
            category = "Naira Cut Dresses",
            description = "Trendy high-slit Naira cut ethnic dress with mirror-work border and coordinated straight pants and dupatta.",
            fabric = "Chinon Silk",
            priceInr = 3299,
            discountPriceInr = 2599,
            sizesCsv = "S,M,L,XL,XXL",
            colorsCsv = "Blush Pink,Emerald,Mustard",
            imageRefsCsv = "img_bridal_lehenga",
            stockCount = 10,
            isTrending = true,
            isNewArrival = true
        ),
        ProductEntity(
            id = "pb-rajputi-08",
            name = "Royal Malwa Rajputi Poshak",
            category = "Rajputi Poshak",
            description = "Traditional pure silk Rajputi Poshak crafted with intricate kundan, gotta-patti, and hand-braided odhani border.",
            fabric = "Pure Thakurji Silk",
            priceInr = 14999,
            discountPriceInr = 12499,
            sizesCsv = "S,M,L,XL,Custom Fit",
            colorsCsv = "Rani Pink,Saffron Gold,Royal Blue",
            imageRefsCsv = "img_bridal_lehenga|img_heritage_jewelry",
            stockCount = 4,
            isBestSeller = true,
            isTrending = true
        ),
        ProductEntity(
            id = "pb-blouse-09",
            name = "Aari Work Bridal Designer Blouse",
            category = "Designer Blouses",
            description = "Padded boutique blouse featuring antique gold aari and zardozi sleeve embroidery with custom tassel dori.",
            fabric = "Phantom Silk",
            priceInr = 2499,
            discountPriceInr = 1899,
            sizesCsv = "32,34,36,38,40,Custom Fit",
            colorsCsv = "Gold,Black,Blush Pink,Maroon",
            imageRefsCsv = "img_festive_saree",
            stockCount = 12,
            isNewArrival = true
        ),
        ProductEntity(
            id = "pb-palazzo-10",
            name = "Ivory Zari Flared Palazzo Set",
            category = "Palazzo",
            description = "Comfortable flared silk palazzo paired with a short embroidered peplum kurti for daytime festive events.",
            fabric = "Muslin Silk",
            priceInr = 2899,
            discountPriceInr = 2299,
            sizesCsv = "S,M,L,XL,XXL",
            colorsCsv = "Ivory,Peach Blush,Black",
            imageRefsCsv = "img_anarkali_gown",
            stockCount = 8,
            isTrending = false
        ),
        ProductEntity(
            id = "pb-stitch-11",
            name = "Bespoke Custom Stitching Service",
            category = "Custom Stitching",
            description = "Personal measurement consultation and custom boutique tailoring by Pinki Chouhan's team at Moolchand Marg, Neemuch.",
            fabric = "Bring Your Fabric or Choose In-Store",
            priceInr = 999,
            discountPriceInr = 799,
            sizesCsv = "Blouse,Suit,Anarkali,Lehenga,Gown",
            colorsCsv = "Custom Design",
            imageRefsCsv = "img_heritage_jewelry",
            stockCount = 99,
            isBestSeller = true
        ),
        ProductEntity(
            id = "pb-special-12",
            name = "Pari Signature Bridal Heritage Suite",
            category = "Boutique Special Collection",
            description = "Exclusive boutique-curated bridal pairing combining a handcrafted zardozi ensemble with matching antique Kundan styling.",
            fabric = "Handloom Silk & Antique Finish",
            priceInr = 18999,
            discountPriceInr = 15499,
            sizesCsv = "S,M,L,XL,Custom Fit",
            colorsCsv = "Blush & Gold,Ivory & Gold,Midnight & Gold",
            imageRefsCsv = "img_heritage_jewelry|img_bridal_lehenga",
            stockCount = 2,
            isNewArrival = true,
            isBestSeller = true,
            isTrending = true
        )
    )

    val offers = listOf(
        OfferEntity(
            id = "off-wedding",
            title = "Wedding Collection Offer",
            badge = "FLAT 20% OFF",
            description = "Exclusive savings on Bridal Lehengas, Rajputi Poshak & Kundan-paired sets.",
            validUntil = "Valid till 31 Jan 2027",
            active = true
        ),
        OfferEntity(
            id = "off-festival",
            title = "Festival Special Deals",
            badge = "USE PARI15",
            description = "Extra 15% off on Banarasi Sarees, Naira Cut Dresses & Anarkali Suits above ₹2,999.",
            validUntil = "Limited-Time Offer",
            active = true
        ),
        OfferEntity(
            id = "off-local",
            title = "Neemuch Local Express",
            badge = "FREE DELIVERY",
            description = "Complimentary delivery in Neemuch city limits on orders above ₹2,999.",
            validUntil = "Always Active",
            active = true
        )
    )

    val coupons = listOf(
        CouponEntity("PARI15", "15% off festive & boutique orders above ₹2,999", discountPercent = 15, minOrderInr = 2999),
        CouponEntity("WELCOME500", "₹500 off first boutique order above ₹3,500", flatDiscountInr = 500, minOrderInr = 3500),
        CouponEntity("NEEMUCH10", "10% off local Neemuch orders", discountPercent = 10, minOrderInr = 999)
    )

    val banners = listOf(
        BannerEntity(
            id = "ban-hero",
            title = "Discover Your Perfect Style",
            subtitle = "Your Style, Your Choice, Your Perfect Fit.",
            ctaLabel = "Shop Now",
            imageRef = "img_pari_logo_banner",
            isHero = true
        ),
        BannerEntity(
            id = "ban-bridal",
            title = "Royal Bridal & Rajputi Edit",
            subtitle = "Handcrafted luxury tailored at Moolchand Marg, Neemuch",
            ctaLabel = "Explore Lehengas",
            imageRef = "img_bridal_lehenga",
            isHero = false
        )
    )

    val reviews = listOf(
        ReviewEntity(
            id = "rev-1",
            customerName = "Kavita Sharma",
            rating = 5,
            comment = "Ordered a Rajputi Poshak for my sister's wedding in Neemuch. The fitting by Pinki ji was flawless and the zari looked royal!",
            productName = "Royal Malwa Rajputi Poshak",
            verifiedPurchase = true
        ),
        ReviewEntity(
            id = "rev-2",
            customerName = "Meera Rathore",
            rating = 5,
            comment = "Best boutique on Moolchand Marg! My Anarkali suit arrived neatly packed and the custom stitching fit perfectly without any alterations.",
            productName = "Chandni Ivory Floor Anarkali",
            verifiedPurchase = true
        ),
        ReviewEntity(
            id = "rev-3",
            customerName = "Anjali Patidar",
            rating = 5,
            comment = "Loved the Banarasi silk saree quality and instant WhatsApp support. Definitely shopping again for the festive season.",
            productName = "Neelambari Banarasi Silk Saree",
            verifiedPurchase = true
        )
    )
}
