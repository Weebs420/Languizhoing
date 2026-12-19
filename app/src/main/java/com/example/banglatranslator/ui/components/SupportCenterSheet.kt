package com.example.banglatranslator.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.ProductDecisionsRepository
import com.example.banglatranslator.data.PromotionalMixRepository
import com.example.banglatranslator.model.DisplayDensityMode
import com.example.banglatranslator.model.SupportActionTarget
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportCenterBottomSheet(
    downloadedPacksCount: Int,
    totalPacksCount: Int,
    currentDensity: DisplayDensityMode,
    feedbackCount: Int = 0,
    shareCount: Int = 0,
    onAction: (SupportActionTarget) -> Unit,
    onOpenCommunicationInspector: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val articles = ProductDecisionsRepository.supportArticles
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        PromotionalMixRepository.init(context)
    }
    val emailDigest by PromotionalMixRepository.emailDigest.collectAsState()
    val rulesPrefs = remember {
        context.applicationContext.getSharedPreferences("bhasha_rules_prefs", Context.MODE_PRIVATE)
    }
    var rulesAcknowledged by remember {
        mutableStateOf(rulesPrefs.getBoolean("rules_acknowledged_2026_1", false))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("support_center_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(TealDark, TealPrimary)))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "HELP & SUPPORT CENTER",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Quick Help, Diagnostics & Feedback",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Everything you need for offline backup, voice playback, display comfort, and accuracy feedback.",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_support_center_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close help and support center",
                            tint = Color.White
                        )
                    }
                }
            }

            // Live Device & App Readiness Summary
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SupportStatusChip(
                            icon = Icons.Default.DownloadForOffline,
                            label = "Offline Packs",
                            value = "$downloadedPacksCount/$totalPacksCount ready",
                            modifier = Modifier.weight(1f)
                        )
                        SupportStatusChip(
                            icon = Icons.Default.LocalHospital,
                            label = "Urgent SOS",
                            value = "Always offline",
                            modifier = Modifier.weight(1f)
                        )
                        SupportStatusChip(
                            icon = Icons.Default.ViewAgenda,
                            label = "Display",
                            value = currentDensity.shortLabel,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("support_feedback_status_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MarkChatRead,
                                    contentDescription = null,
                                    tint = TealPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$feedbackCount dialect note(s) logged locally",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "$shareCount shared",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealDark
                            )
                        }
                    }
                }
            }

            // Support & Troubleshooting Sections
            articles.forEach { article ->
                val categoryIcon = when (article.actionTarget) {
                    SupportActionTarget.ACKNOWLEDGE_RULES_AND_REGULATIONS -> Icons.Default.Gavel
                    SupportActionTarget.OPEN_OFFLINE_PACKS -> Icons.Default.WifiOff
                    SupportActionTarget.OPEN_URGENT_SOS -> Icons.Default.RecordVoiceOver
                    SupportActionTarget.OPEN_DISPLAY_DENSITY -> Icons.Default.Tune
                    SupportActionTarget.OPEN_APP_GUIDE -> Icons.Default.Explore
                    SupportActionTarget.OPEN_FEEDBACK -> Icons.Default.VerifiedUser
                    SupportActionTarget.OPEN_SHARE_INVITE -> Icons.Default.Share
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("support_card_${article.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIcon,
                                    contentDescription = null,
                                    tint = TealPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = article.categoryTag,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealPrimary,
                                    letterSpacing = 0.7.sp
                                )
                                Text(
                                    text = article.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Text(
                            text = article.summary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            article.steps.forEachIndexed { idx, step ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(TealPrimary.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TealDark
                                        )
                                    }
                                    Text(
                                        text = step,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        val isRulesAckAction =
                            article.actionTarget == SupportActionTarget.ACKNOWLEDGE_RULES_AND_REGULATIONS
                        OutlinedButton(
                            onClick = {
                                if (isRulesAckAction) {
                                    rulesPrefs.edit().putBoolean("rules_acknowledged_2026_1", true).apply()
                                    rulesAcknowledged = true
                                    Toast.makeText(context, "Rules & Regulations acknowledged", Toast.LENGTH_SHORT).show()
                                } else {
                                    onDismiss()
                                    onAction(article.actionTarget)
                                }
                            },
                            enabled = !(isRulesAckAction && rulesAcknowledged),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isRulesAckAction && rulesAcknowledged) Color(0xFF4CAF50).copy(alpha = 0.5f)
                                else TealPrimary.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("support_action_${article.id}")
                        ) {
                            Text(
                                text = if (isRulesAckAction && rulesAcknowledged) {
                                    "Rules & Regulations Acknowledged"
                                } else {
                                    article.actionLabel
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isRulesAckAction && rulesAcknowledged) Color(0xFF2E7D32) else TealDark
                            )
                        }
                    }
                }
            }

            // 8-Element Communication Process Reference Card
            CommunicationProcessGuideCard(
                onOpenLiveInspector = onOpenCommunicationInspector
            )

            // Public Relations: Press Kit & Community Story Highlights
            PressKitHighlightsCard()

            // Direct / Digital Marketing: Opt-In Weekly Slang & Idiom Email Digest
            WeeklySlangDigestCard(
                digestState = emailDigest,
                onSubscribe = { email, topics ->
                    PromotionalMixRepository.subscribeDigest(email, topics)
                },
                onUpdateTopics = { topics ->
                    PromotionalMixRepository.updateDigestTopics(topics)
                },
                onUnsubscribe = {
                    PromotionalMixRepository.unsubscribeDigest()
                }
            )
        }
    }
}

@Composable
private fun SupportStatusChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TealPrimary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
