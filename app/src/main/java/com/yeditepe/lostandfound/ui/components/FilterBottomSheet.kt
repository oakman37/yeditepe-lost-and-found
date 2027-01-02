package com.yeditepe.lostandfound.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yeditepe.lostandfound.model.Category
import com.yeditepe.lostandfound.model.ItemStatus
import com.yeditepe.lostandfound.model.Location

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    categories: List<Category>,
    locations: List<Location>,
    selectedCategory: Category?,
    selectedLocation: Location?,
    selectedStatus: ItemStatus?,
    onSelectCategory: (Category?) -> Unit,
    onSelectLocation: (Location?) -> Unit,
    onSelectStatus: (ItemStatus?) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Filters",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
                TextButton(onClick = onClearAll) {
                    Text("Clear all", color = colorScheme.primary)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Status", style = MaterialTheme.typography.labelLarge, color = colorScheme.onSurface)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                items(listOf(ItemStatus.LOST, ItemStatus.FOUND, ItemStatus.DELIVERED)) { status ->
                    val active = selectedStatus == status
                    FilterChip(
                        selected = active,
                        onClick = { onSelectStatus(if (active) null else status) },
                        label = { Text(status.label) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Category", style = MaterialTheme.typography.labelLarge, color = colorScheme.onSurface)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                items(categories) { cat ->
                    val active = selectedCategory?.id == cat.id
                    FilterChip(
                        selected = active,
                        onClick = { onSelectCategory(if (active) null else cat) },
                        label = { Text(cat.name) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Building / Faculty", style = MaterialTheme.typography.labelLarge, color = colorScheme.onSurface)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                items(locations) { loc ->
                    val active = selectedLocation?.id == loc.id
                    FilterChip(
                        selected = active,
                        onClick = { onSelectLocation(if (active) null else loc) },
                        label = { Text(loc.name) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Show results")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
