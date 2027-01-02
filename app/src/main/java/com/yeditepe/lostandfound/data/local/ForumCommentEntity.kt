package com.yeditepe.lostandfound.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room table storing forum messages linked to a specific [ItemEntity].
 */
@Entity(
    tableName = "forum_comments",
    foreignKeys = [
        ForeignKey(
            entity = ItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["itemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["itemId"])]
)
data class ForumCommentEntity(
    @PrimaryKey val id: String,
    val itemId: String,
    val authorName: String,
    val authorInitials: String,
    val isOwnerBadge: Boolean,
    val timeAgo: String,
    val message: String,
    val createdAtEpochMs: Long
)
