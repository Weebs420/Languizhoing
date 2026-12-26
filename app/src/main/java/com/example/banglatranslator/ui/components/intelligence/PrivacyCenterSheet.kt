package com.example.banglatranslator.ui.components.intelligence

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.model.intelligence.EvidenceOrigin
import com.example.banglatranslator.ui.theme.BhashaShapes
import kotlinx.coroutines.launch

/**
 * Interactive Privacy Center sheet displaying real data boundaries, the five
 * distinct evidence types, AI/offline limitations, and working local reset controls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyCenterSheet(
    cloudSyncSignedIn: Boolean,
    pendingEventCount: Int,
    feedbackRecordCount: Int,
    onClearLocalMetadata: () -> Int,
    onResetOnboardingPreferences: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onDeleteCloudData: (suspend () -> Result<Int>)? = null,
    onExportMetadata: (() -> String)? = null
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var showClearConfirm by remember { mutableStateOf(false) }
    var showDeleteCloudConfirm by remember { mutableStateOf(false) }
    var isDeletingCloud by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier.testTag("privacy_center_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Privacy Center",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("privacy_center_close_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Privacy Center")
                }
            }

            // Data boundaries
            Surface(
                shape = BhashaShapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Data boundaries",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    PrivacyCenterLine(
                        label = "Analytics & events",
                        detail = "Coarse metadata only — never raw sentences, prompts, or voice."
                    )
                    PrivacyCenterLine(
                        label = "Cloud sync",
                        detail = if (cloudSyncSignedIn) {
                            "Signed in. Protected records remain strictly scoped to your account."
                        } else {
                            "Local-only right now. Nothing is synced to the cloud unless you sign in."
                        }
                    )
                    PrivacyCenterLine(
                        label = "Coach Assist",
                        detail = "Optional and off by default. Requires explicit consent before sharing summary counts."
                    )
                    PrivacyCenterLine(
                        label = "Cloud deletion",
                        detail = "Cloud records can only be deleted while signed in under your verified account."
                    )
                }
            }

            // Evidence taxonomy
            Surface(
                shape = BhashaShapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("privacy_center_evidence_types")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "How evidence is distinguished",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    EvidenceOrigin.entries.forEach { origin ->
                        Text(
                            text = "• ${origin.label}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "AI suggestions and saved preferences are never treated as independent mastery.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Offline & AI limitations
            Text(
                text = "Offline mode keeps local dictionary, saved vocabulary, and deterministic fallbacks available. Live AI explanations and speech services require an internet connection and may occasionally make mistakes.",
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            statusMessage?.let { msg ->
                Surface(
                    shape = BhashaShapes.medium,
                    color = if (statusIsError) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("privacy_center_status_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (statusIsError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (statusIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            color = if (statusIsError) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            Text(
                text = "Local device controls",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedButton(
                onClick = { showClearConfirm = true },
                shape = BhashaShapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("privacy_clear_local_btn")
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Clear pending events ($pendingEventCount) & feedback ($feedbackRecordCount)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = {
                    onResetOnboardingPreferences()
                    statusIsError = false
                    statusMessage = "Setup preferences reset to defaults on this device."
                },
                shape = BhashaShapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("privacy_reset_onboarding_btn")
            ) {
                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Reset learning goal & daily setup",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (onExportMetadata != null) {
                OutlinedButton(
                    onClick = {
                        val exportJson = onExportMetadata()
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Bhasha AI Learning Metadata Export")
                            putExtra(Intent.EXTRA_TEXT, exportJson)
                        }
                        try {
                            val chooser = Intent.createChooser(sendIntent, "Export learning metadata")
                            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(chooser)
                        } catch (_: ActivityNotFoundException) {
                            // No share target registered in this environment; summary still generated safely.
                        }
                        statusIsError = false
                        statusMessage = "Exported privacy-safe metadata summary."
                    },
                    shape = BhashaShapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("privacy_export_metadata_btn")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Export my learning metadata",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (cloudSyncSignedIn && onDeleteCloudData != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Text(
                    text = "Cloud account data",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedButton(
                    onClick = { showDeleteCloudConfirm = true },
                    enabled = !isDeletingCloud,
                    shape = BhashaShapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("privacy_delete_cloud_btn")
                ) {
                    if (isDeletingCloud) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Deleting cloud data…",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Delete my cloud data",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear local feedback & pending queue?") },
            text = {
                Text(
                    text = "This removes queued local events and suggestion feedback stored in memory on this device. It does not delete cloud-synced records.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleared = onClearLocalMetadata()
                        showClearConfirm = false
                        statusIsError = false
                        statusMessage = "Cleared $cleared local metadata ${if (cleared == 1) "item" else "items"}."
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("privacy_clear_confirm_btn")
                ) {
                    Text("Clear now")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearConfirm = false },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("privacy_clear_cancel_btn")
                ) {
                    Text("Cancel")
                }
            },
            modifier = Modifier.testTag("privacy_clear_confirm_dialog")
        )
    }

    if (showDeleteCloudConfirm && onDeleteCloudData != null) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingCloud) showDeleteCloudConfirm = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Delete your cloud-synced data?") },
            text = {
                Text(
                    text = "This permanently deletes your synced tutor profile, personas, messages, recurring error logs, teaching memory, and communication summaries from the cloud. Local items on this device are not deleted.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteCloudConfirm = false
                        isDeletingCloud = true
                        statusMessage = null
                        scope.launch {
                            val result = onDeleteCloudData()
                            isDeletingCloud = false
                            result.fold(
                                onSuccess = { count ->
                                    statusIsError = false
                                    statusMessage = if (count == 0) {
                                        "No cloud records were found for this account."
                                    } else {
                                        "Deleted $count cloud ${if (count == 1) "record" else "records"} from your account."
                                    }
                                },
                                onFailure = { error ->
                                    statusIsError = true
                                    statusMessage = error.message?.takeIf { it.isNotBlank() }
                                        ?: "Could not delete cloud data. Check your connection and try again."
                                }
                            )
                        }
                    },
                    enabled = !isDeletingCloud,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("privacy_delete_cloud_confirm_btn")
                ) {
                    Text("Delete cloud data")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteCloudConfirm = false },
                    enabled = !isDeletingCloud,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("privacy_delete_cloud_cancel_btn")
                ) {
                    Text("Cancel")
                }
            },
            modifier = Modifier.testTag("privacy_delete_cloud_confirm_dialog")
        )
    }
}

@Composable
private fun PrivacyCenterLine(label: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = detail,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
