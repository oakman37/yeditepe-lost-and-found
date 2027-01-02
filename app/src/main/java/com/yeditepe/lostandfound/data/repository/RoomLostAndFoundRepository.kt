package com.yeditepe.lostandfound.data.repository

import com.yeditepe.lostandfound.data.SampleData
import com.yeditepe.lostandfound.data.local.ForumCommentEntity
import com.yeditepe.lostandfound.data.local.ItemDao
import com.yeditepe.lostandfound.data.local.ItemEntity
import com.yeditepe.lostandfound.data.local.ItemWithComments
import com.yeditepe.lostandfound.model.Category
import com.yeditepe.lostandfound.model.ForumComment
import com.yeditepe.lostandfound.model.HandoverState
import com.yeditepe.lostandfound.model.Item
import com.yeditepe.lostandfound.model.ItemStatus
import com.yeditepe.lostandfound.model.Location
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [LostAndFoundRepository].
 */
class RoomLostAndFoundRepository(
    private val itemDao: ItemDao
) : LostAndFoundRepository {

    private val seedMutex = Mutex()

    override val categories: List<Category> = SampleData.categories
    override val locations: List<Location> = SampleData.locations

    override fun observeAllItems(): Flow<List<Item>> {
        return itemDao.observeAllItemsWithComments().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeItemById(itemId: String): Flow<Item?> {
        return itemDao.observeItemWithComments(itemId).map { it?.toDomain() }
    }

    override fun observeMyActivityItems(): Flow<List<Item>> {
        return itemDao.observeMyActivityItems().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            seedMutex.withLock {
                if (itemDao.getItemCount() == 0) {
                    val itemEntities = SampleData.items.map { it.toEntity() }
                    val commentEntities = SampleData.items.flatMap { item ->
                        item.comments.mapIndexed { index, comment ->
                            comment.toEntity(
                                itemId = item.id,
                                createdAtEpochMs = item.createdAtEpochMs + (index + 1) * 60_000L
                            )
                        }
                    }
                    itemDao.insertItems(itemEntities)
                    if (commentEntities.isNotEmpty()) {
                        itemDao.insertComments(commentEntities)
                    }
                }
            }
        }
    }

    override suspend fun insertItem(item: Item) {
        withContext(Dispatchers.IO) {
            itemDao.insertItem(item.toEntity())
            if (item.comments.isNotEmpty()) {
                val baseTime = item.createdAtEpochMs.takeIf { it > 0L } ?: System.currentTimeMillis()
                itemDao.insertComments(
                    item.comments.mapIndexed { idx, comment ->
                        comment.toEntity(item.id, baseTime + (idx + 1) * 1_000L)
                    }
                )
            }
        }
    }

    override suspend fun addForumComment(
        itemId: String,
        message: String,
        authorName: String,
        authorInitials: String
    ) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return

        withContext(Dispatchers.IO) {
            val currentItem = itemDao.observeItemWithComments(itemId).firstOrNull()?.item
            val isOwner = currentItem?.isCurrentUserOwner == true
            val commentEntity = ForumCommentEntity(
                id = "c_${System.currentTimeMillis()}",
                itemId = itemId,
                authorName = authorName,
                authorInitials = authorInitials,
                isOwnerBadge = isOwner,
                timeAgo = "Just now",
                message = trimmed,
                createdAtEpochMs = System.currentTimeMillis()
            )
            itemDao.addCommentAndSync(commentEntity)
        }
    }

    override suspend fun markAsHandedOver(itemId: String, counterpartName: String?) {
        withContext(Dispatchers.IO) {
            val existing = itemDao.observeItemWithComments(itemId).firstOrNull()?.item
            val resolvedCounterpart = counterpartName ?: existing?.handoverCounterpartName
            itemDao.updateHandoverState(
                itemId = itemId,
                status = existing?.status ?: ItemStatus.FOUND.name,
                handoverState = HandoverState.FINDER_CONFIRMED.name,
                counterpartName = resolvedCounterpart
            )
        }
    }

    override suspend fun confirmReceived(itemId: String) {
        withContext(Dispatchers.IO) {
            val existing = itemDao.observeItemWithComments(itemId).firstOrNull()?.item
            itemDao.updateHandoverState(
                itemId = itemId,
                status = ItemStatus.DELIVERED.name,
                handoverState = HandoverState.COMPLETED.name,
                counterpartName = existing?.handoverCounterpartName
            )
        }
    }

    override suspend fun updateItemStatus(
        itemId: String,
        status: ItemStatus,
        handoverState: HandoverState,
        counterpartName: String?
    ) {
        withContext(Dispatchers.IO) {
            itemDao.updateHandoverState(
                itemId = itemId,
                status = status.name,
                handoverState = handoverState.name,
                counterpartName = counterpartName
            )
        }
    }

    companion object {
        private const val URL_DELIMITER = "\n"

        internal fun ItemWithComments.toDomain(): Item {
            val entity = item
            val parsedStatus = runCatching { ItemStatus.valueOf(entity.status) }
                .getOrDefault(ItemStatus.FOUND)
            val parsedHandover = runCatching { HandoverState.valueOf(entity.handoverState) }
                .getOrDefault(HandoverState.NONE)
            val parsedUrls = entity.imageUrlsSerialized
                .split(URL_DELIMITER)
                .filter { it.isNotBlank() }
            val domainComments = comments
                .sortedBy { it.createdAtEpochMs }
                .map { it.toDomain() }

            return Item(
                id = entity.id,
                title = entity.title,
                description = entity.description,
                status = parsedStatus,
                category = Category(id = entity.categoryId, name = entity.categoryName),
                location = Location(id = entity.locationId, name = entity.locationName),
                imageUrls = parsedUrls,
                imageResId = entity.imageResId,
                ownerName = entity.ownerName,
                ownerInitials = entity.ownerInitials,
                isCurrentUserOwner = entity.isCurrentUserOwner,
                postedAgo = entity.postedAgo,
                replyCount = maxOf(entity.replyCount, domainComments.size),
                comments = domainComments,
                createdAtEpochMs = entity.createdAtEpochMs,
                ownerEmail = entity.ownerEmail,
                ownerPhone = entity.ownerPhone,
                handoverState = parsedHandover,
                handoverCounterpartName = entity.handoverCounterpartName,
                isJoinedByCurrentUser = entity.isJoinedByCurrentUser
            )
        }

        internal fun Item.toEntity(): ItemEntity {
            return ItemEntity(
                id = id,
                title = title,
                description = description,
                status = status.name,
                categoryId = category.id,
                categoryName = category.name,
                locationId = location.id,
                locationName = location.name,
                imageUrlsSerialized = imageUrls.joinToString(URL_DELIMITER),
                imageResId = imageResId,
                ownerName = ownerName,
                ownerInitials = ownerInitials,
                ownerEmail = ownerEmail,
                ownerPhone = ownerPhone,
                isCurrentUserOwner = isCurrentUserOwner,
                postedAgo = postedAgo,
                replyCount = maxOf(replyCount, comments.size),
                createdAtEpochMs = createdAtEpochMs,
                handoverState = handoverState.name,
                handoverCounterpartName = handoverCounterpartName,
                isJoinedByCurrentUser = isJoinedByCurrentUser
            )
        }

        internal fun ForumCommentEntity.toDomain(): ForumComment {
            return ForumComment(
                id = id,
                authorName = authorName,
                authorInitials = authorInitials,
                isOwnerBadge = isOwnerBadge,
                timeAgo = timeAgo,
                message = message
            )
        }

        internal fun ForumComment.toEntity(
            itemId: String,
            createdAtEpochMs: Long
        ): ForumCommentEntity {
            return ForumCommentEntity(
                id = id,
                itemId = itemId,
                authorName = authorName,
                authorInitials = authorInitials,
                isOwnerBadge = isOwnerBadge,
                timeAgo = timeAgo,
                message = message,
                createdAtEpochMs = createdAtEpochMs
            )
        }
    }
}
