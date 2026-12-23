package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiStylistRepository
import com.example.data.BannerEntity
import com.example.data.CartItemDetail
import com.example.data.CartItemEntity
import com.example.data.CategoryEntity
import com.example.data.ContactInquiryEntity
import com.example.data.CouponEntity
import com.example.data.CustomerProfileEntity
import com.example.data.OfferEntity
import com.example.data.OrderEntity
import com.example.data.OwnerSecurityRepository
import com.example.data.PariBoutiqueDatabase
import com.example.data.PariBrandInfo
import com.example.data.PariSeedData
import com.example.data.ProductEntity
import com.example.data.ReviewEntity
import com.example.data.SampleAiStylistRepository
import com.example.data.StylistMessage
import com.example.data.WishlistEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BoutiqueAppState(
    val products: List<ProductEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val offers: List<OfferEntity> = emptyList(),
    val coupons: List<CouponEntity> = emptyList(),
    val banners: List<BannerEntity> = emptyList(),
    val reviews: List<ReviewEntity> = emptyList(),
    val cartRaw: List<CartItemEntity> = emptyList(),
    val wishlistIds: Set<String> = emptySet(),
    val orders: List<OrderEntity> = emptyList(),
    val inquiries: List<ContactInquiryEntity> = emptyList(),
    val customerProfile: CustomerProfileEntity = CustomerProfileEntity(),
    val customLogoPath: String? = null,
    val isDarkTheme: Boolean = false,
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val appliedCoupon: CouponEntity? = null,
    val isNeemuchLocalDelivery: Boolean = true,
    val selectedProductDetail: ProductEntity? = null,
    val showCheckoutSheet: Boolean = false,
    val stylistMessages: List<StylistMessage> = listOf(
        StylistMessage(
            id = "welcome",
            fromStylist = true,
            text = "Namaste! I'm ANANYA, your fashion stylist at PARI BOUTIQUE NEEMUCH. Ask me for wedding lehengas, festive sarees, Rajputi Poshak, color pairings, or matching accessories from our listed dress designs & photo lookbook!",
            isSampleResponse = true
        )
    ),
    val isStylistLoading: Boolean = false,
    val isOwnerCodeConfigured: Boolean = false,
    val isOwnerUnlocked: Boolean = false,
    val ownerAuthError: String? = null,
    val statusMessage: String? = null
) {
    val cartDetails: List<CartItemDetail>
        get() = cartRaw.mapNotNull { item ->
            val product = products.find { it.id == item.productId } ?: return@mapNotNull null
            CartItemDetail(product = product, size = item.size, quantity = item.quantity)
        }

    val cartCount: Int get() = cartRaw.sumOf { it.quantity }
    val cartSubtotalInr: Int get() = cartDetails.sumOf { it.lineTotalInr }

    val discountInr: Int
        get() {
            val coupon = appliedCoupon ?: return 0
            if (!coupon.active || cartSubtotalInr < coupon.minOrderInr) return 0
            return if (coupon.discountPercent > 0) {
                (cartSubtotalInr * coupon.discountPercent) / 100
            } else {
                coupon.flatDiscountInr.coerceAtMost(cartSubtotalInr)
            }
        }

    val shippingInr: Int
        get() = when {
            cartSubtotalInr == 0 -> 0
            cartSubtotalInr >= PariBrandInfo.FREE_SHIPPING_THRESHOLD_INR -> 0
            isNeemuchLocalDelivery -> PariBrandInfo.LOCAL_SHIPPING_INR
            else -> PariBrandInfo.STANDARD_SHIPPING_INR
        }

    val grandTotalInr: Int get() = (cartSubtotalInr - discountInr + shippingInr).coerceAtLeast(0)

    val filteredProducts: List<ProductEntity>
        get() {
            val q = searchQuery.trim().lowercase()
            return products.filter { p ->
                val matchesCat = when (selectedCategory) {
                    "All" -> true
                    "Saved" -> p.id in wishlistIds
                    "New Arrivals" -> p.isNewArrival
                    "Trending" -> p.isTrending
                    "Signature", "Best Sellers" -> p.isBestSeller
                    else -> p.category.equals(selectedCategory, ignoreCase = true)
                }
                val matchesQuery = q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.category.lowercase().contains(q) ||
                    p.description.lowercase().contains(q) ||
                    p.fabric.lowercase().contains(q) ||
                    p.colorsCsv.lowercase().contains(q)
                matchesCat && matchesQuery
            }
        }
}

class PariBoutiqueViewModel(application: Application) : AndroidViewModel(application) {

    private val db = PariBoutiqueDatabase.getInstance(application)
    private val dao = db.dao()
    private val securityRepo = OwnerSecurityRepository(application.applicationContext)
    val aiStylistRepository: AiStylistRepository = SampleAiStylistRepository()

    private val _state = MutableStateFlow(BoutiqueAppState())
    val state: StateFlow<BoutiqueAppState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            if (dao.countProducts() == 0) {
                dao.upsertCategories(PariSeedData.categories)
                dao.upsertProducts(PariSeedData.products)
                dao.upsertOffers(PariSeedData.offers)
                dao.upsertCoupons(PariSeedData.coupons)
                dao.upsertBanners(PariSeedData.banners)
                dao.upsertReviews(PariSeedData.reviews)
            }
        }
        viewModelScope.launch {
            dao.observeProducts().collect { list -> _state.update { it.copy(products = list) } }
        }
        viewModelScope.launch {
            dao.observeCategories().collect { list -> _state.update { it.copy(categories = list) } }
        }
        viewModelScope.launch {
            dao.observeOffers().collect { list -> _state.update { it.copy(offers = list) } }
        }
        viewModelScope.launch {
            dao.observeCoupons().collect { list -> _state.update { it.copy(coupons = list) } }
        }
        viewModelScope.launch {
            dao.observeBanners().collect { list -> _state.update { it.copy(banners = list) } }
        }
        viewModelScope.launch {
            dao.observeReviews().collect { list -> _state.update { it.copy(reviews = list) } }
        }
        viewModelScope.launch {
            dao.observeCartItems().collect { list -> _state.update { it.copy(cartRaw = list) } }
        }
        viewModelScope.launch {
            dao.observeWishlistIds().collect { list -> _state.update { it.copy(wishlistIds = list.toSet()) } }
        }
        viewModelScope.launch {
            dao.observeOrders().collect { list -> _state.update { it.copy(orders = list) } }
        }
        viewModelScope.launch {
            dao.observeInquiries().collect { list -> _state.update { it.copy(inquiries = list) } }
        }
        viewModelScope.launch {
            dao.observeCustomerProfile().collect { profile ->
                if (profile != null) _state.update { it.copy(customerProfile = profile) }
            }
        }
        viewModelScope.launch {
            securityRepo.isOwnerCodeConfiguredFlow.collect { configured ->
                _state.update { it.copy(isOwnerCodeConfigured = configured) }
            }
        }
        viewModelScope.launch {
            securityRepo.customLogoPathFlow.collect { path ->
                _state.update { it.copy(customLogoPath = path) }
            }
        }
        viewModelScope.launch {
            securityRepo.isDarkThemeFlow.collect { dark ->
                _state.update { it.copy(isDarkTheme = dark) }
            }
        }
    }

    // Navigation / Catalog filtering
    fun selectCategory(category: String) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun openProductDetail(product: ProductEntity) {
        _state.update { it.copy(selectedProductDetail = product) }
    }

    fun closeProductDetail() {
        _state.update { it.copy(selectedProductDetail = null) }
    }

    fun setShowCheckoutSheet(show: Boolean) {
        _state.update { it.copy(showCheckoutSheet = show) }
    }

    fun toggleDarkTheme(dark: Boolean) {
        viewModelScope.launch { securityRepo.setDarkTheme(dark) }
    }

    // Wishlist & Cart
    fun toggleWishlist(productId: String) {
        val exists = productId in _state.value.wishlistIds
        viewModelScope.launch {
            if (exists) dao.removeWishlist(productId) else dao.addWishlist(WishlistEntity(productId))
        }
    }

    fun addToCart(product: ProductEntity, size: String, quantity: Int = 1, openCheckoutAfter: Boolean = false) {
        if (!product.inStock || product.stockCount <= 0) {
            postMessage("This piece is currently out of stock.")
            return
        }
        viewModelScope.launch {
            val existing = dao.getCartItem(product.id, size)
            val newQty = (existing?.quantity ?: 0) + quantity
            dao.upsertCartItem(CartItemEntity(product.id, size, newQty.coerceAtMost(product.stockCount.coerceAtLeast(1))))
            _state.update {
                it.copy(
                    selectedProductDetail = null,
                    showCheckoutSheet = openCheckoutAfter,
                    statusMessage = "Added ${product.name} ($size) to bag"
                )
            }
        }
    }

    fun updateCartQty(productId: String, size: String, delta: Int) {
        viewModelScope.launch {
            val existing = dao.getCartItem(productId, size) ?: return@launch
            val next = existing.quantity + delta
            if (next <= 0) {
                dao.deleteCartItem(productId, size)
            } else {
                dao.upsertCartItem(existing.copy(quantity = next))
            }
        }
    }

    fun removeCartItem(productId: String, size: String) {
        viewModelScope.launch { dao.deleteCartItem(productId, size) }
    }

    fun toggleNeemuchLocalDelivery(isLocal: Boolean) {
        _state.update { it.copy(isNeemuchLocalDelivery = isLocal) }
    }

    fun applyCouponCode(rawCode: String) {
        val code = rawCode.trim().uppercase()
        if (code.isEmpty()) {
            _state.update { it.copy(appliedCoupon = null, statusMessage = "Coupon cleared") }
            return
        }
        val coupon = _state.value.coupons.firstOrNull { it.code.equals(code, ignoreCase = true) && it.active }
        if (coupon == null) {
            postMessage("Coupon '$code' is invalid or inactive.")
            return
        }
        if (_state.value.cartSubtotalInr < coupon.minOrderInr) {
            postMessage("Minimum order for ${coupon.code} is ₹${coupon.minOrderInr}.")
            return
        }
        _state.update { it.copy(appliedCoupon = coupon, statusMessage = "Coupon ${coupon.code} applied!") }
    }

    fun placeOrder(
        customerName: String,
        customerPhone: String,
        addressLine: String,
        city: String,
        paymentMethod: String
    ): OrderEntity? {
        val current = _state.value
        if (current.cartDetails.isEmpty()) return null
        val orderCode = "PBN-${(10000..99999).random()}"
        val summary = current.cartDetails.joinToString("; ") {
            "${it.product.name} (${it.size} x${it.quantity})"
        }
        val isCod = paymentMethod == "Cash on Delivery"
        val order = OrderEntity(
            orderCode = orderCode,
            customerName = customerName.trim().ifEmpty { "Guest Customer" },
            customerPhone = customerPhone.trim(),
            addressLine = addressLine.trim(),
            city = city.trim().ifEmpty { "Neemuch" },
            isNeemuchLocal = current.isNeemuchLocalDelivery,
            itemsSummary = summary,
            subtotalInr = current.cartSubtotalInr,
            discountInr = current.discountInr,
            shippingInr = current.shippingInr,
            totalInr = current.grandTotalInr,
            couponCode = current.appliedCoupon?.code,
            paymentMethod = paymentMethod,
            paymentStatus = if (isCod) "Pay on Delivery" else "Awaiting Verification",
            shippingStatus = "Order Confirmed"
        )
        viewModelScope.launch {
            dao.upsertOrder(order)
            dao.clearCart()
            dao.upsertCustomerProfile(
                current.customerProfile.copy(
                    name = order.customerName,
                    phone = order.customerPhone,
                    address = order.addressLine,
                    city = order.city,
                    isSignedIn = true
                )
            )
            _state.update {
                it.copy(
                    appliedCoupon = null,
                    showCheckoutSheet = false,
                    statusMessage = if (isCod) {
                        "Order $orderCode confirmed (Cash on Delivery)"
                    } else {
                        "Order $orderCode saved — confirm payment via WhatsApp"
                    }
                )
            }
        }
        return order
    }

    // Customer profile & reviews & contact
    fun saveCustomerProfile(name: String, phone: String, email: String, address: String, city: String) {
        viewModelScope.launch {
            dao.upsertCustomerProfile(
                CustomerProfileEntity(
                    id = 1,
                    name = name.trim(),
                    phone = phone.trim(),
                    email = email.trim(),
                    address = address.trim(),
                    city = city.trim().ifEmpty { "Neemuch" },
                    isSignedIn = name.isNotBlank() || phone.isNotBlank()
                )
            )
            postMessage("Profile saved on this device.")
        }
    }

    fun signOutCustomer() {
        viewModelScope.launch {
            dao.upsertCustomerProfile(CustomerProfileEntity(id = 1, isSignedIn = false))
            postMessage("Signed out.")
        }
    }

    fun submitReview(customerName: String, productName: String, rating: Int, comment: String) {
        if (comment.isBlank()) return
        viewModelScope.launch {
            dao.upsertReview(
                ReviewEntity(
                    id = "rev_${System.currentTimeMillis()}",
                    customerName = customerName.trim().ifEmpty { "Happy Customer" },
                    rating = rating.coerceIn(1, 5),
                    comment = comment.trim(),
                    productName = productName.trim().ifEmpty { "Pari Boutique Collection" },
                    verifiedPurchase = false
                )
            )
            postMessage("Thank you for your review!")
        }
    }

    fun submitInquiry(name: String, phone: String, message: String) {
        if (message.isBlank()) return
        viewModelScope.launch {
            dao.insertInquiry(
                ContactInquiryEntity(
                    id = "inq_${System.currentTimeMillis()}",
                    name = name.trim().ifEmpty { "Visitor" },
                    phone = phone.trim(),
                    message = message.trim()
                )
            )
            postMessage("Inquiry saved! You can also message us on WhatsApp ${PariBrandInfo.WHATSAPP_NUMBER}.")
        }
    }

    // ANANYA AI Stylist
    fun sendStylistMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || _state.value.isStylistLoading) return
        val userMsg = StylistMessage(
            id = "u_${System.currentTimeMillis()}",
            fromStylist = false,
            text = clean
        )
        _state.update {
            it.copy(
                stylistMessages = it.stylistMessages + userMsg,
                isStylistLoading = true
            )
        }
        viewModelScope.launch {
            val reply = aiStylistRepository.askStylist(clean, _state.value.products)
            _state.update {
                it.copy(
                    stylistMessages = it.stylistMessages + reply,
                    isStylistLoading = false
                )
            }
        }
    }

    // Owner Authentication & Security
    fun setupInitialOwnerCode(code: String, confirm: String) {
        if (code.trim().length < 4) {
            _state.update { it.copy(ownerAuthError = "Choose a secret code of at least 4 characters.") }
            return
        }
        if (code.trim() != confirm.trim()) {
            _state.update { it.copy(ownerAuthError = "Secret codes do not match.") }
            return
        }
        viewModelScope.launch {
            val ok = securityRepo.setupInitialOwnerCode(code)
            _state.update {
                it.copy(
                    isOwnerUnlocked = ok,
                    ownerAuthError = if (ok) null else "Secret code is already configured.",
                    statusMessage = if (ok) "Owner portal secured & unlocked" else null
                )
            }
        }
    }

    fun unlockOwnerPortal(code: String) {
        viewModelScope.launch {
            val ok = securityRepo.verifyOwnerCode(code)
            _state.update {
                it.copy(
                    isOwnerUnlocked = ok,
                    ownerAuthError = if (ok) null else "Incorrect owner secret code."
                )
            }
        }
    }

    fun lockOwnerPortal() {
        _state.update { it.copy(isOwnerUnlocked = false, ownerAuthError = null) }
    }

    fun clearOwnerAuthError() {
        _state.update { it.copy(ownerAuthError = null) }
    }

    fun changeOwnerCode(current: String, newCode: String, confirm: String) {
        if (newCode.trim() != confirm.trim()) {
            postMessage("New secret codes do not match.")
            return
        }
        viewModelScope.launch {
            val res = securityRepo.changeOwnerCode(current, newCode)
            res.onSuccess {
                postMessage("Owner secret code updated securely.")
            }.onFailure { err ->
                postMessage(err.message ?: "Could not update secret code.")
            }
        }
    }

    // Owner-Only Mutations (guarded by in-memory unlocked session)
    fun saveProduct(product: ProductEntity) {
        if (!_state.value.isOwnerUnlocked) return
        viewModelScope.launch {
            dao.upsertProduct(product)
            postMessage("Saved product: ${product.name}")
        }
    }

    fun deleteProduct(id: String) {
        if (!_state.value.isOwnerUnlocked) return
        viewModelScope.launch {
            dao.deleteProductById(id)
            postMessage("Product permanently deleted.")
        }
    }

    fun deleteProductsBulk(ids: List<String>) {
        if (!_state.value.isOwnerUnlocked || ids.isEmpty()) return
        viewModelScope.launch {
            dao.deleteProductsByIds(ids)
            postMessage("Deleted ${ids.size} product(s).")
        }
    }

    fun addCategory(name: String) {
        if (!_state.value.isOwnerUnlocked || name.isBlank()) return
        viewModelScope.launch {
            val order = (_state.value.categories.maxOfOrNull { it.displayOrder } ?: 0) + 1
            dao.upsertCategory(CategoryEntity(name.trim(), order, "img_bridal_lehenga"))
            postMessage("Category added: ${name.trim()}")
        }
    }

    fun deleteCategory(name: String) {
        if (!_state.value.isOwnerUnlocked) return
        viewModelScope.launch {
            dao.deleteCategory(name)
            postMessage("Removed category: $name")
        }
    }

    fun saveOffer(offer: OfferEntity) {
        if (!_state.value.isOwnerUnlocked) return
        viewModelScope.launch {
            dao.upsertOffer(offer)
            postMessage("Offer updated: ${offer.title}")
        }
    }

    fun deleteOffer(id: String) {
        if (!_state.value.isOwnerUnlocked) return
        viewModelScope.launch {
            dao.deleteOffer(id)
            postMessage("Offer deleted.")
        }
    }

    fun saveCoupon(coupon: CouponEntity) {
        if (!_state.value.isOwnerUnlocked) return
        viewModelScope.launch {
            dao.upsertCoupon(coupon.copy(code = coupon.code.trim().uppercase()))
            postMessage("Coupon saved: ${coupon.code.uppercase()}")
        }
    }

    fun deleteCoupon(code: String) {
        if (!_state.value.isOwnerUnlocked) return
        viewModelScope.launch {
            dao.deleteCoupon(code)
            postMessage("Coupon deleted.")
        }
    }

    fun saveBanner(banner: BannerEntity) {
        if (!_state.value.isOwnerUnlocked) return
        viewModelScope.launch {
            dao.upsertBanner(banner)
            postMessage("Banner updated.")
        }
    }

    fun updateOrderStatus(orderCode: String, shippingStatus: String, paymentStatus: String) {
        if (!_state.value.isOwnerUnlocked) return
        viewModelScope.launch {
            dao.updateOrderStatus(orderCode, shippingStatus, paymentStatus)
            postMessage("Order $orderCode updated to $shippingStatus")
        }
    }

    suspend fun importImageFromUri(uri: Uri, prefix: String): String? {
        return securityRepo.copyImageToInternalStorage(uri, prefix)
    }

    fun updateCustomLogo(uri: Uri) {
        if (!_state.value.isOwnerUnlocked) return
        viewModelScope.launch {
            val saved = securityRepo.copyImageToInternalStorage(uri, "pari_logo")
            if (saved != null) {
                securityRepo.saveCustomLogoPath(saved)
                postMessage("Boutique logo updated!")
            } else {
                postMessage("Could not load selected logo.")
            }
        }
    }

    fun resetCustomLogo() {
        if (!_state.value.isOwnerUnlocked) return
        viewModelScope.launch {
            securityRepo.saveCustomLogoPath(null)
            postMessage("Restored original Pari Boutique fairy crest logo.")
        }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    private fun postMessage(msg: String) {
        _state.update { it.copy(statusMessage = msg) }
    }
}
