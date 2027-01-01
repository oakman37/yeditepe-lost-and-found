package com.yeditepe.lostandfound.ui.activity

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yeditepe.lostandfound.R
import com.yeditepe.lostandfound.ui.theme.BackgroundLight
import com.yeditepe.lostandfound.ui.theme.BorderGray
import com.yeditepe.lostandfound.ui.theme.BrandBlue
import com.yeditepe.lostandfound.ui.theme.SurfaceWhite
import com.yeditepe.lostandfound.ui.theme.TextPrimary
import com.yeditepe.lostandfound.ui.theme.TextSecondary
import kotlinx.coroutines.launch

enum class ActivityRole {
    YOUR_POST,
    JOINED
}

enum class ActivityStatus {
    AWAITING_REPLY,
    DISCUSSION_ONGOING,
    APPROVAL_SAVED,
    OTHER_PARTY_CONFIRMED,
    COMPLETED
}

data class ActivityEntry(
    val id: String,
    val title: String,
    val role: ActivityRole,
    val status: ActivityStatus,
    val subtitle: String,
    val thumbnailTint: Color = Color(0xFFE2E8F0),
    @DrawableRes val imageResId: Int? = null
)

@Composable
fun MyActivityScreen(
    onOpenItemDetail: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val items = remember {
        mutableStateListOf(
            ActivityEntry(
                id = "1",
                title = "Black laptop charger",
                role = ActivityRole.YOUR_POST,
                status = ActivityStatus.APPROVAL_SAVED,
                subtitle = "Waiting for Deniz's confirmation",
                thumbnailTint = Color(0xFFFEF08A),
                imageResId = R.drawable.item_charger
            ),
            ActivityEntry(
                id = "2",
                title = "Brown leather wallet",
                role = ActivityRole.JOINED,
                status = ActivityStatus.DISCUSSION_ONGOING,
                subtitle = "3 replies · 4h ago",
                thumbnailTint = Color(0xFFFDE68A),
                imageResId = R.drawable.item_wallet
            ),
            ActivityEntry(
                id = "3",
                title = "Red folding umbrella",
                role = ActivityRole.JOINED,
                status = ActivityStatus.OTHER_PARTY_CONFIRMED,
                subtitle = "Other party confirmed",
                thumbnailTint = Color(0xFFCBD5E1),
                imageResId = R.drawable.item_umbrella
            ),
            ActivityEntry(
                id = "4",
                title = "3-key keyring",
                role = ActivityRole.YOUR_POST,
                status = ActivityStatus.COMPLETED,
                subtitle = "Will be removed in 7 days",
                thumbnailTint = Color(0xFFE2E8F0),
                imageResId = R.drawable.item_keys
            )
        )
    }

    fun updateEntry(id: String, transform: (ActivityEntry) -> ActivityEntry, toastMessage: String) {
        val index = items.indexOfFirst { it.id == id }
        if (index != -1) {
            items[index] = transform(items[index])
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(toastMessage)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "My Activity",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Your posts and items you joined",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }

            items(items, key = { it.id }) { entry ->
                ActivityCard(
                    entry = entry,
                    onClick = { onOpenItemDetail(entry.id) },
                    onMarkHandedOver = {
                        updateEntry(
                            id = entry.id,
                            transform = {
                                it.copy(
                                    status = ActivityStatus.APPROVAL_SAVED,
                                    subtitle = "Waiting for the other party's confirmation"
                                )
                            },
                            toastMessage = "Approval saved"
                        )
                    },
                    onConfirmReceived = {
                        updateEntry(
                            id = entry.id,
                            transform = {
                                it.copy(
                                    status = ActivityStatus.COMPLETED,
                                    subtitle = "Will be removed in 7 days"
                                )
                            },
                            toastMessage = "Handover completed"
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun ActivityCard(
    entry: ActivityEntry,
    onClick: () -> Unit,
    onMarkHandedOver: () -> Unit,
    onConfirmReceived: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderGray.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val thumbModifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(10.dp))

                val resId = entry.imageResId
                if (resId != null) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = entry.title,
                        contentScale = ContentScale.Crop,
                        modifier = thumbModifier
                    )
                } else {
                    Box(
                        modifier = thumbModifier.background(entry.thumbnailTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = TextPrimary.copy(alpha = 0.7f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (entry.role == ActivityRole.YOUR_POST) "Your post" else "Joined",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val (statusIcon, statusLabel, statusColor) = when (entry.status) {
                ActivityStatus.AWAITING_REPLY -> Triple(
                    Icons.Outlined.Schedule,
                    "Awaiting reply",
                    TextPrimary
                )
                ActivityStatus.DISCUSSION_ONGOING -> Triple(
                    Icons.Outlined.ChatBubbleOutline,
                    "Discussion ongoing",
                    TextPrimary
                )
                ActivityStatus.APPROVAL_SAVED -> Triple(
                    Icons.Outlined.Schedule,
                    "Approval saved",
                    TextPrimary
                )
                ActivityStatus.OTHER_PARTY_CONFIRMED -> Triple(
                    Icons.Outlined.Group,
                    "Other party confirmed",
                    TextPrimary
                )
                ActivityStatus.COMPLETED -> Triple(
                    Icons.Outlined.CheckCircleOutline,
                    "Handed over",
                    Color(0xFF15803D)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = statusLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = statusColor
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = entry.subtitle,
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(start = 22.dp)
            )

            when (entry.status) {
                ActivityStatus.DISCUSSION_ONGOING -> {
                    if (entry.role == ActivityRole.YOUR_POST) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onMarkHandedOver,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderGray),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Mark as handed over",
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                ActivityStatus.OTHER_PARTY_CONFIRMED -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onConfirmReceived,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Confirm received",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                else -> Unit
            }
        }
    }
}
