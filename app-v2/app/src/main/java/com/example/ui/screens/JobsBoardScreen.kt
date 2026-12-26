package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.JobListingEntity
import com.example.ui.components.JobCard
import com.example.ui.theme.ApexGoldPrimary
import com.example.ui.theme.ApexNavyPrimary
import com.example.ui.theme.ApexVerifiedGreen

@Composable
fun JobsBoardScreen(
    jobs: List<JobListingEntity>,
    savedJobs: List<JobListingEntity>,
    appliedJobs: List<JobListingEntity>,
    searchQuery: String,
    selectedApiFilter: String,
    onApiFilterChange: (String) -> Unit,
    onSaveToggle: (jobId: String, currentSaved: Boolean) -> Unit,
    onEasyApply: (JobListingEntity) -> Unit,
    onJobClick: (JobListingEntity) -> Unit
) {
    var activeTab by remember { mutableStateOf("ALL") } // ALL, SAVED, APPLIED

    val filteredJobs = remember(jobs, searchQuery, selectedApiFilter, activeTab, savedJobs, appliedJobs) {
        val baseList = when (activeTab) {
            "SAVED" -> savedJobs
            "APPLIED" -> appliedJobs
            else -> jobs
        }
        baseList.filter { job ->
            val matchesQuery = searchQuery.isBlank() ||
                    job.title.contains(searchQuery, ignoreCase = true) ||
                    job.companyName.contains(searchQuery, ignoreCase = true) ||
                    job.description.contains(searchQuery, ignoreCase = true)

            val matchesApi = selectedApiFilter == "ALL" || job.sourceApi.contains(selectedApiFilter, ignoreCase = true)

            matchesQuery && matchesApi
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
    ) {
        // Enterprise Job Board Banner
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = ApexNavyPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Enterprise Job Board Portal",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.CloudSync,
                                    contentDescription = "API Direct Sync",
                                    tint = ApexGoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Real-time placements synced via Workday, Greenhouse & Lever APIs",
                                color = Color.LightGray,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sub Tabs: All Jobs, Saved Jobs, Applied Jobs Tracker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "ALL" to "All Executive Roles (${jobs.size})",
                            "SAVED" to "Saved (${savedJobs.size})",
                            "APPLIED" to "Applied (${appliedJobs.size})"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = activeTab == key,
                                onClick = { activeTab = key },
                                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ApexGoldPrimary,
                                    selectedLabelColor = ApexNavyPrimary,
                                    containerColor = Color(0xFF1E293B),
                                    labelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // Enterprise API Provider Filter Chips
        item {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = "Filter by Enterprise Job Board API:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("ALL", "Workday", "Greenhouse", "Lever", "Taleo").forEach { apiName ->
                        FilterChip(
                            selected = selectedApiFilter == apiName,
                            onClick = { onApiFilterChange(apiName) },
                            label = { Text(apiName, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ApexNavyPrimary,
                                selectedLabelColor = ApexGoldPrimary
                            )
                        )
                    }
                }
            }
        }

        // Job Listings
        if (filteredJobs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.WorkOutline,
                            contentDescription = "No Jobs",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No executive placements match your search or filters.",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        } else {
            items(filteredJobs, key = { it.id }) { job ->
                JobCard(
                    job = job,
                    onSaveToggle = { onSaveToggle(job.id, job.isSaved) },
                    onEasyApply = { onEasyApply(job) },
                    onClick = { onJobClick(job) }
                )
            }
        }
    }
}
