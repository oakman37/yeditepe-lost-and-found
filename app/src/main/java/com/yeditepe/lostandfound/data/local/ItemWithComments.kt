package com.yeditepe.lostandfound.data.local

import androidx.room.Embedded
import androidx.room.Relation

/**
 * One-to-many Room relation pairing an [ItemEntity] with its [ForumCommentEntity] thread.
 */
data class ItemWithComments(
    @Embedded val item: ItemEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "itemId"
    )
    val comments: List<ForumCommentEntity>
)
