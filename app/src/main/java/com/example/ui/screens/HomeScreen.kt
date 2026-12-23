package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BannerEntity
import com.example.data.CategoryEntity
import com.example.data.PariBrandInfo
import com.example.data.ProductEntity
import com.example.data.ReviewEntity
import com.example.ui.components.BoutiqueImage
import com.example.ui.components.BoutiqueProductCard
import com.example.ui.components.PariCrestLogo
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoutureGold
import com.example.ui.theme.GoldBorderLight
import com.example.ui.theme.GoldButtonBrush
import com.example.ui.theme.InstagramPink
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyDeep
import com.example.ui.theme.WarmCreamCard
import com.example.ui.theme.WhatsAppGreen
import com.example.util.ExternalActions

@Composable
fun HomeScreen(
    products: List<ProductEntity>,
    categories: List<CategoryEntity>,
    banners: List<BannerEntity>,
    reviews: List<ReviewEntity>,
    wishlistIds: Set<String>,
    customLogoPath: String?,
    onShopCategory: (String) -> Unit,
    onOpenProduct: (ProductEntity) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onOpenAnanya: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenContact: () -> Unit,
    onOpenOwnerPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val heroBanner = banners.firstOrNull { it.isHero }
    val heroBgRef = heroBanner?.imageRef?.takeIf { it.startsWith("/") } ?: "img_royal_hero"
    val newArrivals = products.filter { it.isNewArrival }.ifEmpty { products.take(6) }
    val signatureLooks = products.filter { it.isBestSeller }.ifEmpty { products.take(6) }
    val trendingLooks = products.filter { it.isTrending }.ifEmpty { products.reversed().take(6) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 0.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Top Utility Strip (Royal Midnight Navy)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalNavyDeep),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { ExternalActions.openGoogleMaps(context) }
                    ) {
                        Icon(
                            Icons.Outlined.LocationOn,
                            contentDescription = "Location",
                            tint = ChampagneGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Moolchand Marg, Neemuch, MP",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                ExternalActions.openWhatsAppMessage(
                                    context,
                                    "Hello ${PariBrandInfo.FULL_NAME}! I'd like to inquire about your dress designs."
                                )
                            }
                        ) {
                            Icon(
                                Icons.Outlined.Chat,
                                contentDescription = "WhatsApp",
                                tint = WhatsAppGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                PariBrandInfo.WHATSAPP_NUMBER,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                        Icon(
                            Icons.Outlined.CameraAlt,
                            contentDescription = "Instagram",
                            tint = InstagramPink,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { ExternalActions.openInstagram(context) }
                        )
                    }
                }
            }
        }

        // 2. Main Royal Navigation Header (Lookbook search + Saved count)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalNavy),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        PariCrestLogo(customLogoPath = customLogoPath, size = 44.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "PARI",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    letterSpacing = 2.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = ChampagneGold,
                                lineHeight = 18.sp
                            )
                            Text(
                                text = "BOUTIQUE",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                                color = ChampagneGold.copy(alpha = 0.9f),
                                lineHeight = 12.sp
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = { onShopCategory("All") },
                            shape = RoundedCornerShape(50),
                            color = WarmCreamCard,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(36.dp)
                                .testTag("header_search_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Search designs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalNavy.copy(alpha = 0.65f)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.Outlined.Search,
                                    contentDescription = "Search designs",
                                    tint = RoyalNavy,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenSaved,
                            modifier = Modifier.testTag("header_saved_btn")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (wishlistIds.isNotEmpty()) {
                                        Badge(containerColor = ChampagneGold, contentColor = RoyalNavyDeep) {
                                            Text(wishlistIds.size.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Saved looks",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Royal Hero Lookbook Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalNavyDeep)
                    .height(250.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxSize()
                ) {
                    BoutiqueImage(
                        imageRef = heroBgRef,
                        contentDescription = "PARI BOUTIQUE dress design lookbook",
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .fillMaxHeight()
                            .align(Alignment.CenterEnd)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to RoyalNavyDeep,
                                    0.38f to RoyalNavyDeep,
                                    0.58f to RoyalNavyDeep.copy(alpha = 0.72f),
                                    0.82f to Color.Transparent,
                                    1.0f to RoyalNavyDeep.copy(alpha = 0.12f)
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .align(Alignment.TopCenter)
                            .background(GoldButtonBrush)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .align(Alignment.BottomCenter)
                            .background(GoldButtonBrush)
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                            .fillMaxWidth(0.66f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Discover Your",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Normal,
                                fontSize = 23.sp
                            ),
                            color = ChampagneGold
                        )
                        Text(
                            text = "Perfect Style.",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Bold,
                                fontSize = 31.sp,
                                lineHeight = 34.sp
                            ),
                            color = Color(0xFFF7E09B)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = heroBanner?.subtitle ?: "Signature dress designs & custom boutique looks.",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        GoldGradientButton(
                            text = "Explore Looks",
                            onClick = { onShopCategory("All") },
                            modifier = Modifier.testTag("hero_explore_looks")
                        )
                    }
                }
            }
        }

        // 3b. Design Lookbook Only Notice Strip
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .testTag("home_lookbook_notice"),
                shape = RoundedCornerShape(12.dp),
                color = WarmCreamCard,
                border = BorderStroke(1.2.dp, GoldBorderLight)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(RoyalNavy),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Checkroom,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Design Lookbook Only • No Online Sale",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = RoyalNavyDeep
                        )
                        Text(
                            text = "Browse, save & send dress design photos via Share or WhatsApp.",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalNavy.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }

        // 4. Browse Dress Categories (12 gold-bordered portrait cards)
        item {
            Spacer(modifier = Modifier.height(16.dp))
            OrnamentalSectionHeading(title = "Dress Categories")
            Spacer(modifier = Modifier.height(10.dp))

            val lookImages = listOf(
                "img_look_1", "img_look_2", "img_look_3", "img_look_4", "img_look_5", "img_look_6",
                "img_bridal_lehenga", "img_anarkali_gown", "img_festive_saree", "img_heritage_jewelry",
                "img_look_1", "img_look_2"
            )
            LazyRow(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories.indices.toList(), key = { categories[it].name }) { idx ->
                    val cat = categories[idx]
                    val imgRef = lookImages.getOrElse(idx) { cat.coverImageKey }
                    Column(
                        modifier = Modifier
                            .width(86.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, GoldBorderLight, RoundedCornerShape(10.dp))
                            .background(RoyalNavy)
                            .clickable { onShopCategory(cat.name) }
                            .testTag("home_cat_${cat.name}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BoutiqueImage(
                            imageRef = imgRef,
                            contentDescription = cat.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .background(RoyalNavy)
                                .padding(horizontal = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat.name.replace(" Collection", ""),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    lineHeight = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 5. Three Royal Midnight Navy Lookbook Highlight Cards
        item {
            Spacer(modifier = Modifier.height(18.dp))
            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                val wide = maxWidth >= 680.dp
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RoyalPromoCard(
                            title = "New Arrivals",
                            subtitle = "Browse our latest\ndress designs & photos.",
                            buttonLabel = "Explore Looks",
                            imageRef = "img_card_arrivals",
                            icon = null,
                            onClick = { onShopCategory("New Arrivals") },
                            modifier = Modifier.weight(1f)
                        )
                        RoyalPromoCard(
                            title = "Signature Looks",
                            subtitle = "Most Loved\nBoutique Designs",
                            buttonLabel = "View Designs",
                            imageRef = "img_card_sellers",
                            icon = Icons.Outlined.WorkspacePremium,
                            onClick = { onShopCategory("Signature") },
                            modifier = Modifier.weight(1f)
                        )
                        RoyalPromoCard(
                            title = "Custom Stitching",
                            subtitle = "Tailored to your\nstyle & perfect fit",
                            buttonLabel = "Ask on WhatsApp",
                            imageRef = "img_card_offers",
                            icon = Icons.Outlined.Checkroom,
                            onClick = {
                                ExternalActions.openWhatsAppMessage(
                                    context,
                                    "Hello ${PariBrandInfo.FULL_NAME}! I'd like to share & discuss custom stitching dress designs."
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            RoyalPromoCard(
                                title = "New Arrivals",
                                subtitle = "Browse our latest\ndress designs & photos.",
                                buttonLabel = "Explore Looks",
                                imageRef = "img_card_arrivals",
                                icon = null,
                                onClick = { onShopCategory("New Arrivals") },
                                modifier = Modifier.width(292.dp)
                            )
                        }
                        item {
                            RoyalPromoCard(
                                title = "Signature Looks",
                                subtitle = "Most Loved\nBoutique Designs",
                                buttonLabel = "View Designs",
                                imageRef = "img_card_sellers",
                                icon = Icons.Outlined.WorkspacePremium,
                                onClick = { onShopCategory("Signature") },
                                modifier = Modifier.width(292.dp)
                            )
                        }
                        item {
                            RoyalPromoCard(
                                title = "Custom Stitching",
                                subtitle = "Tailored to your\nstyle & perfect fit",
                                buttonLabel = "Ask on WhatsApp",
                                imageRef = "img_card_offers",
                                icon = Icons.Outlined.Checkroom,
                                onClick = {
                                    ExternalActions.openWhatsAppMessage(
                                        context,
                                        "Hello ${PariBrandInfo.FULL_NAME}! I'd like to share & discuss custom stitching dress designs."
                                    )
                                },
                                modifier = Modifier.width(292.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. 4-Column Boutique Studio Highlights Bar (pure lookbook — no shipping/payments)
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(14.dp),
                color = RoyalNavy,
                border = BorderStroke(1.5.dp, GoldBorderLight)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 560.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TrustBadgeItem(Icons.Outlined.Style, "Handpicked", "Latest Designs")
                            TrustDivider()
                            TrustBadgeItem(Icons.Outlined.Checkroom, "Custom Fit", "Tailored Stitching")
                            TrustDivider()
                            TrustBadgeItem(Icons.Outlined.Chat, "Direct Inquiry", "WhatsApp 9406869201")
                            TrustDivider()
                            TrustBadgeItem(Icons.Outlined.Storefront, "Neemuch Studio", "Moolchand Marg")
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TrustBadgeItem(Icons.Outlined.Style, "Handpicked", "Latest Designs", Modifier.weight(1f))
                                TrustBadgeItem(Icons.Outlined.Checkroom, "Custom Fit", "Tailored Stitching", Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TrustBadgeItem(Icons.Outlined.Chat, "Direct Inquiry", "WhatsApp 9406869201", Modifier.weight(1f))
                                TrustBadgeItem(Icons.Outlined.Storefront, "Neemuch Studio", "Moolchand Marg", Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Live New Arrivals Photo Carousel
        if (newArrivals.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                HomeSectionWithSeeAll(
                    title = "New Dress Arrivals",
                    onSeeAll = { onShopCategory("New Arrivals") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(newArrivals.take(8), key = { "new_${it.id}" }) { design ->
                        BoutiqueProductCard(
                            product = design,
                            isWishlisted = design.id in wishlistIds,
                            onClick = { onOpenProduct(design) },
                            onToggleWishlist = { onToggleWishlist(design.id) },
                            compactWidth = 176.dp,
                            modifier = Modifier.testTag("home_new_${design.id}")
                        )
                    }
                }
            }
        }

        // Live Signature Looks Photo Carousel
        if (signatureLooks.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                HomeSectionWithSeeAll(
                    title = "Signature Looks",
                    onSeeAll = { onShopCategory("Signature") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(signatureLooks.take(8), key = { "sig_${it.id}" }) { design ->
                        BoutiqueProductCard(
                            product = design,
                            isWishlisted = design.id in wishlistIds,
                            onClick = { onOpenProduct(design) },
                            onToggleWishlist = { onToggleWishlist(design.id) },
                            compactWidth = 176.dp,
                            modifier = Modifier.testTag("home_sig_${design.id}")
                        )
                    }
                }
            }
        }

        // Live Trending Designs Photo Carousel
        if (trendingLooks.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                HomeSectionWithSeeAll(
                    title = "Trending Designs",
                    onSeeAll = { onShopCategory("Trending") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(trendingLooks.take(8), key = { "trend_${it.id}" }) { design ->
                        BoutiqueProductCard(
                            product = design,
                            isWishlisted = design.id in wishlistIds,
                            onClick = { onOpenProduct(design) },
                            onToggleWishlist = { onToggleWishlist(design.id) },
                            compactWidth = 176.dp,
                            modifier = Modifier.testTag("home_trend_${design.id}")
                        )
                    }
                }
            }
        }

        // ANANYA Style Guide Banner CTA
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                onClick = onOpenAnanya,
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .testTag("home_ananya_banner"),
                shape = RoundedCornerShape(14.dp),
                color = WarmCreamCard,
                border = BorderStroke(1.2.dp, GoldBorderLight)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(RoyalNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Meet ANANYA — Style Guide", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RoyalNavyDeep)
                            Text("Get outfit, color & wedding look ideas", style = MaterialTheme.typography.labelSmall, color = RoyalNavy.copy(alpha = 0.72f))
                        }
                    }
                    GoldGradientButton(text = "Ask Now", onClick = onOpenAnanya, compact = true)
                }
            }
        }

        // 7. What Our Clients Say
        item {
            Spacer(modifier = Modifier.height(20.dp))
            OrnamentalSectionHeading(title = "What Our Clients Say")
            Spacer(modifier = Modifier.height(10.dp))
            val avatars = listOf("img_card_arrivals", "img_card_sellers", "img_look_1")
            LazyRow(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reviews.indices.toList(), key = { reviews[it].id }) { idx ->
                    val rev = reviews[idx]
                    val avatarRef = avatars[idx % avatars.size]
                    Surface(
                        modifier = Modifier.width(282.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = WarmCreamCard,
                        border = BorderStroke(1.dp, GoldBorderLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BoutiqueImage(
                                imageRef = avatarRef,
                                contentDescription = rev.customerName,
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, ChampagneGold, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row {
                                    repeat(rev.rating) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFE9A923), modifier = Modifier.size(14.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "\"${rev.comment}\"",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = RoyalNavyDeep,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("– ${rev.customerName}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = RoyalNavyDeep)
                                if (rev.verifiedPurchase) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = RoyalNavy
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Outlined.Verified, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(11.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Boutique Client", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 8. Follow Us on Instagram Photo Gallery
        item {
            Spacer(modifier = Modifier.height(20.dp))
            OrnamentalSectionHeading(title = "Follow Us on Instagram", showInstagramIcon = true)
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("img_look_1", "img_look_2", "img_look_3", "img_look_4", "img_look_5", "img_look_6")) { ref ->
                    BoutiqueImage(
                        imageRef = ref,
                        contentDescription = "Pari Boutique Instagram dress look",
                        modifier = Modifier
                            .size(width = 106.dp, height = 108.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, GoldBorderLight, RoundedCornerShape(10.dp))
                            .clickable { ExternalActions.openInstagram(context) }
                    )
                }
                item {
                    Surface(
                        onClick = { ExternalActions.openInstagram(context) },
                        shape = RoundedCornerShape(10.dp),
                        color = RoyalNavy,
                        border = BorderStroke(1.5.dp, ChampagneGold),
                        modifier = Modifier.size(width = 186.dp, height = 108.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                PariBrandInfo.INSTAGRAM_HANDLE,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = InstagramPink, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Follow Us",
                                    style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic),
                                    color = ChampagneGold
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }

        // 9. Royal Midnight Navy Footer
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalNavyDeep),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(GoldButtonBrush)
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PariCrestLogo(customLogoPath = customLogoPath, size = 56.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(PariBrandInfo.FULL_NAME, style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                                Text(PariBrandInfo.TAGLINE, style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic), color = ChampagneGold.copy(alpha = 0.85f))
                                Text("Founder: ${PariBrandInfo.FOUNDER}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Our Studio", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    PariBrandInfo.ADDRESS,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.86f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                GoldGradientButton(
                                    text = "View on Google Maps",
                                    onClick = { ExternalActions.openGoogleMaps(context) },
                                    compact = true
                                )
                            }
                            Surface(
                                onClick = {
                                    ExternalActions.openWhatsAppMessage(
                                        context,
                                        "Hello ${PariBrandInfo.FULL_NAME}! I'd like to share & discuss a dress design photo."
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = WhatsAppGreen,
                                modifier = Modifier
                                    .width(142.dp)
                                    .testTag("footer_whatsapp_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Outlined.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Chat on\nWhatsApp",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        PariBrandInfo.WHATSAPP_NUMBER,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = ChampagneGold.copy(alpha = 0.25f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "About Studio  •  Custom Fit  •  Contact  •  Privacy",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenContact() }
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenOwnerPortal)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("footer_owner_link")
                            ) {
                                Icon(Icons.Outlined.Lock, contentDescription = null, tint = ChampagneGold.copy(alpha = 0.75f), modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Add Designs", style = MaterialTheme.typography.labelSmall, color = ChampagneGold.copy(alpha = 0.75f))
                            }
                        }

                        Text(
                            text = "© 2026 ${PariBrandInfo.BRAND_NAME}. All Rights Reserved.  |  Dress Lookbook • Neemuch",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoldGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(GoldButtonBrush)
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (compact) 12.dp else 18.dp,
                vertical = if (compact) 7.dp else 9.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = text,
                style = (if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge)
                    .copy(fontWeight = FontWeight.Bold),
                color = RoyalNavyDeep
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = RoyalNavyDeep,
                modifier = Modifier.size(if (compact) 12.dp else 15.dp)
            )
        }
    }
}

@Composable
private fun OrnamentalSectionHeading(
    title: String,
    showInstagramIcon: Boolean = false
) {
    Row(
        modifier = Modifier
            .widthIn(max = 1040.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = GoldBorderLight
        )
        Spacer(modifier = Modifier.width(10.dp))
        if (showInstagramIcon) {
            Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = InstagramPink, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.width(10.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = GoldBorderLight
        )
    }
}

@Composable
private fun RoyalPromoCard(
    title: String,
    subtitle: String,
    buttonLabel: String,
    imageRef: String,
    icon: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(166.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, GoldBorderLight),
        colors = CardDefaults.cardColors(containerColor = RoyalNavyDeep)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            BoutiqueImage(
                imageRef = imageRef,
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth(0.56f)
                    .fillMaxHeight()
                    .align(Alignment.CenterEnd)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to RoyalNavyDeep,
                            0.46f to RoyalNavyDeep,
                            0.72f to RoyalNavyDeep.copy(alpha = 0.52f),
                            1.0f to Color.Transparent
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(14.dp)
                    .fillMaxWidth(0.68f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (icon != null) {
                        Icon(icon, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ChampagneGold,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(14.dp))
                GoldGradientButton(text = buttonLabel, onClick = onClick, compact = true)
            }
        }
    }
}

@Composable
private fun TrustBadgeItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = ChampagneGold, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

@Composable
private fun TrustDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(ChampagneGold.copy(alpha = 0.35f))
    )
}

@Composable
private fun HomeSectionWithSeeAll(
    title: String,
    onSeeAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .widthIn(max = 1040.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onSeeAll)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "View All",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = CoutureGold
            )
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = CoutureGold,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
