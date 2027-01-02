package com.yeditepe.lostandfound.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for items and forum discussions in the local Room database.
 */
@Dao
interface ItemDao {

    @Transaction
    @Query("SELECT * FROM items ORDER BY createdAtEpochMs DESC")
    fun observeAllItemsWithComments(): Flow<List<ItemWithComments>>

    @Transaction
    @Query("SELECT * FROM items WHERE id = :itemId LIMIT 1")
    fun observeItemWithComments(itemId: String): Flow<ItemWithComments?>

    @Transaction
    @Query(
        "SELECT * FROM items " +
            "WHERE isCurrentUserOwner = 1 OR isJoinedByCurrentUser = 1 " +
            "ORDER BY createdAtEpochMs DESC"
    )
    fun observeMyActivityItems(): Flow<List<ItemWithComments>>

    @Query("SELECT COUNT(*) FROM items")
    suspend fun getItemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<ItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: ForumCommentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<ForumCommentEntity>)

    @Query(
        "UPDATE items " +
            "SET replyCount = (SELECT COUNT(*) FROM forum_comments WHERE itemId = :itemId), " +
            "isJoinedByCurrentUser = CASE WHEN isCurrentUserOwner = 1 THEN isJoinedByCurrentUser ELSE 1 END " +
            "WHERE id = :itemId"
    )
    suspend fun syncReplyCountAndJoin(itemId: String)

    @Query(
        "UPDATE items " +
            "SET status = :status, handoverState = :handoverState, handoverCounterpartName = :counterpartName " +
            "WHERE id = :itemId"
    )
    suspend fun updateHandoverState(
        itemId: String,
        status: String,
        handoverState: String,
        counterpartName: String?
    )

    @Transaction
    suspend fun addCommentAndSync(comment: ForumCommentEntity) {
        insertComment(comment)
        syncReplyCountAndJoin(comment.itemId)
    }
}
