package com.yeditepe.lostandfound.ui.feed

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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

enum class FilterSheetType {
    NONE,
    CATEGORY,
    BUILDING
}

enum class ItemCategory(val label: String) {
    ELECTRONICS("Electronics"),
    WALLETS_CARDS("Wallets & Cards"),
    KEYS("Keys"),
    BAGS("Bags"),
    BOOKS_NOTES("Books & Notes"),
    ACCESSORIES("Accessories"),
    CLOTHING("Clothing"),
    OTHER("Other")
}

enum class CampusBuilding(val label: String) {
    ENGINEERING("Faculty of Engineering"),
    CENTRAL_LIBRARY("Central Library"),
    LAW("Faculty of Law"),
    INONU_CULTURAL("Inonu Cultural Center"),
    MEDICINE("Faculty of Medicine"),
    ARTS_SCIENCES("Faculty of Arts and Sciences"),
    ECONOMICS_ADMIN("Economics and Administrative Sciences"),
    SPORTS_CENTER("Sports Center")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedFilterSection(
    selectedCategory: ItemCategory?,
    selectedBuilding: CampusBuilding?,
    onCategorySelected: (ItemCategory?) -> Unit,
    onBuildingSelected: (CampusBuilding?) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSheet by remember { mutableStateOf(FilterSheetType.NONE) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Category chip (06.1)
        FilterChip(
            selected = selectedCategory != null,
            onClick = { activeSheet = FilterSheetType.CATEGORY },
            label = {
                Text(
                    text = selectedCategory?.label ?: "Category",
                    maxLines = 1
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Category filter",
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (selectedCategory != null) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear category",
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onCategorySelected(null) }
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            shape = RoundedCornerShape(20.dp),
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFF1E293B),
                selectedLabelColor = Color.White,
                selectedLeadingIconColor = Color.White,
                selectedTrailingIconColor = Color.White
            )
        )

        // Building chip (06.2)
        FilterChip(
            selected = selectedBuilding != null,
            onClick = { activeSheet = FilterSheetType.BUILDING },
            label = {
                Text(
                    text = selectedBuilding?.label ?: "Building",
                    maxLines = 1
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Apartment,
                    contentDescription = "Building filter",
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (selectedBuilding != null) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear building",
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onBuildingSelected(null) }
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            shape = RoundedCornerShape(20.dp),
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFF1E293B),
                selectedLabelColor = Color.White,
                selectedLeadingIconColor = Color.White,
                selectedTrailingIconColor = Color.White
            )
        )
    }

    when (activeSheet) {
        FilterSheetType.CATEGORY -> {
            SelectionBottomSheet(
                title = "Category",
                items = ItemCategory.entries,
                labelOf = { it.label },
                selectedItem = selectedCategory,
                onDismiss = { activeSheet = FilterSheetType.NONE },
                onSelect = { item ->
                    onCategorySelected(if (item == selectedCategory) null else item)
                    activeSheet = FilterSheetType.NONE
                }
            )
        }

        FilterSheetType.BUILDING -> {
            SelectionBottomSheet(
                title = "Building",
                items = CampusBuilding.entries,
                labelOf = { it.label },
                selectedItem = selectedBuilding,
                onDismiss = { activeSheet = FilterSheetType.NONE },
                onSelect = { item ->
                    onBuildingSelected(if (item == selectedBuilding) null else item)
                    activeSheet = FilterSheetType.NONE
                }
            )
        }

        FilterSheetType.NONE -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> SelectionBottomSheet(
    title: String,
    items: List<T>,
    labelOf: (T) -> String,
    selectedItem: T?,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF111827),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            HorizontalDivider(color = Color(0xFFF1F5F9))
            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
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
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (isSelected) Color(0xFF2554E8) else Color(0xFF1F2937),
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = Color(0xFF2554E8)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
