package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.ui.components.BoutiqueProductCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldBorderLight
import com.example.ui.theme.GoldButtonBrush
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyDeep
import com.example.ui.theme.WarmCreamCard

private enum class LookSortOption(val label: String) {
    FEATURED("Featured"),
    NEWEST("Newest"),
    NAME("A–Z")
}

@Composable
fun ShopScreen(
    products: List<ProductEntity>,
    categories: List<CategoryEntity>,
    selectedCategory: String,
    searchQuery: String,
    wishlistIds: Set<String>,
    onSelectCategory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenProduct: (ProductEntity) -> Unit,
    onToggleWishlist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var sortOption by remember { mutableStateOf(LookSortOption.FEATURED) }
    val sortedLooks = remember(products, sortOption) {
        when (sortOption) {
            LookSortOption.FEATURED -> products
            LookSortOption.NEWEST -> products.sortedByDescending { it.createdAt }
            LookSortOption.NAME -> products.sortedBy { it.name.lowercase() }
        }
    }

    val allChips = remember(categories) {
        buildList {
            add("All")
            add("New Arrivals")
            add("Signature")
            add("Trending")
            add("Saved")
            addAll(categories.map { it.name })
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Royal Midnight Navy Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalNavy),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Dress Designs & Lookbook",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ChampagneGold
                )
                Text(
                    text = "${sortedLooks.size} design(s) • $selectedCategory",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.82f)
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search sarees, lehenga, poshak, blouse...", color = RoyalNavy.copy(alpha = 0.58f)) },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = stringResource(R.string.cd_search), tint = RoyalNavy)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "Clear", tint = RoyalNavy)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = WarmCreamCard,
                        unfocusedContainerColor = WarmCreamCard,
                        focusedTextColor = RoyalNavyDeep,
                        unfocusedTextColor = RoyalNavyDeep,
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = GoldBorderLight.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("designs_search_input")
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(GoldButtonBrush)
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(allChips, key = { it }) { chip ->
                val isSelected = selectedCategory.equals(chip, ignoreCase = true)
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCategory(chip) },
                    label = { Text(chip, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal) },
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = GoldBorderLight.copy(alpha = 0.7f),
                        selectedBorderColor = ChampagneGold
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalNavy,
                        selectedLabelColor = ChampagneGold,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.testTag("designs_chip_$chip")
                )
            }
        }

        LazyRow(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(LookSortOption.entries) { option ->
                val active = sortOption == option
                FilterChip(
                    selected = active,
                    onClick = { sortOption = option },
                    label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampagneGold.copy(alpha = 0.35f),
                        selectedLabelColor = RoyalNavyDeep
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = active,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = GoldBorderLight
                    )
                )
            }
        }

        if (sortedLooks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Style, contentDescription = null, modifier = Modifier.size(48.dp), tint = ChampagneGold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No matching designs found", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Try another category or clear your search filter.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = {
                            onSearchQueryChange("")
                            onSelectCategory("All")
                            sortOption = LookSortOption.FEATURED
                        },
                        border = BorderStroke(1.2.dp, GoldBorderLight)
                    ) {
                        Text("Show All Designs")
                    }
                }
            }
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxSize()
            ) {
                val columns = when {
                    maxWidth >= 740.dp -> 3
                    maxWidth >= 340.dp -> 2
                    else -> 1
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(sortedLooks, key = { it.id }) { design ->
                        BoutiqueProductCard(
                            product = design,
                            isWishlisted = design.id in wishlistIds,
                            onClick = { onOpenProduct(design) },
                            onToggleWishlist = { onToggleWishlist(design.id) },
                            modifier = Modifier.testTag("designs_card_${design.id}")
                        )
                    }
                }
            }
        }
    }
}
