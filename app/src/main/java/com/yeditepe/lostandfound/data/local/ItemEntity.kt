package com.yeditepe.lostandfound.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room table storing reported lost & found items along with handover workflow metadata.
 */
@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val status: String,
    val categoryId: String,
    val categoryName: String,
    val locationId: String,
    val locationName: String,
    val imageUrlsSerialized: String,
    val imageResId: Int?,
    val ownerName: String,
    val ownerInitials: String,
    val ownerEmail: String,
    val ownerPhone: String?,
    val isCurrentUserOwner: Boolean,
    val postedAgo: String,
    val replyCount: Int,
    val createdAtEpochMs: Long,
    val handoverState: String,
    val handoverCounterpartName: String?,
    val isJoinedByCurrentUser: Boolean
)
