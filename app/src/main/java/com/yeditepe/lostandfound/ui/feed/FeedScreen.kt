package com.yeditepe.lostandfound.ui.feed

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yeditepe.lostandfound.model.Category
import com.yeditepe.lostandfound.model.Item
import com.yeditepe.lostandfound.model.ItemStatus
import com.yeditepe.lostandfound.model.Location
import com.yeditepe.lostandfound.ui.components.EmptyStateView
import com.yeditepe.lostandfound.ui.components.FilterBottomSheet
import com.yeditepe.lostandfound.ui.components.ItemCard
import com.yeditepe.lostandfound.ui.theme.BackgroundLight
import com.yeditepe.lostandfound.ui.theme.BorderGray
import com.yeditepe.lostandfound.ui.theme.BrandBlue
import com.yeditepe.lostandfound.ui.theme.DarkChipBg
import com.yeditepe.lostandfound.ui.theme.SurfaceWhite
import com.yeditepe.lostandfound.ui.theme.TextPrimary
import com.yeditepe.lostandfound.ui.theme.TextSecondary

private enum class ActiveFilterSheet {
    NONE,
    CATEGORY,
    BUILDING
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    uiState: FeedUiState,
    onSearchQueryChange: (String) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onDismissFilterSheet: () -> Unit,
    onSelectCategory: (Category?) -> Unit,
    onSelectLocation: (Location?) -> Unit,
    onSelectStatus: (ItemStatus?) -> Unit,
    onClearFilters: () -> Unit,
    onToggleSort: () -> Unit,
    onItemClick: (Item) -> Unit,
    onTabSelected: (Int) -> Unit
) {
    val filtered = uiState.filteredItems
    var activeSheet by remember { mutableStateOf(ActiveFilterSheet.NONE) }
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Found items",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Everything reported across campus",
                        fontSize = 13.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = "Search found items",
                                fontSize = 14.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear search",
                                        tint = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colorScheme.surface,
                            unfocusedContainerColor = colorScheme.surface,
                            focusedBorderColor = colorScheme.primary,
                            unfocusedBorderColor = colorScheme.outlineVariant,
                            focusedTextColor = colorScheme.onSurface,
                            unfocusedTextColor = colorScheme.onSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val catActive = uiState.selectedCategory != null
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (catActive) colorScheme.onBackground else colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (catActive) colorScheme.onBackground else colorScheme.outlineVariant
                            ),
                            modifier = Modifier.clickable {
                                activeSheet = ActiveFilterSheet.CATEGORY
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = null,
                                    tint = if (catActive) colorScheme.background else colorScheme.onSurface,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiState.selectedCategory?.name ?: "Category",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (catActive) colorScheme.background else colorScheme.onSurface
                                )
                                if (catActive) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Remove category filter",
                                        tint = colorScheme.background,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { onSelectCategory(null) }
                                    )
                                }
                            }
                        }

                        val locActive = uiState.selectedLocation != null
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (locActive) colorScheme.onBackground else colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (locActive) colorScheme.onBackground else colorScheme.outlineVariant
                            ),
                            modifier = Modifier.clickable {
                                activeSheet = ActiveFilterSheet.BUILDING
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Apartment,
                                    contentDescription = null,
                                    tint = if (locActive) colorScheme.background else colorScheme.onSurface,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiState.selectedLocation?.name ?: "Building",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (locActive) colorScheme.background else colorScheme.onSurface
                                )
                                if (locActive) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Remove building filter",
                                        tint = colorScheme.background,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { onSelectLocation(null) }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${filtered.size} items",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (uiState.sortNewestFirst) "Newest" else "Oldest",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.primary,
                            modifier = Modifier.clickable { onToggleSort() }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateView(onClearFilters = onClearFilters)
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    ItemCard(
                        item = item,
                        onClick = onItemClick
                    )
                }
            }
        }
    }

    when (activeSheet) {
        ActiveFilterSheet.CATEGORY -> {
            SingleSelectSheet(
                title = "Category",
                items = uiState.categories,
                labelOf = { it.name },
                selectedItem = uiState.selectedCategory,
                onDismiss = { activeSheet = ActiveFilterSheet.NONE },
                onSelect = { selected ->
                    onSelectCategory(if (selected == uiState.selectedCategory) null else selected)
                    activeSheet = ActiveFilterSheet.NONE
                }
            )
        }

        ActiveFilterSheet.BUILDING -> {
            SingleSelectSheet(
                title = "Building",
                items = uiState.locations,
                labelOf = { it.name },
                selectedItem = uiState.selectedLocation,
                onDismiss = { activeSheet = ActiveFilterSheet.NONE },
                onSelect = { selected ->
                    onSelectLocation(if (selected == uiState.selectedLocation) null else selected)
                    activeSheet = ActiveFilterSheet.NONE
                }
            )
        }

        ActiveFilterSheet.NONE -> Unit
    }

    if (uiState.isFilterSheetOpen) {
        FilterBottomSheet(
            categories = uiState.categories,
            locations = uiState.locations,
            selectedCategory = uiState.selectedCategory,
            selectedLocation = uiState.selectedLocation,
            selectedStatus = uiState.selectedStatus,
            onSelectCategory = onSelectCategory,
            onSelectLocation = onSelectLocation,
            onSelectStatus = onSelectStatus,
            onClearAll = onClearFilters,
            onDismiss = onDismissFilterSheet
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> SingleSelectSheet(
    title: String,
    items: List<T>,
    labelOf: (T) -> String,
    selectedItem: T?,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
            LazyColumn(contentPadding = PaddingValues(vertical = 6.dp)) {
                items(items) { item ->
                    val isSelected = item == selectedItem
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(item) }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = labelOf(item),
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
