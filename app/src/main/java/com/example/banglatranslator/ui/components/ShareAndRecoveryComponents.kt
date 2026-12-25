package com.example.banglatranslator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.PromotionalMixRepository
import com.example.banglatranslator.data.PullShareChannel
import com.example.banglatranslator.data.PushPullStrategyRepository
import com.example.banglatranslator.data.ServiceCharacteristicsRepository
import com.example.banglatranslator.model.FeedbackQuickIssueTag
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.ui.theme.TealAccent
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareInvitePreviewSheet(
    currentSourceText: String?,
    currentTranslatedText: String?,
    shareCount: Int,
    onCopyInvite: (String) -> Unit,
    onShareInvite: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        PromotionalMixRepository.init(context)
        PushPullStrategyRepository.init(context)
    }
    val promoOffer by PromotionalMixRepository.promoOffer.collectAsState()
    val pullStats by PushPullStrategyRepository.pullStats.collectAsState()
    val templates = ServiceCharacteristicsRepository.sharePreviewTemplates
    val campaignPreviews = PromotionalMixRepository.campaignPreviews
    val hasLiveTranslation = !currentSourceText.isNullOrBlank() && !currentTranslatedText.isNullOrBlank()
    var shareMode by remember(hasLiveTranslation) { mutableIntStateOf(0) } // 0 = Examples, 1 = Live, 2 = Campaign Formats
    var selectedTemplateIndex by remember { mutableIntStateOf(0) }
    var selectedCampaignIndex by remember { mutableIntStateOf(0) }
    var justCopied by remember { mutableStateOf(false) }

    val activeTemplate = templates[selectedTemplateIndex.coerceIn(0, templates.lastIndex)]
    val activeCampaign = campaignPreviews[selectedCampaignIndex.coerceIn(0, campaignPreviews.lastIndex)]
    val useLiveTranslation = shareMode == 1 && hasLiveTranslation
    val useCampaignMode = shareMode == 2

    val previewBadge = if (useLiveTranslation) {
        "MY LIVE TRANSLATION PREVIEW"
    } else {
        activeTemplate.badge
    }
    val previewTitle = if (useLiveTranslation) {
        "Real Cultural Translation from Bhasha AI"
    } else {
        activeTemplate.title
    }
    val previewSource = if (useLiveTranslation) {
        currentSourceText.orEmpty().trim()
    } else {
        activeTemplate.banglaText
    }
    val previewTarget = if (useLiveTranslation) {
        currentTranslatedText.orEmpty().trim()
    } else {
        activeTemplate.englishText
    }
    val previewHighlight = if (useLiveTranslation) {
        "Translated naturally with tone & cultural awareness — core translation always free on Bhasha AI."
    } else {
        activeTemplate.culturalHighlight
    }

    val formattedInviteMessage = remember(useCampaignMode, activeCampaign, previewSource, previewTarget, previewHighlight) {
        if (useCampaignMode) {
            activeCampaign.shareCaption
        } else {
            buildString {
                appendLine("Try Bhasha AI — Your Personal AI Communication Coach:")
                appendLine()
                appendLine("\"$previewSource\"")
                appendLine("-> \"$previewTarget\"")
                appendLine()
                appendLine(previewHighlight)
                append("Natural idioms, slang, offline packs & urgent SOS — free core tools.")
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("share_invite_preview_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "INVITE & SHARE PREVIEW",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Share Bhasha AI With Friends",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Send a real bilingual nuance preview so friends immediately see what makes Bhasha AI different.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_share_preview_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close share preview"
                    )
                }
            }

            // Source Toggle Row (3 modes: Examples, Live, Campaign Formats)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = shareMode == 0,
                    onClick = { shareMode = 0 },
                    label = { Text("Examples", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    leadingIcon = {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("share_mode_examples_chip")
                )
                FilterChip(
                    selected = shareMode == 1,
                    onClick = { if (hasLiveTranslation) shareMode = 1 },
                    enabled = hasLiveTranslation,
                    label = { Text("My Translation", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    leadingIcon = {
                        Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("share_mode_live_chip")
                )
                FilterChip(
                    selected = shareMode == 2,
                    onClick = { shareMode = 2 },
                    label = { Text("Campaign Formats", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    leadingIcon = {
                        Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("share_mode_campaigns_chip")
                )
            }

            // Template Picker when using Signature Examples
            AnimatedVisibility(visible = shareMode == 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    templates.forEachIndexed { idx, tpl ->
                        val selected = selectedTemplateIndex == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedTemplateIndex = idx }
                                .testTag("share_template_${tpl.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = tpl.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Advertising: Sponsor-free Campaign Format Preview Cards
            AnimatedVisibility(visible = useCampaignMode) {
                CampaignFormatPreviewSection(
                    previews = campaignPreviews,
                    selectedIndex = selectedCampaignIndex,
                    onSelectIndex = { selectedCampaignIndex = it }
                )
            }

            // Styled Shareable Card Preview (for Examples & Live modes)
            if (!useCampaignMode) Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(TealDark, TealPrimary, TealAccent)))
                    .padding(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = TealPrimary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = previewBadge,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Bhasha AI",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealPrimary
                            )
                        }

                        Text(
                            text = previewTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = previewSource,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                Text(
                                    text = previewTarget,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 20.sp,
                                    color = TealDark
                                )
                            }
                        }

                        Text(
                            text = previewHighlight,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (shareCount > 0 || justCopied) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFE8F5E9),
                    border = BorderStroke(1.dp, Color(0xFF4CAF50).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
                            text = if (justCopied) {
                                "Invite card copied to clipboard ($shareCount shared so far)."
                            } else {
                                "You have shared $shareCount invite preview(s) — thank you!"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }

            // Pull Channel: Consumer Demand Pull Hub & Promo Tracker
            ConsumerDemandPullHubCard(
                totalShares = shareCount,
                promoOffer = promoOffer,
                channelStats = pullStats,
                onClaimPromo = { PromotionalMixRepository.claimPromoOffer() }
            )

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        justCopied = true
                        val channel = when (shareMode) {
                            1 -> PullShareChannel.LIVE_TRANSLATION
                            2 -> PullShareChannel.CAMPAIGN_FORMATS
                            else -> PullShareChannel.EXAMPLES
                        }
                        PushPullStrategyRepository.recordPullChannelShare(channel)
                        onCopyInvite(formattedInviteMessage)
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TealPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("copy_invite_preview_btn")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Invite", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = {
                        val channel = when (shareMode) {
                            1 -> PullShareChannel.LIVE_TRANSLATION
                            2 -> PullShareChannel.CAMPAIGN_FORMATS
                            else -> PullShareChannel.EXAMPLES
                        }
                        PushPullStrategyRepository.recordPullChannelShare(channel)
                        onShareInvite(formattedInviteMessage)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("send_share_preview_btn")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Preview", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun FeedbackRecoveryStrip(
    visible: Boolean,
    currentTone: Tone,
    onSelectToneAndRetry: (Tone) -> Unit,
    onOpenOfflinePacks: () -> Unit,
    onOpenDetailedFeedback: (FeedbackQuickIssueTag) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tags = ServiceCharacteristicsRepository.feedbackQuickIssueTags
    var selectedTag by remember { mutableStateOf<FeedbackQuickIssueTag?>(null) }

    AnimatedVisibility(visible = visible, modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFFFBEB),
            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .testTag("feedback_recovery_strip")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoFixHigh,
                            contentDescription = null,
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "Quick Fix: What felt off?",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_recovery_strip_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Hide quick fix options",
                            tint = Color(0xFF92400E),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tags.forEach { tag ->
                        val isSelected = selectedTag?.id == tag.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedTag = tag },
                            label = {
                                Text(
                                    text = tag.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .testTag("quick_issue_${tag.id}")
                        )
                    }
                }

                selectedTag?.let { activeTag ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = activeTag.preFilledNote,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        when {
                                            activeTag.targetTone != null -> {
                                                val fallbackTone = if (activeTag.targetTone == currentTone) {
                                                    if (currentTone == Tone.CASUAL) Tone.NEUTRAL else Tone.CASUAL
                                                } else {
                                                    activeTag.targetTone
                                                }
                                                onSelectToneAndRetry(fallbackTone)
                                            }
                                            activeTag.opensOfflinePacks -> onOpenOfflinePacks()
                                            else -> onOpenDetailedFeedback(activeTag)
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("apply_quick_recovery_btn")
                                ) {
                                    Text(
                                        text = activeTag.suggestedActionLabel,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { onOpenDetailedFeedback(activeTag) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("log_issue_note_btn")
                                ) {
                                    Text("Log Note", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
