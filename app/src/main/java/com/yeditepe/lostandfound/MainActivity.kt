package com.yeditepe.lostandfound.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yeditepe.lostandfound.LostAndFoundApplication
import com.yeditepe.lostandfound.data.AppContainer
import com.yeditepe.lostandfound.ui.activity.MyActivityScreen
import com.yeditepe.lostandfound.ui.activity.MyActivityViewModel
import com.yeditepe.lostandfound.ui.detail.ItemDetailScreen
import com.yeditepe.lostandfound.ui.detail.ItemDetailViewModel
import com.yeditepe.lostandfound.ui.feed.FeedScreen
import com.yeditepe.lostandfound.ui.feed.FeedViewModel
import com.yeditepe.lostandfound.ui.settings.NotificationPreferencesScreen
import com.yeditepe.lostandfound.ui.settings.SettingsScreen
import com.yeditepe.lostandfound.ui.settings.SettingsViewModel
import com.yeditepe.lostandfound.ui.theme.YeditepeLostFoundTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as LostAndFoundApplication).container
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.provideFactory(container.userPreferencesRepository)
            )
            val userPreferences by settingsViewModel.preferences.collectAsState()

            YeditepeLostFoundTheme(themeMode = userPreferences.themeMode) {
                LostAndFoundAppRoot(
                    container = container,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}

private enum class SettingsRoute {
    NONE,
    SETTINGS,
    NOTIFICATION_PREFERENCES
}

@Composable
fun LostAndFoundAppRoot(
    container: AppContainer,
    settingsViewModel: SettingsViewModel
) {
    val feedViewModel: FeedViewModel = viewModel(
        factory = FeedViewModel.provideFactory(container.lostAndFoundRepository)
    )
    val activityViewModel: MyActivityViewModel = viewModel(
        factory = MyActivityViewModel.provideFactory(container.lostAndFoundRepository)
    )

    val feedUiState by feedViewModel.uiState.collectAsState()
    val activityUiState by activityViewModel.uiState.collectAsState()
    val userPreferences by settingsViewModel.preferences.collectAsState()

    var settingsRoute by rememberSaveable { mutableStateOf(SettingsRoute.NONE) }

    when (settingsRoute) {
        SettingsRoute.NOTIFICATION_PREFERENCES -> {
            NotificationPreferencesScreen(
                preferences = userPreferences,
                onBack = { settingsRoute = SettingsRoute.SETTINGS },
                onToggleNewReplies = settingsViewModel::setNotifyNewReplies,
                onToggleAppAnnouncements = settingsViewModel::setNotifyAppAnnouncements
            )
            return
        }
        SettingsRoute.SETTINGS -> {
            SettingsScreen(
                preferences = userPreferences,
                onBack = { settingsRoute = SettingsRoute.NONE },
                onSelectThemeMode = settingsViewModel::selectThemeMode,
                onOpenNotificationPreferences = {
                    settingsRoute = SettingsRoute.NOTIFICATION_PREFERENCES
                }
            )
            return
        }
        SettingsRoute.NONE -> Unit
    }

    val selectedItemId = feedUiState.selectedItemId
    if (selectedItemId != null) {
        val detailViewModel: ItemDetailViewModel = viewModel(
            key = "item_detail_$selectedItemId",
            factory = ItemDetailViewModel.provideFactory(
                itemId = selectedItemId,
                repository = container.lostAndFoundRepository
            )
        )
        val detailUiState by detailViewModel.uiState.collectAsState()

        ItemDetailScreen(
            uiState = detailUiState,
            onBack = { feedViewModel.closeItemDetail() },
            onSendComment = detailViewModel::sendComment,
            onRequestHandoverAction = detailViewModel::requestHandoverAction,
            onDismissHandoverDialog = detailViewModel::dismissHandoverDialog,
            onConfirmHandoverAction = detailViewModel::confirmHandoverAction,
            onContactUnavailable = detailViewModel::showFeedback,
            onConsumeSnackbar = detailViewModel::consumeSnackbarMessage
        )
        return
    }

    MainScaffold(
        onOpenDetail = { itemId -> feedViewModel.openItemDetail(itemId) },
        onOpenSettings = { settingsRoute = SettingsRoute.SETTINGS },
        feedContent = { openDetail ->
            FeedScreen(
                uiState = feedUiState,
                onSearchQueryChange = feedViewModel::onSearchQueryChange,
                onOpenFilterSheet = { feedViewModel.setFilterSheetOpen(true) },
                onDismissFilterSheet = { feedViewModel.setFilterSheetOpen(false) },
                onSelectCategory = feedViewModel::selectCategory,
                onSelectLocation = feedViewModel::selectLocation,
                onSelectStatus = feedViewModel::selectStatus,
                onClearFilters = feedViewModel::clearFilters,
                onToggleSort = feedViewModel::toggleSort,
                onItemClick = { item -> openDetail(item.id) },
                onTabSelected = { /* Tab switching is managed by MainScaffold */ }
            )
        },
        activityContent = { openDetail ->
            MyActivityScreen(
                uiState = activityUiState,
                onOpenItemDetail = openDetail,
                onRequestMarkHandedOver = activityViewModel::requestMarkHandedOver,
                onRequestConfirmReceived = activityViewModel::requestConfirmReceived,
                onDismissHandoverDialog = activityViewModel::dismissDialog,
                onConfirmHandover = activityViewModel::confirmHandover,
                onConsumeSnackbar = activityViewModel::consumeSnackbarMessage
            )
        }
    )
}

enum class AppTab(val route: String, val label: String) {
    HOME("home", "Home"),
    CREATE("create", "Post Item"),
    ACTIVITY("activity", "My Activity"),
    NOTIFICATIONS("notifications", "Notifications"),
    PROFILE("profile", "Profile")
}

@Composable
fun MainScaffold(
    feedContent: @Composable (onOpenDetail: (String) -> Unit) -> Unit,
    activityContent: @Composable (onOpenDetail: (String) -> Unit) -> Unit,
    onOpenDetail: (String) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    unreadNotifications: Int = 2
) {
    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = colorScheme.surface) {
                AppTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = tab },
                        icon = {
                            if (tab == AppTab.CREATE) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 48.dp, height = 38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = tab.label,
                                        tint = colorScheme.onPrimary
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) colorScheme.primaryContainer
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
                                        AppTab.CREATE -> Unit
                                    }
                                }
                            }
                        },
                        label = null,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colorScheme.primary,
                            unselectedIconColor = colorScheme.onSurface,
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
                AppTab.CREATE -> ModulePlaceholder(
                    title = "Report Found Item",
                    owner = "Developer 2",
                    note = "Camera/Gallery picker, Category, Building, Description, and form validation will be connected here via LostAndFoundRepository.insertItem()."
                )
                AppTab.ACTIVITY -> activityContent(onOpenDetail)
                AppTab.NOTIFICATIONS -> ModulePlaceholder(
                    title = "Notifications",
                    owner = "Developer 1",
                    note = "Reply and announcement alerts plus 'Mark all as read' will be connected here."
                )
                AppTab.PROFILE -> ProfilePlaceholderWithSettings(
                    onOpenSettings = onOpenSettings
                )
            }
        }
    }
}

@Composable
private fun ProfilePlaceholderWithSettings(
    onOpenSettings: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colorScheme.primaryContainer
        ) {
            Text(
                text = "Developer 1",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Profile",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Profile info (@std.yeditepe.edu.tr), Edit Profile, and Change Password screens will be connected here by Developer 1.",
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onOpenSettings,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Open Settings (Dev 4)",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ModulePlaceholder(
    title: String,
    owner: String,
    note: String
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colorScheme.primaryContainer
        ) {
            Text(
                text = owner,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = note,
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
