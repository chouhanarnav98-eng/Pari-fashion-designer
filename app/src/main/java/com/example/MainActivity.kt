package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.BoutiqueAppState
import com.example.ui.PariBoutiqueViewModel
import com.example.ui.components.ProductDetailBottomSheet
import com.example.ui.screens.AnanyaStylistScreen
import com.example.ui.screens.ContactAndProfileScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OwnerPortalScreen
import com.example.ui.screens.SavedLooksScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.PariBoutiqueTheme
import com.example.ui.theme.RoyalNavyDeep

object PariNeemuchRoutes {
    const val HOME = "home"
    const val DESIGNS = "designs"
    const val ANANYA = "ananya"
    const val SAVED = "saved"
    const val MORE = "more"
    const val OWNER_PORTAL = "owner_portal"
}

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    NavTab(PariNeemuchRoutes.HOME, R.string.nav_home, Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_home"),
    NavTab(PariNeemuchRoutes.DESIGNS, R.string.nav_shop, Icons.Filled.Checkroom, Icons.Outlined.Checkroom, "nav_designs"),
    NavTab(PariNeemuchRoutes.ANANYA, R.string.nav_stylist, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ananya"),
    NavTab(PariNeemuchRoutes.SAVED, R.string.nav_saved, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_saved"),
    NavTab(PariNeemuchRoutes.MORE, R.string.nav_contact, Icons.Filled.Menu, Icons.Outlined.Menu, "nav_more")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
        )
        setContent {
            val viewModel: PariBoutiqueViewModel = viewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(state.isDarkTheme) {
                val style = if (state.isDarkTheme) {
                    SystemBarStyle.dark(Color.Transparent.toArgb())
                } else {
                    SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            PariBoutiqueTheme(darkTheme = state.isDarkTheme) {
                PariBoutiqueNeemuchApp(viewModel = viewModel, state = state)
            }
        }
    }
}

@Composable
fun PariBoutiqueNeemuchApp(
    viewModel: PariBoutiqueViewModel,
    state: BoutiqueAppState
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentDest = backStack?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    val showChrome = currentDest?.route != PariNeemuchRoutes.OWNER_PORTAL

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val savedDesigns = remember(state.products, state.wishlistIds) {
        state.products.filter { it.id in state.wishlistIds }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = RoyalNavyDeep,
                        tonalElevation = 4.dp
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = { NavIcon(tab, selected, state.wishlistIds.size) },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RoyalNavyDeep,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = ChampagneGold,
                                    unselectedIconColor = Color.White.copy(alpha = 0.72f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.72f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail(containerColor = RoyalNavyDeep) {
                        bottomTabs.forEach { tab ->
                            val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = { NavIcon(tab, selected, state.wishlistIds.size) },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = RoyalNavyDeep,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = ChampagneGold,
                                    unselectedIconColor = Color.White.copy(alpha = 0.72f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.72f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = PariNeemuchRoutes.HOME,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(PariNeemuchRoutes.HOME) {
                        HomeScreen(
                            products = state.products,
                            categories = state.categories,
                            banners = state.banners,
                            reviews = state.reviews,
                            wishlistIds = state.wishlistIds,
                            customLogoPath = state.customLogoPath,
                            onShopCategory = { cat ->
                                viewModel.selectCategory(cat)
                                navigateTab(PariNeemuchRoutes.DESIGNS)
                            },
                            onOpenProduct = viewModel::openProductDetail,
                            onToggleWishlist = viewModel::toggleWishlist,
                            onOpenAnanya = { navigateTab(PariNeemuchRoutes.ANANYA) },
                            onOpenSaved = { navigateTab(PariNeemuchRoutes.SAVED) },
                            onOpenContact = { navigateTab(PariNeemuchRoutes.MORE) },
                            onOpenOwnerPortal = { navController.navigate(PariNeemuchRoutes.OWNER_PORTAL) }
                        )
                    }

                    composable(PariNeemuchRoutes.DESIGNS) {
                        ShopScreen(
                            products = state.filteredProducts,
                            categories = state.categories,
                            selectedCategory = state.selectedCategory,
                            searchQuery = state.searchQuery,
                            wishlistIds = state.wishlistIds,
                            onSelectCategory = viewModel::selectCategory,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onOpenProduct = viewModel::openProductDetail,
                            onToggleWishlist = viewModel::toggleWishlist
                        )
                    }

                    composable(PariNeemuchRoutes.ANANYA) {
                        AnanyaStylistScreen(
                            messages = state.stylistMessages,
                            products = state.products,
                            isLoading = state.isStylistLoading,
                            isCloudAiEnabled = viewModel.aiStylistRepository.isCloudAiEnabled,
                            onSendMessage = viewModel::sendStylistMessage,
                            onOpenProduct = viewModel::openProductDetail
                        )
                    }

                    composable(PariNeemuchRoutes.SAVED) {
                        SavedLooksScreen(
                            savedDesigns = savedDesigns,
                            onOpenDesign = viewModel::openProductDetail,
                            onToggleSave = viewModel::toggleWishlist,
                            onExploreDesigns = { navigateTab(PariNeemuchRoutes.DESIGNS) }
                        )
                    }

                    composable(PariNeemuchRoutes.MORE) {
                        ContactAndProfileScreen(
                            profile = state.customerProfile,
                            customLogoPath = state.customLogoPath,
                            isDarkTheme = state.isDarkTheme,
                            onToggleDarkTheme = viewModel::toggleDarkTheme,
                            onSubmitReview = viewModel::submitReview,
                            onSubmitInquiry = viewModel::submitInquiry,
                            onOpenOwnerPortal = { navController.navigate(PariNeemuchRoutes.OWNER_PORTAL) }
                        )
                    }

                    composable(PariNeemuchRoutes.OWNER_PORTAL) {
                        OwnerPortalScreen(
                            isOwnerCodeConfigured = state.isOwnerCodeConfigured,
                            isOwnerUnlocked = state.isOwnerUnlocked,
                            ownerAuthError = state.ownerAuthError,
                            products = state.products,
                            categories = state.categories,
                            banners = state.banners,
                            inquiries = state.inquiries,
                            customLogoPath = state.customLogoPath,
                            onSetupInitialCode = viewModel::setupInitialOwnerCode,
                            onUnlock = viewModel::unlockOwnerPortal,
                            onClearAuthError = viewModel::clearOwnerAuthError,
                            onLock = viewModel::lockOwnerPortal,
                            onChangeOwnerCode = viewModel::changeOwnerCode,
                            onSaveProduct = viewModel::saveProduct,
                            onDeleteProduct = viewModel::deleteProduct,
                            onDeleteProductsBulk = viewModel::deleteProductsBulk,
                            onAddCategory = viewModel::addCategory,
                            onDeleteCategory = viewModel::deleteCategory,
                            onSaveBanner = viewModel::saveBanner,
                            onImportImage = viewModel::importImageFromUri,
                            onUpdateLogo = viewModel::updateCustomLogo,
                            onResetLogo = viewModel::resetCustomLogo,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    state.selectedProductDetail?.let { design ->
        ProductDetailBottomSheet(
            product = design,
            isWishlisted = design.id in state.wishlistIds,
            customerNameDefault = state.customerProfile.name,
            relatedReviews = state.reviews.filter {
                it.productName.contains(design.name, ignoreCase = true) ||
                    it.productName.contains(design.category, ignoreCase = true)
            },
            onDismiss = viewModel::closeProductDetail,
            onToggleWishlist = { viewModel.toggleWishlist(design.id) }
        )
    }
}

@Composable
private fun NavIcon(tab: NavTab, selected: Boolean, savedCount: Int) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab.route == PariNeemuchRoutes.SAVED && savedCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = ChampagneGold, contentColor = RoyalNavyDeep) {
                    Text(savedCount.toString())
                }
            }
        ) {
            Icon(icon, contentDescription = stringResource(tab.labelRes))
        }
    } else {
        Icon(icon, contentDescription = stringResource(tab.labelRes))
    }
}
