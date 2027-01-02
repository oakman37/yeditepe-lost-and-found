package com.yeditepe.lostandfound.model

import androidx.annotation.DrawableRes

data class Item(
    val id: String,
    val title: String,
    val description: String,
    val status: ItemStatus,
    val category: Category,
    val location: Location,
    val imageUrls: List<String>,
    @DrawableRes val imageResId: Int? = null,
    val ownerName: String,
    val ownerInitials: String,
    val isCurrentUserOwner: Boolean = false,
    val postedAgo: String,
    val replyCount: Int,
    val comments: List<ForumComment> = emptyList(),
    val createdAtEpochMs: Long = 0L,
    val ownerEmail: String = "",
    val ownerPhone: String? = null,
    val handoverState: HandoverState = HandoverState.NONE,
    val handoverCounterpartName: String? = null,
    val isJoinedByCurrentUser: Boolean = false
)
