package com.yeditepe.lostandfound.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yeditepe.lostandfound.data.SampleData
import com.yeditepe.lostandfound.data.repository.LostAndFoundRepository
import com.yeditepe.lostandfound.model.Category
import com.yeditepe.lostandfound.model.ForumComment
import com.yeditepe.lostandfound.model.Item
import com.yeditepe.lostandfound.model.ItemStatus
import com.yeditepe.lostandfound.model.Location
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedUiState(
    val items: List<Item> = SampleData.items,
    val categories: List<Category> = SampleData.categories,
    val locations: List<Location> = SampleData.locations,
    val searchQuery: String = "",
    val selectedCategory: Category? = null,
    val selectedLocation: Location? = null,
    val selectedStatus: ItemStatus? = null,
    val sortNewestFirst: Boolean = true,
    val selectedItemId: String? = null,
    val selectedBottomTab: Int = 0,
    val isFilterSheetOpen: Boolean = false
) {
    val filteredItems: List<Item>
        get() = items
            .filter { item ->
                val matchesQuery = searchQuery.isBlank() ||
                        item.title.contains(searchQuery, ignoreCase = true) ||
                        item.description.contains(searchQuery, ignoreCase = true) ||
                        item.location.name.contains(searchQuery, ignoreCase = true) ||
                        item.category.name.contains(searchQuery, ignoreCase = true)
                val matchesCategory = selectedCategory == null || item.category.id == selectedCategory.id
                val matchesLocation = selectedLocation == null || item.location.id == selectedLocation.id
                val matchesStatus = selectedStatus == null || item.status == selectedStatus
                matchesQuery && matchesCategory && matchesLocation && matchesStatus
            }
            .let { list ->
                if (sortNewestFirst) list.sortedByDescending { it.createdAtEpochMs }
                else list.sortedBy { it.createdAtEpochMs }
            }

    val selectedItem: Item?
        get() = items.firstOrNull { it.id == selectedItemId }
}

class FeedViewModel(
    private val repository: LostAndFoundRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        FeedUiState(
            items = if (repository == null) SampleData.items else emptyList(),
            categories = repository?.categories ?: SampleData.categories,
            locations = repository?.locations ?: SampleData.locations
        )
    )
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        if (repository != null) {
            viewModelScope.launch {
                repository.observeAllItems().collect { dbItems ->
                    _uiState.update { it.copy(items = dbItems) }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: Category?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectLocation(location: Location?) {
        _uiState.update { it.copy(selectedLocation = location) }
    }

    fun selectStatus(status: ItemStatus?) {
        _uiState.update { it.copy(selectedStatus = status) }
    }

    fun toggleSort() {
        _uiState.update { it.copy(sortNewestFirst = !it.sortNewestFirst) }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = null,
                selectedLocation = null,
                selectedStatus = null
            )
        }
    }

    fun setFilterSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isFilterSheetOpen = open) }
    }

    fun openItemDetail(itemId: String) {
        _uiState.update { it.copy(selectedItemId = itemId) }
    }

    fun closeItemDetail() {
        _uiState.update { it.copy(selectedItemId = null) }
    }

    fun selectBottomTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedBottomTab = tabIndex, selectedItemId = null) }
    }

    fun addComment(itemId: String, message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return

        if (repository != null) {
            viewModelScope.launch {
                repository.addForumComment(itemId = itemId, message = trimmed)
            }
            return
        }

        val newComment = ForumComment(
            id = "c_${System.currentTimeMillis()}",
            authorName = "You",
            authorInitials = "ZA",
            isOwnerBadge = false,
            timeAgo = "Just now",
            message = trimmed
        )

        _uiState.update { state ->
            val updatedItems = state.items.map { item ->
                if (item.id == itemId) {
                    val updatedComments = item.comments + newComment
                    item.copy(
                        comments = updatedComments,
                        replyCount = updatedComments.size
                    )
                } else {
                    item
                }
            }
            state.copy(items = updatedItems)
        }
    }

    fun replaceItems(newItems: List<Item>) {
        _uiState.update { it.copy(items = newItems) }
    }

    companion object {
        fun provideFactory(
            repository: LostAndFoundRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FeedViewModel(repository = repository) as T
            }
        }
    }
}
