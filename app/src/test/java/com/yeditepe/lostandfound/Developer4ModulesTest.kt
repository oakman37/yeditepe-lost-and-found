package com.yeditepe.lostandfound

import com.yeditepe.lostandfound.data.SampleData
import com.yeditepe.lostandfound.data.local.ItemWithComments
import com.yeditepe.lostandfound.data.repository.LostAndFoundRepository
import com.yeditepe.lostandfound.data.repository.RoomLostAndFoundRepository.Companion.toDomain
import com.yeditepe.lostandfound.data.repository.RoomLostAndFoundRepository.Companion.toEntity
import com.yeditepe.lostandfound.data.repository.ThemeMode
import com.yeditepe.lostandfound.data.repository.UserPreferences
import com.yeditepe.lostandfound.data.repository.UserPreferencesRepository
import com.yeditepe.lostandfound.model.Category
import com.yeditepe.lostandfound.model.ForumComment
import com.yeditepe.lostandfound.model.HandoverState
import com.yeditepe.lostandfound.model.Item
import com.yeditepe.lostandfound.model.ItemStatus
import com.yeditepe.lostandfound.model.Location
import com.yeditepe.lostandfound.ui.activity.ActivityRole
import com.yeditepe.lostandfound.ui.activity.ActivityStatus
import com.yeditepe.lostandfound.ui.activity.MyActivityViewModel
import com.yeditepe.lostandfound.ui.activity.MyActivityViewModel.Companion.toActivityEntry
import com.yeditepe.lostandfound.ui.components.HandoverActionType
import com.yeditepe.lostandfound.ui.detail.ItemDetailViewModel
import com.yeditepe.lostandfound.ui.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class Developer4ModulesTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun entityDomainMapping_roundTripsItemAndComments() {
        val source = SampleData.items.first().copy(
            imageUrls = listOf("https://example.com/1.jpg", "https://example.com/2.jpg"),
            handoverState = HandoverState.FINDER_CONFIRMED,
            handoverCounterpartName = "Deniz"
        )
        val entity = source.toEntity()
        val commentEntities = source.comments.mapIndexed { idx, comment ->
            comment.toEntity(itemId = source.id, createdAtEpochMs = 1000L + idx)
        }

        val mapped = ItemWithComments(entity, commentEntities).toDomain()

        assertEquals(source.id, mapped.id)
        assertEquals(source.title, mapped.title)
        assertEquals(source.ownerEmail, mapped.ownerEmail)
        assertEquals(source.ownerPhone, mapped.ownerPhone)
        assertEquals(source.imageUrls, mapped.imageUrls)
        assertEquals(HandoverState.FINDER_CONFIRMED, mapped.handoverState)
        assertEquals("Deniz", mapped.handoverCounterpartName)
        assertEquals(source.comments.size, mapped.comments.size)
        assertEquals(source.comments.first().message, mapped.comments.first().message)
    }

    @Test
    fun itemDetailViewModel_sendCommentPersistsAndIgnoresBlankInput() = runTest {
        val repo = FakeLostAndFoundRepository(SampleData.items)
        val viewModel = ItemDetailViewModel(itemId = "item_1", repository = repo)
        val collectJob = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val initialCount = viewModel.uiState.value.item!!.comments.size

        viewModel.sendComment("   ")
        advanceUntilIdle()
        assertEquals(initialCount, viewModel.uiState.value.item!!.comments.size)

        viewModel.sendComment("Are the ear cushions leather?")
        advanceUntilIdle()

        val updated = viewModel.uiState.value.item!!
        assertEquals(initialCount + 1, updated.comments.size)
        assertEquals("Are the ear cushions leather?", updated.comments.last().message)
        assertTrue(updated.isJoinedByCurrentUser)
        assertEquals("Message posted to forum", viewModel.uiState.value.snackbarMessage)

        collectJob.cancel()
    }

    @Test
    fun itemDetailViewModel_confirmReceivedMarksItemDelivered() = runTest {
        val repo = FakeLostAndFoundRepository(SampleData.items)
        val viewModel = ItemDetailViewModel(itemId = "item_4", repository = repo)
        val collectJob = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        viewModel.requestHandoverAction(HandoverActionType.CONFIRM_RECEIVED)
        advanceUntilIdle()
        assertEquals(HandoverActionType.CONFIRM_RECEIVED, viewModel.uiState.value.pendingHandoverAction)

        viewModel.confirmHandoverAction(counterpartName = null)
        advanceUntilIdle()

        val updated = viewModel.uiState.value.item!!
        assertEquals(ItemStatus.DELIVERED, updated.status)
        assertEquals(HandoverState.COMPLETED, updated.handoverState)
        assertEquals("Handover completed", viewModel.uiState.value.snackbarMessage)

        collectJob.cancel()
    }

    @Test
    fun myActivityViewModel_markAsHandedOverUpdatesEntryStatus() = runTest {
        val repo = FakeLostAndFoundRepository(SampleData.items)
        val viewModel = MyActivityViewModel(repository = repo)
        val collectJob = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val backpackEntry = viewModel.uiState.value.entries.firstOrNull { it.id == "item_7" }
        assertNotNull(backpackEntry)
        assertEquals(ActivityRole.YOUR_POST, backpackEntry!!.role)
        assertEquals(ActivityStatus.DISCUSSION_ONGOING, backpackEntry.status)

        viewModel.requestMarkHandedOver(backpackEntry)
        advanceUntilIdle()
        viewModel.confirmHandover(counterpartName = "Kerem")
        advanceUntilIdle()

        val updatedEntry = viewModel.uiState.value.entries.first { it.id == "item_7" }
        assertEquals(ActivityStatus.APPROVAL_SAVED, updatedEntry.status)
        assertEquals("Waiting for Kerem's confirmation", updatedEntry.subtitle)
        assertEquals("Approval saved", viewModel.uiState.value.snackbarMessage)

        collectJob.cancel()
    }

    @Test
    fun settingsViewModel_persistsThemeAndNotificationToggles() = runTest {
        val prefsRepo = FakeUserPreferencesRepository()
        val viewModel = SettingsViewModel(prefsRepo)
        val collectJob = backgroundScope.launch { viewModel.preferences.collect {} }
        advanceUntilIdle()

        assertEquals(ThemeMode.SYSTEM, viewModel.preferences.value.themeMode)
        assertTrue(viewModel.preferences.value.notifyNewReplies)
        assertTrue(viewModel.preferences.value.notifyAppAnnouncements)

        viewModel.selectThemeMode(ThemeMode.DARK)
        viewModel.setNotifyNewReplies(false)
        viewModel.setNotifyAppAnnouncements(false)
        advanceUntilIdle()

        val updated = prefsRepo.userPreferences.first()
        assertEquals(ThemeMode.DARK, updated.themeMode)
        assertFalse(updated.notifyNewReplies)
        assertFalse(updated.notifyAppAnnouncements)

        collectJob.cancel()
    }

    @Test
    fun toActivityEntry_mapsAwaitingReplyWhenNoComments() {
        val item = SampleData.items.first().copy(
            isCurrentUserOwner = true,
            replyCount = 0,
            comments = emptyList(),
            handoverState = HandoverState.NONE,
            status = ItemStatus.FOUND
        )
        val entry = item.toActivityEntry()
        assertEquals(ActivityStatus.AWAITING_REPLY, entry.status)
        assertEquals(ActivityRole.YOUR_POST, entry.role)
    }

    private class FakeLostAndFoundRepository(initialItems: List<Item>) : LostAndFoundRepository {
        private val itemsFlow = MutableStateFlow(initialItems)

        override val categories: List<Category> = SampleData.categories
        override val locations: List<Location> = SampleData.locations

        override fun observeAllItems(): Flow<List<Item>> = itemsFlow

        override fun observeItemById(itemId: String): Flow<Item?> =
            itemsFlow.map { list -> list.firstOrNull { it.id == itemId } }

        override fun observeMyActivityItems(): Flow<List<Item>> =
            itemsFlow.map { list -> list.filter { it.isCurrentUserOwner || it.isJoinedByCurrentUser } }

        override suspend fun ensureSeeded() = Unit

        override suspend fun insertItem(item: Item) {
            itemsFlow.value = listOf(item) + itemsFlow.value
        }

        override suspend fun addForumComment(
            itemId: String,
            message: String,
            authorName: String,
            authorInitials: String
        ) {
            val trimmed = message.trim()
            if (trimmed.isEmpty()) return
            itemsFlow.value = itemsFlow.value.map { item ->
                if (item.id == itemId) {
                    val nextComments = item.comments + ForumComment(
                        id = "c_${item.comments.size + 100}",
                        authorName = authorName,
                        authorInitials = authorInitials,
                        isOwnerBadge = item.isCurrentUserOwner,
                        timeAgo = "Just now",
                        message = trimmed
                    )
                    item.copy(
                        comments = nextComments,
                        replyCount = nextComments.size,
                        isJoinedByCurrentUser = if (item.isCurrentUserOwner) item.isJoinedByCurrentUser else true
                    )
                } else {
                    item
                }
            }
        }

        override suspend fun markAsHandedOver(itemId: String, counterpartName: String?) {
            itemsFlow.value = itemsFlow.value.map { item ->
                if (item.id == itemId) {
                    item.copy(
                        handoverState = HandoverState.FINDER_CONFIRMED,
                        handoverCounterpartName = counterpartName ?: item.handoverCounterpartName
                    )
                } else {
                    item
                }
            }
        }

        override suspend fun confirmReceived(itemId: String) {
            itemsFlow.value = itemsFlow.value.map { item ->
                if (item.id == itemId) {
                    item.copy(
                        status = ItemStatus.DELIVERED,
                        handoverState = HandoverState.COMPLETED
                    )
                } else {
                    item
                }
            }
        }

        override suspend fun updateItemStatus(
            itemId: String,
            status: ItemStatus,
            handoverState: HandoverState,
            counterpartName: String?
        ) {
            itemsFlow.value = itemsFlow.value.map { item ->
                if (item.id == itemId) {
                    item.copy(
                        status = status,
                        handoverState = handoverState,
                        handoverCounterpartName = counterpartName
                    )
                } else {
                    item
                }
            }
        }
    }

    private class FakeUserPreferencesRepository : UserPreferencesRepository {
        private val flow = MutableStateFlow(UserPreferences())
        override val userPreferences: Flow<UserPreferences> = flow

        override suspend fun setThemeMode(mode: ThemeMode) {
            flow.value = flow.value.copy(themeMode = mode)
        }

        override suspend fun setNotifyNewReplies(enabled: Boolean) {
            flow.value = flow.value.copy(notifyNewReplies = enabled)
        }

        override suspend fun setNotifyAppAnnouncements(enabled: Boolean) {
            flow.value = flow.value.copy(notifyAppAnnouncements = enabled)
        }
    }
}
