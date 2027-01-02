package com.yeditepe.lostandfound.ui.activity

import androidx.annotation.DrawableRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yeditepe.lostandfound.data.repository.LostAndFoundRepository
import com.yeditepe.lostandfound.model.HandoverState
import com.yeditepe.lostandfound.model.Item
import com.yeditepe.lostandfound.model.ItemStatus
import com.yeditepe.lostandfound.ui.components.HandoverActionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ActivityRole {
    YOUR_POST,
    JOINED
}

enum class ActivityStatus {
    AWAITING_REPLY,
    DISCUSSION_ONGOING,
    APPROVAL_SAVED,
    OTHER_PARTY_CONFIRMED,
    COMPLETED
}

data class ActivityEntry(
    val id: String,
    val title: String,
    val role: ActivityRole,
    val status: ActivityStatus,
    val subtitle: String,
    val suggestedCounterpartName: String? = null,
    @DrawableRes val imageResId: Int? = null,
    val imageUrl: String? = null
)

data class PendingActivityHandover(
    val itemId: String,
    val itemTitle: String,
    val actionType: HandoverActionType,
    val suggestedCounterpartName: String? = null
)

data class MyActivityUiState(
    val entries: List<ActivityEntry> = emptyList(),
    val pendingHandover: PendingActivityHandover? = null,
    val snackbarMessage: String? = null
)

class MyActivityViewModel(
    private val repository: LostAndFoundRepository
) : ViewModel() {

    private val pendingHandover = MutableStateFlow<PendingActivityHandover?>(null)
    private val snackbarMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<MyActivityUiState> = combine(
        repository.observeMyActivityItems(),
        pendingHandover,
        snackbarMessage
    ) { items, dialog, message ->
        MyActivityUiState(
            entries = items.map { it.toActivityEntry() },
            pendingHandover = dialog,
            snackbarMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MyActivityUiState()
    )

    fun requestMarkHandedOver(entry: ActivityEntry) {
        pendingHandover.value = PendingActivityHandover(
            itemId = entry.id,
            itemTitle = entry.title,
            actionType = HandoverActionType.MARK_HANDED_OVER,
            suggestedCounterpartName = entry.suggestedCounterpartName
        )
    }

    fun requestConfirmReceived(entry: ActivityEntry) {
        pendingHandover.value = PendingActivityHandover(
            itemId = entry.id,
            itemTitle = entry.title,
            actionType = HandoverActionType.CONFIRM_RECEIVED,
            suggestedCounterpartName = entry.suggestedCounterpartName
        )
    }

    fun dismissDialog() {
        pendingHandover.value = null
    }

    fun confirmHandover(counterpartName: String?) {
        val pending = pendingHandover.value ?: return
        pendingHandover.value = null
        viewModelScope.launch {
            when (pending.actionType) {
                HandoverActionType.MARK_HANDED_OVER -> {
                    repository.markAsHandedOver(
                        itemId = pending.itemId,
                        counterpartName = counterpartName
                    )
                    snackbarMessage.value = "Approval saved"
                }
                HandoverActionType.CONFIRM_RECEIVED -> {
                    repository.confirmReceived(itemId = pending.itemId)
                    snackbarMessage.value = "Handover completed"
                }
            }
        }
    }

    fun consumeSnackbarMessage() {
        snackbarMessage.value = null
    }

    companion object {
        internal fun Item.toActivityEntry(): ActivityEntry {
            val role = if (isCurrentUserOwner) ActivityRole.YOUR_POST else ActivityRole.JOINED
            val suggestedCounterpart = handoverCounterpartName
                ?: comments.lastOrNull { !it.isOwnerBadge }?.authorName?.substringBefore(" ")

            val (activityStatus, subtitle) = when {
                handoverState == HandoverState.COMPLETED || status == ItemStatus.DELIVERED -> {
                    ActivityStatus.COMPLETED to "Will be removed in 7 days"
                }
                handoverState == HandoverState.FINDER_CONFIRMED -> {
                    val detail = handoverCounterpartName?.let {
                        "Waiting for $it's confirmation"
                    } ?: "Waiting for the other party's confirmation"
                    ActivityStatus.APPROVAL_SAVED to detail
                }
                handoverState == HandoverState.OTHER_PARTY_CONFIRMED -> {
                    ActivityStatus.OTHER_PARTY_CONFIRMED to "Other party confirmed"
                }
                replyCount == 0 -> {
                    ActivityStatus.AWAITING_REPLY to "Removed in 3 days if no reply"
                }
                else -> {
                    val replyLabel = if (replyCount == 1) "1 reply" else "$replyCount replies"
                    ActivityStatus.DISCUSSION_ONGOING to "$replyLabel · $postedAgo"
                }
            }

            return ActivityEntry(
                id = id,
                title = title,
                role = role,
                status = activityStatus,
                subtitle = subtitle,
                suggestedCounterpartName = suggestedCounterpart,
                imageResId = imageResId,
                imageUrl = imageUrls.firstOrNull()
            )
        }

        fun provideFactory(
            repository: LostAndFoundRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MyActivityViewModel(repository = repository) as T
            }
        }
    }
}
