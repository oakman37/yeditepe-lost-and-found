package com.yeditepe.lostandfound.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.yeditepe.lostandfound.ui.theme.BrandBlue
import com.yeditepe.lostandfound.ui.theme.BrandBlueSoft
import com.yeditepe.lostandfound.ui.theme.SurfaceWhite
import com.yeditepe.lostandfound.ui.theme.TextPrimary

@Composable
fun BottomNavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    notificationCount: Int = 2
) {
    Surface(
        color = SurfaceWhite,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            // Home (Feed)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selectedTab == 0) BrandBlueSoft else Color.Transparent)
                    .clickable { onTabSelected(0) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Home,
                    contentDescription = "Home",
                    tint = if (selectedTab == 0) BrandBlue else TextPrimary
                )
            }

            // Center Add button
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BrandBlue)
                    .clickable { onTabSelected(1) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Post item",
                    tint = Color.White
                )
            }

            // Activity
            IconButton(onClick = { onTabSelected(2) }) {
                Icon(
                    imageVector = Icons.Outlined.Assignment,
                    contentDescription = "Activity",
                    tint = if (selectedTab == 2) BrandBlue else TextPrimary
                )
            }

            // Notifications with badge
            IconButton(onClick = { onTabSelected(3) }) {
                BadgedBox(
                    badge = {
                        if (notificationCount > 0) {
                            Badge { Text("$notificationCount") }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = if (selectedTab == 3) BrandBlue else TextPrimary
                    )
                }
            }

            // Profile
            IconButton(onClick = { onTabSelected(4) }) {
                Icon(
                    imageVector = Icons.Outlined.PersonOutline,
                    contentDescription = "Profile",
                    tint = if (selectedTab == 4) BrandBlue else TextPrimary
                )
            }
        }
    }
}
