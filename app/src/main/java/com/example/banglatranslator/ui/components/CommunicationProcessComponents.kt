package com.example.banglatranslator.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.CommunicationFlowSnapshot
import com.example.banglatranslator.data.CommunicationNoiseAlert
import com.example.banglatranslator.data.CommunicationProcessRepository
import com.example.banglatranslator.data.NoiseFixAction
import com.example.banglatranslator.data.NoiseSeverity
import com.example.banglatranslator.model.TactileCueProfile
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.ui.theme.StatusCaution
import com.example.banglatranslator.ui.theme.StatusCautionBg
import com.example.banglatranslator.ui.theme.StatusCritical
import com.example.banglatranslator.ui.theme.StatusCriticalBg
import com.example.banglatranslator.ui.theme.StatusStrong
import com.example.banglatranslator.ui.theme.StatusStrongBg
import com.example.banglatranslator.ui.theme.TealAccent
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

private fun copyCommSummary(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Communication Check", text))
    Toast.makeText(context, "8-element summary copied", Toast.LENGTH_SHORT).show()
}

/**
 * Compact live trigger inside the Translator result card showing current Signal Clarity & Noise count.
 */
@Composable
fun CommunicationFlowTriggerChip(
    snapshot: CommunicationFlowSnapshot,
    themePrimary: Color,
    themeDark: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tactile = rememberTactileFeedbackController()
    val hasHighOrCaution = snapshot.noiseAlerts.any { it.severity != NoiseSeverity.INFO }
    val statusColor = when {
        snapshot.noiseAlerts.any { it.severity == NoiseSeverity.HIGH } -> StatusCritical
        hasHighOrCaution -> StatusCaution
        else -> StatusStrong
    }
    val statusBg = when {
        snapshot.noiseAlerts.any { it.severity == NoiseSeverity.HIGH } -> StatusCriticalBg
        hasHighOrCaution -> StatusCautionBg
        else -> StatusStrongBg
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = themePrimary.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                onClick()
            }
            .testTag("open_communication_flow_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Hub,
                    contentDescription = null,
                    tint = themePrimary,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = "Communication Check · 8 Elements",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeDark
                    )
                    Text(
                        text = "Sender → Encoding → Message → Noise",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusBg
                ) {
                    Text(
                        text = if (snapshot.noiseAlerts.isEmpty()) {
                            "${snapshot.clarityScorePercent}% Clear"
                        } else {
                            "${snapshot.noiseAlerts.size} Alert${if (snapshot.noiseAlerts.size > 1) "s" else ""}"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open 8-element communication check",
                    tint = themePrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Interactive 8-Element Communication Process Inspector Bottom Sheet.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CommunicationProcessBottomSheet(
    snapshot: CommunicationFlowSnapshot,
    lastUsedMediaChannel: String,
    onSelectSenderRole: (String) -> Unit,
    onSelectReceiverTone: (Tone) -> Unit,
    onMediaSpeak: () -> Unit,
    onMediaCopy: () -> Unit,
    onMediaShareCard: () -> Unit,
    onMediaLiveMic: () -> Unit,
    onMediaDocStudio: () -> Unit,
    onFeedbackPositive: () -> Unit,
    onFeedbackNeedsFix: () -> Unit,
    onFeedbackOpenNote: () -> Unit,
    onNoiseFix: (NoiseFixAction) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val tactile = rememberTactileFeedbackController()
    var showDecodingNotes by remember { mutableStateOf(false) }

    val clarityColor = when {
        snapshot.clarityScorePercent >= 85 -> Color(0xFF2E7D32)
        snapshot.clarityScorePercent >= 65 -> Color(0xFFB45309)
        else -> Color(0xFFC62828)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("communication_process_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Header with Clarity Meter
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(TealDark, TealPrimary, TealAccent)))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "COMMUNICATION PROCESS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "8-Element Signal Map",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("close_comm_process_sheet_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close communication process map",
                                tint = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Estimated Signal Clarity",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${snapshot.clarityScorePercent}%",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            LinearProgressIndicator(
                                progress = { snapshot.clarityScorePercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.28f)
                            )
                            Text(
                                text = if (snapshot.noiseAlerts.isEmpty()) {
                                    "Low interference — ready to send with confidence."
                                } else {
                                    "${snapshot.noiseAlerts.size} potential interference signal(s) highlighted in step 8."
                                },
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                            copyCommSummary(context, snapshot.toShareableSummary())
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("copy_comm_summary_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Copy 8-Element Check", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // 1. SENDER
            CommProcessStepCard(
                stepNumber = 1,
                title = "Sender",
                subtitle = "Creates the message",
                icon = Icons.Default.Person,
                accentColor = TealPrimary,
                showConnectorBelow = true
            ) {
                Text(
                    text = "Who is speaking or writing?",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CommunicationProcessRepository.senderRoles.forEach { role ->
                        FilterChip(
                            selected = snapshot.senderRole == role,
                            onClick = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                onSelectSenderRole(role)
                            },
                            label = { Text(role, fontSize = 11.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("comm_sender_${role.lowercase().replace(" ", "_").replace("/", "_")}")
                        )
                    }
                }
            }

            // 2. ENCODING
            CommProcessStepCard(
                stepNumber = 2,
                title = "Encoding",
                subtitle = "Converts ideas into symbols",
                icon = Icons.Default.Code,
                accentColor = TealDark,
                showConnectorBelow = true
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = snapshot.encodingLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${snapshot.scriptHint} · ${snapshot.registerLabel}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. MESSAGE
            CommProcessStepCard(
                stepNumber = 3,
                title = "Message",
                subtitle = "Actual information",
                icon = Icons.Default.Chat,
                accentColor = TealPrimary,
                showConnectorBelow = true
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = TealPrimary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (snapshot.sourceText.isNotBlank()) {
                            Text(
                                text = "Idea: \"${snapshot.sourceText}\"",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = snapshot.messageText.ifBlank { "Translate a phrase to inspect the encoded message here." },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp,
                            color = TealDark
                        )
                    }
                }
            }

            // 4. MEDIA
            CommProcessStepCard(
                stepNumber = 4,
                title = "Media",
                subtitle = "Communication channel",
                icon = Icons.Default.Share,
                accentColor = TealDark,
                showConnectorBelow = true
            ) {
                Text(
                    text = "Last channel used: $lastUsedMediaChannel",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MediaChannelChip(
                        label = "Audio",
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        selected = lastUsedMediaChannel == "Audio",
                        testTag = "comm_media_audio",
                        onClick = {
                            CommunicationProcessRepository.recordMediaChannel("Audio")
                            onMediaSpeak()
                        }
                    )
                    MediaChannelChip(
                        label = "Text Copy",
                        icon = Icons.Default.ContentCopy,
                        selected = lastUsedMediaChannel == "Text Copy",
                        testTag = "comm_media_copy",
                        onClick = {
                            CommunicationProcessRepository.recordMediaChannel("Text Copy")
                            onMediaCopy()
                        }
                    )
                    MediaChannelChip(
                        label = "Share Card",
                        icon = Icons.Default.Share,
                        selected = lastUsedMediaChannel == "Share Card",
                        testTag = "comm_media_share",
                        onClick = {
                            CommunicationProcessRepository.recordMediaChannel("Share Card")
                            onDismiss()
                            onMediaShareCard()
                        }
                    )
                    MediaChannelChip(
                        label = "Live Mic",
                        icon = Icons.Default.RecordVoiceOver,
                        selected = lastUsedMediaChannel == "Live Mic",
                        testTag = "comm_media_live_mic",
                        onClick = {
                            CommunicationProcessRepository.recordMediaChannel("Live Mic")
                            onDismiss()
                            onMediaLiveMic()
                        }
                    )
                    MediaChannelChip(
                        label = "Doc Studio",
                        icon = Icons.Default.Description,
                        selected = lastUsedMediaChannel == "Doc Studio",
                        testTag = "comm_media_doc_studio",
                        onClick = {
                            CommunicationProcessRepository.recordMediaChannel("Doc Studio")
                            onDismiss()
                            onMediaDocStudio()
                        }
                    )
                }
            }

            // 5. DECODING
            CommProcessStepCard(
                stepNumber = 5,
                title = "Decoding",
                subtitle = "Interpreting the message",
                icon = Icons.Default.Psychology,
                accentColor = TealPrimary,
                showConnectorBelow = true
            ) {
                if (snapshot.decodingLiteral.isNotBlank()) {
                    Text(
                        text = "Literal meaning: ${snapshot.decodingLiteral}",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                snapshot.decodingPronunciation?.takeIf { it.isNotBlank() }?.let { pron ->
                    Text(
                        text = "Pronunciation: $pron",
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        color = TealDark
                    )
                }
                if (snapshot.decodingNotes.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                            showDecodingNotes = !showDecodingNotes
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("comm_toggle_decoding_notes")
                    ) {
                        Text(
                            text = if (showDecodingNotes) {
                                "Hide cultural notes (${snapshot.decodingNotes.size})"
                            } else {
                                "Show cultural notes (${snapshot.decodingNotes.size})"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    AnimatedVisibility(visible = showDecodingNotes) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            snapshot.decodingNotes.forEach { note ->
                                Text(
                                    text = "• $note",
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else if (snapshot.decodingLiteral.isBlank()) {
                    Text(
                        text = "Literal gloss, pronunciation, and cultural cues appear after translating.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 6. RECEIVER
            CommProcessStepCard(
                stepNumber = 6,
                title = "Receiver",
                subtitle = "Target audience",
                icon = Icons.Default.Groups,
                accentColor = TealDark,
                showConnectorBelow = true
            ) {
                Text(
                    text = "Tune honorifics for who reads or hears this:",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = listOf(
                        Tone.FORMAL to "Elder/Boss\nআপনি",
                        Tone.NEUTRAL to "Everyday\nতুমি",
                        Tone.CASUAL to "Close Peer\nতুই"
                    )
                    options.forEach { (toneOption, label) ->
                        val isSelected = snapshot.receiverTone == toneOption
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                    onSelectReceiverTone(toneOption)
                                }
                                .testTag("comm_receiver_${toneOption.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // 7. FEEDBACK
            CommProcessStepCard(
                stepNumber = 7,
                title = "Feedback",
                subtitle = "Customer response",
                icon = Icons.Default.RateReview,
                accentColor = TealPrimary,
                showConnectorBelow = true
            ) {
                Text(
                    text = when (snapshot.isFeedbackPositive) {
                        true -> "Response recorded: marked natural and accurate."
                        false -> "Response recorded: flagged for nuance adjustment."
                        null -> "Did the receiver get the right meaning and tone?"
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                            onFeedbackPositive()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (snapshot.isFeedbackPositive == true) Color(0xFF2E7D32) else TealPrimary.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("comm_feedback_positive")
                    ) {
                        Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Natural", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                            onFeedbackNeedsFix()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (snapshot.isFeedbackPositive == false) MaterialTheme.colorScheme.error else TealPrimary.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("comm_feedback_fix")
                    ) {
                        Icon(Icons.Default.ThumbDown, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Fix", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                            onDismiss()
                            onFeedbackOpenNote()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("comm_feedback_note")
                    ) {
                        Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Note", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 8. NOISE
            CommProcessStepCard(
                stepNumber = 8,
                title = "Noise",
                subtitle = "Interference or disturbance",
                icon = Icons.Default.GraphicEq,
                accentColor = clarityColor,
                showConnectorBelow = false
            ) {
                if (snapshot.noiseAlerts.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFE8F5E9),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Signal is clear — no script, dialect, offline, or tone interference detected.",
                                fontSize = 12.sp,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        snapshot.noiseAlerts.forEach { alert ->
                            NoiseAlertRow(
                                alert = alert,
                                onActionClick = { action ->
                                    tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                    onNoiseFix(action)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommProcessStepCard(
    stepNumber: Int,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    showConnectorBelow: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Vertical timeline rail with numbered node
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(30.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor,
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$stepNumber",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (showConnectorBelow) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .heightIn(min = 24.dp)
                        .padding(top = 4.dp)
                        .background(accentColor.copy(alpha = 0.25f))
                )
            }
        }

        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "· $subtitle",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                content()
            }
        }
    }
}

@Composable
private fun MediaChannelChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val tactile = rememberTactileFeedbackController()
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable {
                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                onClick()
            }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun NoiseAlertRow(
    alert: CommunicationNoiseAlert,
    onActionClick: (NoiseFixAction) -> Unit
) {
    val (bg, accent) = when (alert.severity) {
        NoiseSeverity.HIGH -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        NoiseSeverity.CAUTION -> Color(0xFFFFF8E1) to Color(0xFFB45309)
        NoiseSeverity.INFO -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = alert.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            Text(
                text = alert.explanation,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            val fixAction = alert.fixAction
            val fixLabel = alert.fixLabel
            if (fixAction != null && fixLabel != null) {
                OutlinedButton(
                    onClick = { onActionClick(fixAction) },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("noise_fix_${alert.id}")
                ) {
                    Text(
                        text = fixLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            }
        }
    }
}

/**
 * Concise 8-Element Communication Process guide card for Support Center.
 */
@Composable
fun CommunicationProcessGuideCard(
    onOpenLiveInspector: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tactile = rememberTactileFeedbackController()
    val elements = CommunicationProcessRepository.canonicalElements

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("comm_process_guide_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = TealPrimary.copy(alpha = 0.14f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Hub,
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "HOW EVERY TRANSLATION WORKS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary,
                        letterSpacing = 0.7.sp
                    )
                    Text(
                        text = "8-Element Communication Process",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                elements.forEach { el ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = TealPrimary.copy(alpha = 0.14f),
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${el.number}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealDark
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${el.name} — ${el.definition}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = el.appRole,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (onOpenLiveInspector != null) {
                Button(
                    onClick = {
                        tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                        onOpenLiveInspector()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("support_open_comm_inspector_button")
                ) {
                    Icon(Icons.Default.Hub, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Live 8-Step Inspector", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
