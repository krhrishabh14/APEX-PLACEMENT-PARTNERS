package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.UserProfileEntity
import com.example.ui.theme.ApexGoldPrimary
import com.example.ui.theme.ApexNavyPrimary
import com.example.ui.theme.ApexVerifiedGreen

@Composable
fun ProfilePrivacyScreen(
    profile: UserProfileEntity?,
    onUpdateStealthMode: (Boolean) -> Unit,
    onUpdatePlacementStatus: (String) -> Unit,
    onUpdateProfileVisibility: (String) -> Unit,
    onUpdateEnterpriseApiSync: (Boolean) -> Unit,
    onOpenAuthFlowModal: () -> Unit,
    onSignOut: () -> Unit
) {
    val currentProfile = profile ?: UserProfileEntity()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
    ) {
        // Executive Profile Banner & Avatar Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .testTag("profile_card_header")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header Cover Navy/Gold Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .background(ApexNavyPrimary)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ApexGoldPrimary
                            ) {
                                Text(
                                    text = "VERIFIED EXECUTIVE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ApexNavyPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Avatar & Details
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(ApexGoldPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentProfile.fullName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.joinToString(""),
                                    color = ApexNavyPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(ApexVerifiedGreen)
                                        .align(Alignment.BottomEnd)
                                )
                            }

                            Button(
                                onClick = onOpenAuthFlowModal,
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ApexNavyPrimary,
                                    contentColor = ApexGoldPrimary
                                ),
                                modifier = Modifier.testTag("profile_edit_identity_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit Identity", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = currentProfile.fullName,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "${currentProfile.title} • ${currentProfile.company}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ApexNavyPrimary
                        )

                        Text(
                            text = currentProfile.location,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = currentProfile.bio,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Analytics Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${currentProfile.connectionsCount}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ApexNavyPrimary
                                )
                                Text("Connections", fontSize = 11.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${currentProfile.profileViews}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ApexNavyPrimary
                                )
                                Text("Profile Views", fontSize = 11.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${currentProfile.searchAppearances}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ApexNavyPrimary
                                )
                                Text("Search Appearances", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        // Section Title: Robust Privacy & Confidentiality Center
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = "Privacy Center",
                    tint = ApexNavyPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Privacy & Confidentiality Center",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Stealth Mode for Passive Job Seekers Toggle Card
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "🛡️ Stealth Mode for Passive Seekers",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Hides your current employer (${currentProfile.company}) and internal team from seeing your profile updates or activity.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Switch(
                        checked = currentProfile.isStealthModeEnabled,
                        onCheckedChange = onUpdateStealthMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ApexNavyPrimary,
                            checkedTrackColor = ApexGoldPrimary
                        ),
                        modifier = Modifier.testTag("privacy_stealth_switch")
                    )
                }
            }
        }

        // Placement Status Picker Card
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Executive Placement Status",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Controls how executive recruiters view your availability.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "OPEN_CONFIDENTIAL" to "Open (Confidential)",
                            "ACTIVELY_APPLYING" to "Actively Applying",
                            "NOT_LOOKING" to "Not Looking"
                        ).forEach { (statusKey, label) ->
                            FilterChip(
                                selected = currentProfile.placementStatus == statusKey,
                                onClick = { onUpdatePlacementStatus(statusKey) },
                                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ApexNavyPrimary,
                                    selectedLabelColor = ApexGoldPrimary
                                )
                            )
                        }
                    }
                }
            }
        }

        // Profile Visibility Selector Card
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Profile Visibility Tier",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Specify who can view your full work history and contact credentials.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "RECRUITERS_ONLY" to "Verified Recruiters Only",
                            "NETWORK_ONLY" to "Connections Only",
                            "PUBLIC" to "Public Network"
                        ).forEach { (visKey, label) ->
                            FilterChip(
                                selected = currentProfile.profileVisibility == visKey,
                                onClick = { onUpdateProfileVisibility(visKey) },
                                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ApexNavyPrimary,
                                    selectedLabelColor = ApexGoldPrimary
                                )
                            )
                        }
                    }
                }
            }
        }

        // Enterprise Job Board Sync Permission Card
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enterprise Job Board API Sync",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Allows Workday, Greenhouse & Lever gateways to verify credentials automatically.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Switch(
                        checked = currentProfile.allowEnterpriseApiSync,
                        onCheckedChange = onUpdateEnterpriseApiSync,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ApexNavyPrimary,
                            checkedTrackColor = ApexGoldPrimary
                        )
                    )
                }
            }
        }

        // Session Actions (Sign Out)
        item {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("profile_sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Logout,
                    contentDescription = "Sign Out",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out of Apex Session", fontWeight = FontWeight.Bold)
            }
        }
    }
}
