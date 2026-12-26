package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ApexGoldPrimary
import com.example.ui.theme.ApexNavyPrimary
import com.example.ui.viewmodel.ApexTab

@Composable
fun ApexBottomNav(
    selectedTab: ApexTab,
    onTabSelected: (ApexTab) -> Unit,
    unreadMessagesCount: Int
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Tab 1: Feed
        NavigationBarItem(
            selected = selectedTab == ApexTab.FEED,
            onClick = { onTabSelected(ApexTab.FEED) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == ApexTab.FEED) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "Home Feed"
                )
            },
            label = {
                Text(
                    "Home",
                    fontSize = 11.sp,
                    fontWeight = if (selectedTab == ApexTab.FEED) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ApexNavyPrimary,
                selectedTextColor = ApexNavyPrimary,
                indicatorColor = ApexNavyPrimary.copy(alpha = 0.12f),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("nav_tab_feed")
        )

        // Tab 2: Network
        NavigationBarItem(
            selected = selectedTab == ApexTab.NETWORK,
            onClick = { onTabSelected(ApexTab.NETWORK) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == ApexTab.NETWORK) Icons.Filled.People else Icons.Outlined.People,
                    contentDescription = "Network"
                )
            },
            label = {
                Text(
                    "Network",
                    fontSize = 11.sp,
                    fontWeight = if (selectedTab == ApexTab.NETWORK) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ApexNavyPrimary,
                selectedTextColor = ApexNavyPrimary,
                indicatorColor = ApexNavyPrimary.copy(alpha = 0.12f),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("nav_tab_network")
        )

        // Tab 3: Jobs Board
        NavigationBarItem(
            selected = selectedTab == ApexTab.JOBS,
            onClick = { onTabSelected(ApexTab.JOBS) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == ApexTab.JOBS) Icons.Filled.Work else Icons.Outlined.Work,
                    contentDescription = "Jobs"
                )
            },
            label = {
                Text(
                    "Jobs",
                    fontSize = 11.sp,
                    fontWeight = if (selectedTab == ApexTab.JOBS) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ApexNavyPrimary,
                selectedTextColor = ApexNavyPrimary,
                indicatorColor = ApexNavyPrimary.copy(alpha = 0.12f),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("nav_tab_jobs")
        )

        // Tab 4: Messages
        NavigationBarItem(
            selected = selectedTab == ApexTab.MESSAGES,
            onClick = { onTabSelected(ApexTab.MESSAGES) },
            icon = {
                BadgedBox(
                    badge = {
                        if (unreadMessagesCount > 0) {
                            Badge(containerColor = Color(0xFFDC2626), contentColor = Color.White) {
                                Text(unreadMessagesCount.toString(), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (selectedTab == ApexTab.MESSAGES) Icons.Filled.Chat else Icons.Outlined.Chat,
                        contentDescription = "Messages"
                    )
                }
            },
            label = {
                Text(
                    "Messaging",
                    fontSize = 11.sp,
                    fontWeight = if (selectedTab == ApexTab.MESSAGES) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ApexNavyPrimary,
                selectedTextColor = ApexNavyPrimary,
                indicatorColor = ApexNavyPrimary.copy(alpha = 0.12f),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("nav_tab_messages")
        )

        // Tab 5: Profile & Privacy Center
        NavigationBarItem(
            selected = selectedTab == ApexTab.PROFILE_PRIVACY,
            onClick = { onTabSelected(ApexTab.PROFILE_PRIVACY) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == ApexTab.PROFILE_PRIVACY) Icons.Filled.Shield else Icons.Outlined.Shield,
                    contentDescription = "Profile & Privacy"
                )
            },
            label = {
                Text(
                    "Privacy",
                    fontSize = 11.sp,
                    fontWeight = if (selectedTab == ApexTab.PROFILE_PRIVACY) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ApexNavyPrimary,
                selectedTextColor = ApexNavyPrimary,
                indicatorColor = ApexNavyPrimary.copy(alpha = 0.12f),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("nav_tab_privacy")
        )

        // Tab 6: Enterprise APIs
        NavigationBarItem(
            selected = selectedTab == ApexTab.ENTERPRISE_APIS,
            onClick = { onTabSelected(ApexTab.ENTERPRISE_APIS) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == ApexTab.ENTERPRISE_APIS) Icons.Filled.CloudSync else Icons.Outlined.CloudSync,
                    contentDescription = "Enterprise APIs"
                )
            },
            label = {
                Text(
                    "APIs",
                    fontSize = 11.sp,
                    fontWeight = if (selectedTab == ApexTab.ENTERPRISE_APIS) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ApexNavyPrimary,
                selectedTextColor = ApexNavyPrimary,
                indicatorColor = ApexNavyPrimary.copy(alpha = 0.12f),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("nav_tab_apis")
        )
    }
}
