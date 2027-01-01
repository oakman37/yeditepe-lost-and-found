package com.yeditepe.lostandfound.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import com.yeditepe.lostandfound.model.ForumComment
import com.yeditepe.lostandfound.model.Item
import com.yeditepe.lostandfound.ui.activity.MyActivityScreen
import com.yeditepe.lostandfound.ui.feed.FeedScreen
import com.yeditepe.lostandfound.ui.feed.FeedViewModel
import com.yeditepe.lostandfound.ui.report.ReportFoundScreen
import com.yeditepe.lostandfound.ui.report.theme.ReportTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val feedViewModel: FeedViewModel = viewModel()
                LostAndFoundAppRoot(feedViewModel = feedViewModel)
            }
        }
    }
}

@Composable
fun LostAndFoundAppRoot(
    feedViewModel: FeedViewModel
) {
    val uiState by feedViewModel.uiState.collectAsState()
    val selectedItem = uiState.selectedItem

    if (selectedItem != null) {
        ItemDetailOverlay(
            item = selectedItem,
            onBack = { feedViewModel.closeItemDetail() },
            onAddComment = { commentText ->
                feedViewModel.addComment(selectedItem.id, commentText)
            }
        )
        return
    }

    MainScaffold(
        onOpenDetail = { itemId -> feedViewModel.openItemDetail(itemId) },
        // Developer 2: a new listing from the Report screen goes to the top of the feed
        onReportSubmitted = { newItem ->
            feedViewModel.replaceItems(listOf(newItem) + feedViewModel.uiState.value.items)
        },
        feedContent = { openDetail ->
            FeedScreen(
                uiState = uiState,
                onSearchQueryChange = feedViewModel::onSearchQueryChange,
                onOpenFilterSheet = { feedViewModel.setFilterSheetOpen(true) },
                onDismissFilterSheet = { feedViewModel.setFilterSheetOpen(false) },
                onSelectCategory = feedViewModel::selectCategory,
                onSelectLocation = feedViewModel::selectLocation,
                onSelectStatus = feedViewModel::selectStatus,
                onClearFilters = feedViewModel::clearFilters,
                onToggleSort = feedViewModel::toggleSort,
                onItemClick = { item -> openDetail(item.id) },
                onTabSelected = { /* Sekme değişimini MainScaffold yönetiyor */ }
            )
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ItemDetailOverlay(
    item: Item,
    onBack: () -> Unit,
    onAddComment: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var commentInput by remember(item.id) { mutableStateOf("") }
    val images = item.imageUrls
    val pageCount = if (item.imageResId != null) 1 else maxOf(images.size, 1)
    val pagerState = rememberPagerState(pageCount = { pageCount })
    val brandBlue = Color(0xFF2554E8)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding()
            .imePadding()
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                        .background(Color(0xFF1F2429))
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val resId = item.imageResId
                        val imageUrl = images.getOrNull(page)

                        when {
                            resId != null && page == 0 -> {
                                Image(
                                    painter = painterResource(id = resId),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            !imageUrl.isNullOrBlank() -> {
                                SubcomposeAsyncImage(
                                    model = imageUrl,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                    loading = {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Image,
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.6f),
                                                modifier = Modifier.size(48.dp)
                                            )
                                        }
                                    },
                                    error = {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Image,
                                                contentDescription = item.title,
                                                tint = Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.size(56.dp)
                                            )
                                        }
                                    }
                                )
                            }
                            else -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Image,
                                        contentDescription = item.title,
                                        tint = Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.size(56.dp)
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(start = 16.dp, top = 12.dp)
                            .size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF111827),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (resIdNullAndMultiple(item.imageResId, images.size)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp)
                        ) {
                            repeat(images.size) { idx ->
                                val active = pagerState.currentPage == idx
                                Box(
                                    modifier = Modifier
                                        .size(if (active) 8.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (active) Color.White
                                            else Color.White.copy(alpha = 0.45f)
                                        )
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xCC111827),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 14.dp, bottom = 12.dp)
                    ) {
                        Text(
                            text = "${(pagerState.currentPage + 1).coerceAtMost(pageCount)} / $pageCount",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF3F4F6),
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                        ) {
                            Text(
                                text = item.category.name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF374151),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF3F4F6),
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Apartment,
                                    contentDescription = null,
                                    tint = Color(0xFF4B5563),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = item.location.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF374151)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        ) {
                            Text(
                                text = item.ownerInitials.take(2).uppercase(),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${item.ownerName} · ${item.postedAgo}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4B5563)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF1F2937)
                    )
                }

                HorizontalDivider(thickness = 8.dp, color = Color(0xFFF3F4F6))
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Forum",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Text(
                            text = " · ${item.comments.size} yanıt",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B7280)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Sahibini netleştirin, buluşma yerinde anlaşın.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6B7280)
                    )
                }
            }

            items(item.comments, key = { it.id }) { comment ->
                ForumCommentRow(comment = comment, brandBlue = brandBlue)
            }
        }

        HorizontalDivider(color = Color(0xFFE5E7EB))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TextField(
                value = commentInput,
                onValueChange = { commentInput = it },
                placeholder = {
                    Text(
                        text = "Write to forum...",
                        color = Color(0xFF6B7280),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF3F4F6),
                    unfocusedContainerColor = Color(0xFFF3F4F6),
                    disabledContainerColor = Color(0xFFF3F4F6),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color(0xFF111827),
                    unfocusedTextColor = Color(0xFF111827)
                ),
                modifier = Modifier.weight(1f)
            )

            Surface(
                onClick = {
                    val trimmed = commentInput.trim()
                    if (trimmed.isNotEmpty()) {
                        onAddComment(trimmed)
                        commentInput = ""
                    }
                },
                shape = CircleShape,
                color = brandBlue,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun resIdNullAndMultiple(imageResId: Int?, urlCount: Int): Boolean =
    imageResId == null && urlCount > 1

@Composable
private fun ForumCommentRow(
    comment: ForumComment,
    brandBlue: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (comment.isOwnerBadge) Color(0xFF10B981) else Color(0xFF1F2937))
        ) {
            Text(
                text = comment.authorInitials.take(2).uppercase(),
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = comment.authorName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111827)
                )
                if (comment.isOwnerBadge) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = brandBlue.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "Bulan",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = brandBlue,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = comment.timeAgo,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF6B7280)
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = comment.message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF374151)
            )
        }
    }
}

enum class AppTab(val route: String, val label: String) {
    HOME("home", "Home"),
    CREATE("create", "Post Item"),
    ACTIVITY("activity", "My Activity"),
    NOTIFICATIONS("notifications", "Notifications"),
    PROFILE("profile", "Profile")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    feedContent: @Composable (onOpenDetail: (String) -> Unit) -> Unit,
    onOpenDetail: (String) -> Unit = {},
    onReportSubmitted: (Item) -> Unit = {},
    unreadNotifications: Int = 2
) {
    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                AppTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            Log.d("NAV_TEST", "Clicked tab: ${tab.name}")
                            currentTab = tab
                        },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) Color(0xFF2554E8).copy(alpha = 0.14f)
                                        else Color.Transparent
                                    )
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when (tab) {
                                    AppTab.HOME -> Icon(
                                        imageVector = Icons.Outlined.Home,
                                        contentDescription = tab.label
                                    )
                                    AppTab.CREATE -> Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = tab.label
                                    )
                                    AppTab.ACTIVITY -> Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Assignment,
                                        contentDescription = tab.label
                                    )
                                    AppTab.NOTIFICATIONS -> BadgedBox(
                                        badge = {
                                            if (unreadNotifications > 0) {
                                                Badge { Text(unreadNotifications.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Notifications,
                                            contentDescription = tab.label
                                        )
                                    }
                                    AppTab.PROFILE -> Icon(
                                        imageVector = Icons.Outlined.PersonOutline,
                                        contentDescription = tab.label
                                    )
                                }
                            }
                        },
                        label = null,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF2554E8),
                            unselectedIconColor = Color(0xFF1F2937),
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                AppTab.HOME -> feedContent(onOpenDetail)
                // Developer 2: Report Found Item (ui/report)
                AppTab.CREATE -> ReportTheme(darkTheme = false) {
                    ReportFoundScreen(
                        onSubmit = { newItem ->
                            onReportSubmitted(newItem)
                            currentTab = AppTab.HOME      // back to the feed after publishing
                        },
                        onBack = { currentTab = AppTab.HOME }
                    )
                }
                AppTab.ACTIVITY -> MyActivityScreen(
                    onOpenItemDetail = onOpenDetail
                )
                AppTab.NOTIFICATIONS -> ModulePlaceholder(
                    title = "Notifications",
                    owner = "Developer 1",
                    note = "Reply and announcement alerts plus 'Mark all as read' will be connected here."
                )
                AppTab.PROFILE -> ModulePlaceholder(
                    title = "Profile",
                    owner = "Developer 1",
                    note = "Edit profile (@std.yeditepe.edu.tr) and Change password screens will be connected here."
                )
            }
        }
    }
}

@Composable
private fun ModulePlaceholder(
    title: String,
    owner: String,
    note: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF2554E8).copy(alpha = 0.10f)
        ) {
            Text(
                text = owner,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF2554E8),
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = note,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF4B5563),
            textAlign = TextAlign.Center
        )
    }
}
