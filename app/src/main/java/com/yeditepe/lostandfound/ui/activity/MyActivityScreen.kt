package com.yeditepe.lostandfound.ui.activity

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.yeditepe.lostandfound.ui.components.HandoverConfirmationDialog
import com.yeditepe.lostandfound.ui.theme.SuccessGreen

@Composable
fun MyActivityScreen(
    uiState: MyActivityUiState,
    onOpenItemDetail: (String) -> Unit,
    onRequestMarkHandedOver: (ActivityEntry) -> Unit,
    onRequestConfirmReceived: (ActivityEntry) -> Unit,
    onDismissHandoverDialog: () -> Unit,
    onConfirmHandover: (String?) -> Unit,
    onConsumeSnackbar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val colorScheme = MaterialTheme.colorScheme

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
            onConsumeSnackbar()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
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
                        color = colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Your posts and items you joined",
                        fontSize = 13.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            if (uiState.entries.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No activity yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Items you report or comment on will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(uiState.entries, key = { it.id }) { entry ->
                    ActivityCard(
                        entry = entry,
                        onClick = { onOpenItemDetail(entry.id) },
                        onMarkHandedOver = { onRequestMarkHandedOver(entry) },
                        onConfirmReceived = { onRequestConfirmReceived(entry) }
                    )
                }
            }
        }
    }

    val pending = uiState.pendingHandover
    if (pending != null) {
        HandoverConfirmationDialog(
            itemTitle = pending.itemTitle,
            actionType = pending.actionType,
            suggestedCounterpartName = pending.suggestedCounterpartName,
            onDismiss = onDismissHandoverDialog,
            onConfirm = onConfirmHandover
        )
    }
}

@Composable
private fun ActivityCard(
    entry: ActivityEntry,
    onClick: () -> Unit,
    onMarkHandedOver: () -> Unit,
    onConfirmReceived: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val thumbModifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))

                when {
                    entry.imageResId != null -> {
                        Image(
                            painter = painterResource(id = entry.imageResId),
                            contentDescription = entry.title,
                            contentScale = ContentScale.Crop,
                            modifier = thumbModifier
                        )
                    }
                    !entry.imageUrl.isNullOrBlank() -> {
                        AsyncImage(
                            model = entry.imageUrl,
                            contentDescription = entry.title,
                            contentScale = ContentScale.Crop,
                            modifier = thumbModifier
                        )
                    }
                    else -> {
                        Box(
                            modifier = thumbModifier.background(colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (entry.role == ActivityRole.YOUR_POST) "Your post" else "Joined",
                        fontSize = 13.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(10.dp))

            val (statusIcon, statusLabel, statusColor) = when (entry.status) {
                ActivityStatus.AWAITING_REPLY -> Triple(
                    Icons.Outlined.Schedule,
                    "Awaiting reply",
                    colorScheme.onSurface
                )
                ActivityStatus.DISCUSSION_ONGOING -> Triple(
                    Icons.Outlined.ChatBubbleOutline,
                    "Discussion ongoing",
                    colorScheme.onSurface
                )
                ActivityStatus.APPROVAL_SAVED -> Triple(
                    Icons.Outlined.Schedule,
                    "Approval saved",
                    colorScheme.onSurface
                )
                ActivityStatus.OTHER_PARTY_CONFIRMED -> Triple(
                    Icons.Outlined.Group,
                    "Other party confirmed",
                    colorScheme.onSurface
                )
                ActivityStatus.COMPLETED -> Triple(
                    Icons.Outlined.CheckCircleOutline,
                    "Handed over",
                    SuccessGreen
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = statusLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor
                )
            }

            if (entry.status != ActivityStatus.OTHER_PARTY_CONFIRMED) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.subtitle,
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 24.dp)
                )
            }

            when (entry.status) {
                ActivityStatus.DISCUSSION_ONGOING -> {
                    if (entry.role == ActivityRole.YOUR_POST) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onMarkHandedOver,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Mark as handed over",
                                color = colorScheme.onSurface,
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
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Confirm received",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                else -> Unit
            }
        }
    }
}
