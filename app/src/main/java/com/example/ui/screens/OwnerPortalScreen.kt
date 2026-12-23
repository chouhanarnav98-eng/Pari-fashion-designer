package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BannerEntity
import com.example.data.CategoryEntity
import com.example.data.ContactInquiryEntity
import com.example.data.PariBrandInfo
import com.example.data.ProductEntity
import com.example.ui.components.BoutiqueImage
import com.example.ui.components.PariCrestLogo
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoutureGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.GoldBorderLight
import com.example.ui.theme.GoldButtonBrush
import com.example.ui.theme.RoyalNavy
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerPortalScreen(
    isOwnerCodeConfigured: Boolean,
    isOwnerUnlocked: Boolean,
    ownerAuthError: String?,
    products: List<ProductEntity>,
    categories: List<CategoryEntity>,
    banners: List<BannerEntity>,
    inquiries: List<ContactInquiryEntity>,
    customLogoPath: String?,
    onSetupInitialCode: (String, String) -> Unit,
    onUnlock: (String) -> Unit,
    onClearAuthError: () -> Unit,
    onLock: () -> Unit,
    onChangeOwnerCode: (current: String, newCode: String, confirm: String) -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onDeleteProductsBulk: (List<String>) -> Unit,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveBanner: (BannerEntity) -> Unit,
    onImportImage: suspend (Uri, String) -> String?,
    onUpdateLogo: (Uri) -> Unit,
    onResetLogo: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopAppBar(
            title = { Text("Design Listing Portal", color = ChampagneGold, fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = RoyalNavy,
                navigationIconContentColor = ChampagneGold,
                actionIconContentColor = ChampagneGold
            ),
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
                }
            },
            actions = {
                if (isOwnerUnlocked) {
                    TextButton(onClick = { onLock() }) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Lock", color = ChampagneGold)
                    }
                }
            }
        )

        if (!isOwnerUnlocked) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(GoldButtonBrush)
            )
            OwnerSecretCodeGate(
                isConfigured = isOwnerCodeConfigured,
                error = ownerAuthError,
                onClearError = onClearAuthError,
                onSetup = onSetupInitialCode,
                onUnlock = onUnlock
            )
            return@Column
        }

        var selectedTab by remember { mutableIntStateOf(0) }
        val tabs = listOf("Dress Designs", "Banner & Logo", "Categories & Inquiries", "Security")

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = RoyalNavy,
            contentColor = ChampagneGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = ChampagneGold,
                    height = 3.dp
                )
            },
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxWidth()
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    selectedContentColor = ChampagneGold,
                    unselectedContentColor = Color.White.copy(alpha = 0.72f),
                    text = { Text(label) }
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(GoldButtonBrush)
        )

        when (selectedTab) {
            0 -> DesignListingsTab(
                designs = products,
                categories = categories,
                onSaveDesign = onSaveProduct,
                onDeleteDesign = onDeleteProduct,
                onDeleteDesignsBulk = onDeleteProductsBulk,
                onImportImage = onImportImage
            )
            1 -> LookbookBannerLogoTab(
                banners = banners,
                customLogoPath = customLogoPath,
                onSaveBanner = onSaveBanner,
                onImportImage = onImportImage,
                onUpdateLogo = onUpdateLogo,
                onResetLogo = onResetLogo
            )
            2 -> CategoriesInquiriesTab(
                categories = categories,
                inquiries = inquiries,
                onAddCategory = onAddCategory,
                onDeleteCategory = onDeleteCategory
            )
            3 -> OwnerSecurityTab(
                onChangeOwnerCode = onChangeOwnerCode,
                onLock = onLock
            )
        }
    }
}

@Composable
private fun OwnerSecretCodeGate(
    isConfigured: Boolean,
    error: String?,
    onClearError: () -> Unit,
    onSetup: (String, String) -> Unit,
    onUnlock: (String) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showCode by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.Shield, contentDescription = null, tint = CoutureGold, modifier = Modifier.size(56.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (isConfigured) "Owner & Listing Verification" else "Set Your Listing Secret Code",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isConfigured) {
                "Enter your private listing secret code to upload and manage ${PariBrandInfo.BRAND_NAME} dress photos & designs."
            } else {
                "For your security, no passcode is built into the app source code. Enter your preferred listing code (minimum 4 characters) below — it is saved securely on this device as a salted hash."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = code,
            onValueChange = {
                code = it
                onClearError()
            },
            label = { Text(if (isConfigured) "Listing Secret Code" else "Create Listing Secret Code") },
            visualTransformation = if (showCode) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showCode = !showCode }) {
                    Icon(
                        imageVector = if (showCode) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (showCode) "Hide secret code" else "Show secret code"
                    )
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("owner_code_input")
        )
        if (!isConfigured) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = confirm,
                onValueChange = {
                    confirm = it
                    onClearError()
                },
                label = { Text("Confirm Listing Secret Code") },
                visualTransformation = if (showCode) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("owner_code_confirm_input")
            )
        }
        if (error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error, color = CrimsonError, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (isConfigured) onUnlock(code) else onSetup(code, confirm)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("owner_unlock_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (isConfigured) "Unlock Listing Portal" else "Save Code & Enter Portal")
        }
    }
}

@Composable
private fun DesignListingsTab(
    designs: List<ProductEntity>,
    categories: List<CategoryEntity>,
    onSaveDesign: (ProductEntity) -> Unit,
    onDeleteDesign: (String) -> Unit,
    onDeleteDesignsBulk: (List<String>) -> Unit,
    onImportImage: suspend (Uri, String) -> String?
) {
    val selectedIds = remember { mutableStateListOf<String>() }
    var editingDesign by remember { mutableStateOf<ProductEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteConfirmIds by remember { mutableStateOf<List<String>?>(null) }

    Column(
        modifier = Modifier
            .widthIn(max = 980.dp)
            .fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    editingDesign = null
                    showEditor = true
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("owner_add_design_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Dress Design Photo")
            }
            if (selectedIds.isNotEmpty()) {
                Button(
                    onClick = { deleteConfirmIds = selectedIds.toList() },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete (${selectedIds.size})")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(designs, key = { it.id }) { d ->
                val isChecked = d.id in selectedIds
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldBorderLight.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                if (checked) selectedIds.add(d.id) else selectedIds.remove(d.id)
                            }
                        )
                        BoutiqueImage(
                            imageRef = d.imageRefs.first(),
                            contentDescription = d.name,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(d.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${d.category} • ${d.fabric}", style = MaterialTheme.typography.bodySmall, color = CoutureGold, maxLines = 1)
                            Text(
                                text = "${d.imageRefs.size} photo(s) • ${d.colorsCsv}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = {
                            editingDesign = d
                            showEditor = true
                        }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit design")
                        }
                        IconButton(onClick = { deleteConfirmIds = listOf(d.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete design", tint = CrimsonError)
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        DesignEditorSheet(
            initial = editingDesign,
            categories = categories.map { it.name }.ifEmpty { PariBrandInfo.DEFAULT_CATEGORIES },
            onImportImage = onImportImage,
            onDismiss = { showEditor = false },
            onSave = { saved ->
                onSaveDesign(saved)
                showEditor = false
            }
        )
    }

    deleteConfirmIds?.let { idsToDelete ->
        AlertDialog(
            onDismissRequest = { deleteConfirmIds = null },
            title = { Text("Confirm Delete") },
            text = {
                Text(
                    if (idsToDelete.size == 1) {
                        "Are you sure you want to permanently remove this dress design?"
                    } else {
                        "Are you sure you want to permanently remove ${idsToDelete.size} selected designs?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (idsToDelete.size == 1) onDeleteDesign(idsToDelete.first())
                        else onDeleteDesignsBulk(idsToDelete)
                        selectedIds.removeAll(idsToDelete.toSet())
                        deleteConfirmIds = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = Color.White)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmIds = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DesignEditorSheet(
    initial: ProductEntity?,
    categories: List<String>,
    onImportImage: suspend (Uri, String) -> String?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: categories.first()) }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var fabric by remember { mutableStateOf(initial?.fabric ?: "Pure Silk") }
    var sizes by remember { mutableStateOf(initial?.sizesCsv ?: "S,M,L,XL,Custom Fit") }
    var colors by remember { mutableStateOf(initial?.colorsCsv ?: "Royal Navy,Gold,Cream") }
    var isNew by remember { mutableStateOf(initial?.isNewArrival ?: true) }
    var isTrending by remember { mutableStateOf(initial?.isTrending ?: false) }
    var isSignature by remember { mutableStateOf(initial?.isBestSeller ?: false) }
    val photos = remember {
        mutableStateListOf<String>().apply {
            addAll(initial?.imageRefs ?: listOf("img_bridal_lehenga"))
        }
    }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5),
        onResult = { uris ->
            scope.launch {
                uris.forEach { uri ->
                    val savedPath = onImportImage(uri, "dress_look")
                    if (savedPath != null) photos.add(savedPath)
                }
            }
        }
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (initial == null) "List New Dress Design" else "Edit Dress Design",
                style = MaterialTheme.typography.headlineSmall
            )

            Text("Dress Photos (${photos.size})", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(photos.toList()) { ref ->
                    Surface(shape = RoundedCornerShape(10.dp), modifier = Modifier.size(76.dp)) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            BoutiqueImage(imageRef = ref, contentDescription = null, modifier = Modifier.fillMaxSize())
                            IconButton(
                                onClick = { if (photos.size > 1) photos.remove(ref) },
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = "Remove photo", tint = Color.White)
                            }
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = {
                            multiPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.height(76.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = "Upload dress photos")
                    }
                }
            }

            OutlinedTextField(name, { name = it }, label = { Text("Design Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(description, { description = it }, label = { Text("Design Notes / Styling Details") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(fabric, { fabric = it }, label = { Text("Fabric") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            Text("Category", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                categories.forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                }
            }

            OutlinedTextField(sizes, { sizes = it }, label = { Text("Available Sizes / Custom Fit") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(colors, { colors = it }, label = { Text("Colors (comma separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            ToggleRow("New Arrival Look", isNew) { isNew = it }
            ToggleRow("Trending Design", isTrending) { isTrending = it }
            ToggleRow("Signature Look", isSignature) { isSignature = it }

            Button(
                onClick = {
                    val cleanName = name.trim().ifEmpty { return@Button }
                    onSave(
                        ProductEntity(
                            id = initial?.id ?: "pb_${System.currentTimeMillis()}",
                            name = cleanName,
                            category = category,
                            description = description.trim().ifEmpty { "Signature dress design by ${PariBrandInfo.BRAND_NAME}." },
                            fabric = fabric.trim().ifEmpty { "Silk Blend" },
                            priceInr = initial?.priceInr ?: 0,
                            discountPriceInr = null,
                            sizesCsv = sizes.trim().ifEmpty { "S,M,L,XL,Custom Fit" },
                            colorsCsv = colors.trim().ifEmpty { "Royal Navy,Gold" },
                            imageRefsCsv = photos.joinToString("|"),
                            stockCount = initial?.stockCount ?: 1,
                            inStock = true,
                            isNewArrival = isNew,
                            isTrending = isTrending,
                            isBestSeller = isSignature,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (initial == null) "Publish Design to Lookbook" else "Save Design Changes")
            }
        }
    }
}

@Composable
private fun LookbookBannerLogoTab(
    banners: List<BannerEntity>,
    customLogoPath: String?,
    onSaveBanner: (BannerEntity) -> Unit,
    onImportImage: suspend (Uri, String) -> String?,
    onUpdateLogo: (Uri) -> Unit,
    onResetLogo: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val heroBanner = banners.firstOrNull { it.isHero }
    var heroTitle by remember(heroBanner?.title) { mutableStateOf(heroBanner?.title ?: "Discover Your Perfect Style") }
    var heroSubtitle by remember(heroBanner?.subtitle) { mutableStateOf(heroBanner?.subtitle ?: PariBrandInfo.TAGLINE) }
    var heroImageRef by remember(heroBanner?.imageRef) { mutableStateOf(heroBanner?.imageRef ?: "img_royal_hero") }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onUpdateLogo(uri)
    }
    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val path = onImportImage(uri, "hero_banner")
                if (path != null) heroImageRef = path
            }
        }
    }

    Column(
        modifier = Modifier
            .widthIn(max = 860.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Boutique Brand Logo", style = MaterialTheme.typography.titleMedium)
                PariCrestLogo(customLogoPath = customLogoPath, size = 76.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Text("Upload New Logo")
                    }
                    OutlinedButton(onClick = onResetLogo) { Text("Restore Crest") }
                }
            }
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Lookbook Hero Banner", style = MaterialTheme.typography.titleMedium)
                BoutiqueImage(
                    imageRef = heroImageRef,
                    contentDescription = "Hero banner preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                OutlinedButton(
                    onClick = { bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload Banner Photo")
                }
                OutlinedTextField(heroTitle, { heroTitle = it }, label = { Text("Headline") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(heroSubtitle, { heroSubtitle = it }, label = { Text("Subtitle") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        onSaveBanner(
                            BannerEntity(
                                id = heroBanner?.id ?: "ban-hero",
                                title = heroTitle.trim().ifEmpty { "Discover Your Perfect Style" },
                                subtitle = heroSubtitle.trim().ifEmpty { PariBrandInfo.TAGLINE },
                                imageRef = heroImageRef,
                                isHero = true
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Update Lookbook Banner") }
            }
        }
    }
}

@Composable
private fun CategoriesInquiriesTab(
    categories: List<CategoryEntity>,
    inquiries: List<ContactInquiryEntity>,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    var newCategory by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 980.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Manage Dress Categories (${categories.size})", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(newCategory, { newCategory = it }, label = { Text("New Category") }, singleLine = true, modifier = Modifier.weight(1f))
                Button(onClick = {
                    if (newCategory.isNotBlank()) {
                        onAddCategory(newCategory)
                        newCategory = ""
                    }
                }) { Text("Add") }
            }
        }
        items(categories, key = { it.name }) { cat ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(cat.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = { onDeleteCategory(cat.name) }) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove category", tint = CrimsonError)
                }
            }
        }
        if (inquiries.isNotEmpty()) {
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Text("Saved Design Inquiries (${inquiries.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(inquiries, key = { it.id }) { inq ->
                Card(shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, GoldBorderLight.copy(alpha = 0.6f))) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${inq.name} • ${inq.phone}", style = MaterialTheme.typography.titleSmall)
                        Text(inq.message, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerSecurityTab(
    onChangeOwnerCode: (current: String, newCode: String, confirm: String) -> Unit,
    onLock: () -> Unit
) {
    var current by remember { mutableStateOf("") }
    var newCode by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Change Listing Secret Code", style = MaterialTheme.typography.titleLarge)
        Text(
            "Your listing code is stored only as a salted PBKDF2 hash on this device — never displayed publicly.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(current, { current = it }, label = { Text("Current Secret Code") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(newCode, { newCode = it }, label = { Text("New Secret Code") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(confirm, { confirm = it }, label = { Text("Confirm New Secret Code") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                onChangeOwnerCode(current, newCode, confirm)
                current = ""; newCode = ""; confirm = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Update Secret Code") }
        OutlinedButton(onClick = onLock, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Lock Listing Portal Now")
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
