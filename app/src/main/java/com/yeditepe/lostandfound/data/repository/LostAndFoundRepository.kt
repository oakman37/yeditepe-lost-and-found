package com.yeditepe.lostandfound.data.repository

import com.yeditepe.lostandfound.model.Category
import com.yeditepe.lostandfound.model.HandoverState
import com.yeditepe.lostandfound.model.Item
import com.yeditepe.lostandfound.model.ItemStatus
import com.yeditepe.lostandfound.model.Location
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction over local Room storage (and any future remote API / Firestore source).
 * All ViewModels depend on this interface to keep the UI decoupled from persistence details.
 */
interface LostAndFoundRepository {
    val categories: List<Category>
    val locations: List<Location>

    fun observeAllItems(): Flow<List<Item>>
    fun observeItemById(itemId: String): Flow<Item?>
    fun observeMyActivityItems(): Flow<List<Item>>

    /** Populates initial sample records on first launch if the local database is empty. */
    suspend fun ensureSeeded()

    /** Ready for Developer 2's "Report Found Item" form to persist new listings. */
    suspend fun insertItem(item: Item)

    /** Appends a forum reply to an item and marks the item as joined in My Activity. */
    suspend fun addForumComment(
        itemId: String,
        message: String,
        authorName: String = "Zeynep A. (You)",
        authorInitials: String = "ZA"
    )

    /** Records that the finder handed over the item; awaits recipient confirmation. */
    suspend fun markAsHandedOver(itemId: String, counterpartName: String? = null)

    /** Records that the recipient received the item and resolves the listing as DELIVERED. */
    suspend fun confirmReceived(itemId: String)

    /** Generic status update helper for handover/resolution workflows. */
    suspend fun updateItemStatus(
        itemId: String,
        status: ItemStatus,
        handoverState: HandoverState,
        counterpartName: String? = null
    )
}
