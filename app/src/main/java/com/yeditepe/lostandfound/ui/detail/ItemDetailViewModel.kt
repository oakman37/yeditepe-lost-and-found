package com.yeditepe.lostandfound.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yeditepe.lostandfound.data.repository.LostAndFoundRepository
import com.yeditepe.lostandfound.model.Item
import com.yeditepe.lostandfound.ui.components.HandoverActionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ItemDetailUiState(
    val item: Item? = null,
    val isLoading: Boolean = true,
    val pendingHandoverAction: HandoverActionType? = null,
    val snackbarMessage: String? = null
)

class ItemDetailViewModel(
    private val itemId: String,
    private val repository: LostAndFoundRepository
) : ViewModel() {

    private val pendingAction = MutableStateFlow<HandoverActionType?>(null)
    private val snackbarMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ItemDetailUiState> = combine(
        repository.observeItemById(itemId),
        pendingAction,
        snackbarMessage
    ) { item, action, message ->
        ItemDetailUiState(
            item = item,
            isLoading = false,
            pendingHandoverAction = action,
            snackbarMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ItemDetailUiState(isLoading = true)
    )

    fun sendComment(message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.addForumComment(itemId = itemId, message = trimmed)
            snackbarMessage.value = "Message posted to forum"
        }
    }

    fun requestHandoverAction(actionType: HandoverActionType) {
        pendingAction.value = actionType
    }

    fun dismissHandoverDialog() {
        pendingAction.value = null
    }

    fun confirmHandoverAction(counterpartName: String?) {
        val action = pendingAction.value ?: return
        pendingAction.value = null
        viewModelScope.launch {
            when (action) {
                HandoverActionType.MARK_HANDED_OVER -> {
                    repository.markAsHandedOver(itemId = itemId, counterpartName = counterpartName)
                    snackbarMessage.value = "Approval saved"
                }
                HandoverActionType.CONFIRM_RECEIVED -> {
                    repository.confirmReceived(itemId = itemId)
                    snackbarMessage.value = "Handover completed"
                }
            }
        }
    }

    fun showFeedback(message: String) {
        snackbarMessage.value = message
    }

    fun consumeSnackbarMessage() {
        snackbarMessage.value = null
    }

    companion object {
        fun provideFactory(
            itemId: String,
            repository: LostAndFoundRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ItemDetailViewModel(itemId = itemId, repository = repository) as T
            }
        }
    }
}
