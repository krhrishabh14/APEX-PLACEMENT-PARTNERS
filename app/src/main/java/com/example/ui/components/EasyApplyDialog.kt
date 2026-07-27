package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.JobListingEntity
import com.example.ui.theme.ApexGoldPrimary
import com.example.ui.theme.ApexNavyPrimary
import com.example.ui.theme.ApexVerifiedGreen

@Composable
fun EasyApplyDialog(
    job: JobListingEntity,
    onDismiss: () -> Unit,
    onSubmitApplication: (jobId: String, note: String) -> Unit
) {
    var coverNote by remember { mutableStateOf("Interested in discussing this executive role confidentially. My Apex profile details, verified credentials, and Workday enterprise sync are attached.") }
    var shareSalaryExpectation by remember { mutableStateOf(true) }
    var enableStealthSubmission by remember { mutableStateOf(true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Easy Apply via Apex",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Filled.CloudSync,
                                contentDescription = "API Sync",
                                tint = ApexGoldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "${job.title} • ${job.companyName}",
                            fontSize = 13.sp,
                            color = ApexNavyPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // API Integration Banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ApexNavyPrimary.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Enterprise Sync",
                            tint = ApexNavyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Enterprise Job Board Handshake: ${job.sourceApi}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ApexNavyPrimary
                            )
                            Text(
                                text = "Your verified credentials will be transmitted securely.",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Confidentiality Toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Stealth Confidential Submission",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Prevents current employer domain from receiving notification.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Switch(
                        checked = enableStealthSubmission,
                        onCheckedChange = { enableStealthSubmission = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ApexNavyPrimary,
                            checkedTrackColor = ApexGoldPrimary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Note Input
                Text(
                    text = "Executive Candidate Note",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = coverNote,
                    onValueChange = { coverNote = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .testTag("easy_apply_note_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ApexGoldPrimary
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Submit Button
                Button(
                    onClick = { onSubmitApplication(job.id, coverNote) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ApexNavyPrimary,
                        contentColor = ApexGoldPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("easy_apply_submit_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Submit",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Submit Application via ${job.sourceApi}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
