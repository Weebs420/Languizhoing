package com.example.banglatranslator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.CoachOperatingState
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.CoachingMode
import com.example.banglatranslator.model.CoachingSituation
import com.example.banglatranslator.model.CopingStrategy
import com.example.banglatranslator.model.InstructionDetail
import com.example.banglatranslator.model.LearnerChoice
import com.example.banglatranslator.model.LearnerMomentState
import com.example.banglatranslator.model.LearnerStressPreference
import com.example.banglatranslator.model.ObservableAvoidance
import com.example.banglatranslator.model.ReplyFeedback
import com.example.banglatranslator.model.ResponseFormat
import com.example.banglatranslator.model.SessionContext
import com.example.banglatranslator.model.SessionDuration
import com.example.banglatranslator.model.SponsorActionTarget
import com.example.banglatranslator.model.TimePressure
import com.example.banglatranslator.model.TopicFamiliarity
import com.example.banglatranslator.model.TutorBlockType
import com.example.banglatranslator.model.TutorCorrection
import com.example.banglatranslator.model.TutorMessage
import com.example.banglatranslator.model.TutorMessageRole
import com.example.banglatranslator.model.TutorResponseBlock
import com.example.banglatranslator.data.intelligence.TutorPedagogyEngine
import com.example.banglatranslator.model.TutorSponsorAd
import com.example.banglatranslator.ui.components.intelligence.WhyWrongExpandableSection
import com.example.banglatranslator.ui.theme.CefrA1
import com.example.banglatranslator.ui.theme.CefrB1
import com.example.banglatranslator.ui.theme.CefrB2
import com.example.banglatranslator.ui.theme.CefrC1
import com.example.banglatranslator.ui.theme.BhashaElevation
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.BhashaSpacing
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary
import kotlinx.coroutines.delay

@Composable
fun OperatingStateBadgeCard(
    state: CoachOperatingState,
    situation: CoachingSituation = CoachingSituation(),
    onSelectStressPreference: ((LearnerStressPreference) -> Unit)? = null,
    onSelectCopingStrategy: ((CopingStrategy) -> Unit)? = null,
    onSelectObservableAvoidance: ((ObservableAvoidance) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val accentColor = when (state.mode) {
        CoachingMode.FLUENCY -> CefrA1
        CoachingMode.SUPPORTIVE, CoachingMode.EXPLORATION -> CefrB1
        CoachingMode.ASSESSMENT -> CefrB2
        CoachingMode.SCAFFOLDED -> CefrC1
        CoachingMode.SHORT_PRACTICE -> TealDark
        CoachingMode.STANDARD -> TealPrimary
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag("operating_state_badge"),
        shape = BhashaShapes.medium,
        color = accentColor.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BhashaSpacing.md, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(BhashaSpacing.sm)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Mode: ${state.mode.label}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Hide coaching state details" else "Show coaching state details",
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = accentColor.copy(alpha = 0.2f))
                    OperatingStateDetailRow(label = "Pacing", value = state.pacing)
                    OperatingStateDetailRow(label = "Challenge", value = state.challenge)
                    OperatingStateDetailRow(label = "Corrections", value = state.correctionTiming)
                    OperatingStateDetailRow(label = "Why this mode", value = state.rationale)

                    Surface(
                        shape = BhashaShapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("operating_state_non_clinical_note")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Coaching signal note",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Teaching signals only — never used to diagnose stress, health, anxiety, or personality disorders. Selected settings are sent to Gemini only when generating live replies.",
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (onSelectStressPreference != null) {
                        Text(
                            text = "Task Pressure",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LearnerStressPreference.entries.forEach { item ->
                                val isSelected = situation.stressPreference == item
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        val next = if (isSelected && item != LearnerStressPreference.UNSPECIFIED) {
                                            LearnerStressPreference.UNSPECIFIED
                                        } else {
                                            item
                                        }
                                        onSelectStressPreference(next)
                                    },
                                    label = { Text(item.label, fontSize = 11.sp) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("badge_stress_chip_${item.name.lowercase()}")
                                )
                            }
                        }
                    }

                    if (onSelectCopingStrategy != null) {
                        Text(
                            text = "Coping Support",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CopingStrategy.entries.forEach { item ->
                                val isSelected = situation.copingStrategy == item
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        val next = if (isSelected && item != CopingStrategy.UNSPECIFIED) {
                                            CopingStrategy.UNSPECIFIED
                                        } else {
                                            item
                                        }
                                        onSelectCopingStrategy(next)
                                    },
                                    label = { Text(item.label, fontSize = 11.sp) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("badge_coping_chip_${item.name.lowercase()}")
                                )
                            }
                        }
                    }

                    if (onSelectObservableAvoidance != null) {
                        Text(
                            text = "Task Pattern",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ObservableAvoidance.entries.forEach { item ->
                                val isSelected = situation.observableAvoidance == item
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        val next = if (isSelected && item != ObservableAvoidance.UNSPECIFIED) {
                                            ObservableAvoidance.UNSPECIFIED
                                        } else {
                                            item
                                        }
                                        onSelectObservableAvoidance(next)
                                    },
                                    label = { Text(item.label, fontSize = 11.sp) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("badge_avoidance_chip_${item.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OperatingStateDetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun QuickMomentStateBar(
    selected: LearnerMomentState,
    onSelect: (LearnerMomentState) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("quick_moment_state_bar"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Mood:",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 2.dp, end = 2.dp)
        )
        LearnerMomentState.entries.forEach { state ->
            val isSelected = selected == state
            FilterChip(
                selected = isSelected,
                onClick = {
                    val next = if (isSelected && state != LearnerMomentState.UNSPECIFIED) {
                        LearnerMomentState.UNSPECIFIED
                    } else {
                        state
                    }
                    onSelect(next)
                },
                label = { Text(state.label, fontSize = 11.sp, maxLines = 1) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("moment_chip_${state.name.lowercase()}")
            )
        }
    }
}

@Composable
fun SponsorBannerCard(
    ad: TutorSponsorAd,
    repliesUntilBreak: Int,
    onActionClick: (SponsorActionTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_tutor_sponsor_banner"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Campaign,
                contentDescription = "Sponsored placement",
                tint = TealPrimary,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = ad.badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "• Break in $repliesUntilBreak",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Text(
                    text = ad.headline,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (ad.actionTarget != SponsorActionTarget.DISMISS_ONLY) {
                TextButton(
                    onClick = { onActionClick(ad.actionTarget) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sponsor_banner_cta")
                ) {
                    Text("View", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SponsorBreakOverlayCard(
    ad: TutorSponsorAd,
    onActionClick: (SponsorActionTarget) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var secondsLeft by remember(ad.id) { mutableStateOf(5) }
    LaunchedEffect(ad.id) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sponsor_break_card"),
        shape = BhashaShapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, TealPrimary.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = ad.badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = ad.sponsorName,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = ad.headline,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = ad.body,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp
            )
            Text(
                text = "Sponsor slot preview — connect live AdMob / partner Ad Unit IDs before publishing for ad revenue.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (ad.actionTarget != SponsorActionTarget.DISMISS_ONLY) {
                    Button(
                        onClick = {
                            onDismiss()
                            onActionClick(ad.actionTarget)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("sponsor_break_action_btn")
                    ) {
                        Text(ad.ctaLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = secondsLeft == 0,
                    modifier = Modifier
                        .weight(if (ad.actionTarget == SponsorActionTarget.DISMISS_ONLY) 1f else 0.85f)
                        .heightIn(min = 48.dp)
                        .testTag("sponsor_break_dismiss_btn")
                ) {
                    Text(
                        text = if (secondsLeft > 0) "Skip in ${secondsLeft}s" else "Continue Free",
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun TutorMessageBubble(
    message: TutorMessage,
    personaLabel: String,
    corrections: List<TutorCorrection>,
    onPracticeError: (TutorCorrection) -> Unit,
    modifier: Modifier = Modifier,
    blocks: List<TutorResponseBlock> = emptyList(),
    feedback: ReplyFeedback? = null,
    onRateFeedback: ((ReplyFeedback) -> Unit)? = null
) {
    val isUser = message.role == TutorMessageRole.USER
    val hasCorrectionBlock = blocks.any { it.type == TutorBlockType.CORRECTION }
    var expandCorrections by remember(message.timestamp) { mutableStateOf(corrections.isNotEmpty() && !hasCorrectionBlock) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 18.dp
            ),
            color = if (isUser) TealPrimary else MaterialTheme.colorScheme.surface,
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            tonalElevation = if (isUser) BhashaElevation.flat else BhashaElevation.low,
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isUser) "You" else personaLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUser) Color.White.copy(alpha = 0.9f) else TealDark
                    )
                    Text(
                        text = "• ${message.language.label} ${message.skill.label}",
                        fontSize = 10.sp,
                        color = if (isUser) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (isUser) AnnotatedString(message.text) else formatTutorMarkdown(message.text),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (!isUser && blocks.isNotEmpty()) {
            Spacer(Modifier.height(BhashaSpacing.xs + 2.dp))
            Column(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .testTag("tutor_typed_blocks"),
                verticalArrangement = Arrangement.spacedBy(BhashaSpacing.xs + 2.dp)
            ) {
                blocks.forEachIndexed { index, block ->
                    val accent = when (block.type) {
                        TutorBlockType.CORRECTION -> CefrC1
                        TutorBlockType.EXPLANATION -> CefrB1
                        TutorBlockType.EXAMPLE -> CefrA1
                        TutorBlockType.PRACTICE -> TealPrimary
                    }
                    val icon = when (block.type) {
                        TutorBlockType.CORRECTION -> Icons.Default.AutoFixHigh
                        TutorBlockType.EXPLANATION -> Icons.Default.Lightbulb
                        TutorBlockType.EXAMPLE -> Icons.Default.FormatQuote
                        TutorBlockType.PRACTICE -> Icons.Default.Bolt
                    }
                    val matchingCorrection = if (block.type == TutorBlockType.CORRECTION) {
                        corrections.firstOrNull {
                            it.pattern.equals(block.title, ignoreCase = true)
                        } ?: corrections.firstOrNull()
                    } else {
                        null
                    }
                    Surface(
                        shape = BhashaShapes.medium,
                        color = accent.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tutor_block_${block.type.name.lowercase()}_$index")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = BhashaSpacing.md, vertical = BhashaSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(BhashaSpacing.xs)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BhashaSpacing.xs + 2.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = block.type.label,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${block.type.label.uppercase()} · ${block.title}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = formatTutorMarkdown(block.body),
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (matchingCorrection != null) {
                                TextButton(
                                    onClick = { onPracticeError(matchingCorrection) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("practice_block_correction_btn_$index")
                                ) {
                                    Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(BhashaSpacing.xs))
                                    Text("Practice this pattern", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!isUser && corrections.isNotEmpty() && !hasCorrectionBlock) {
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CefrC1.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, CefrC1.copy(alpha = 0.3f)),
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .clickable { expandCorrections = !expandCorrections }
                    .testTag("correction_card_toggle")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = null,
                                tint = CefrC1,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${corrections.size} Coaching Correction${if (corrections.size > 1) "s" else ""}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CefrC1
                            )
                        }
                        Icon(
                            imageVector = if (expandCorrections) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expandCorrections) "Collapse corrections" else "Expand corrections",
                            tint = CefrC1,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    AnimatedVisibility(visible = expandCorrections) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            corrections.forEachIndexed { corrIdx, corr ->
                                val whyBreakdown = remember(corr) { TutorPedagogyEngine.explainWhyWrong(corr) }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "Correction · ${corr.pattern}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CefrB1
                                        )
                                        if (corr.learnerExample.isNotBlank()) {
                                            Text(
                                                text = "Your sentence: \"${corr.learnerExample}\"",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "Why? ${corr.explanation}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 17.sp
                                        )
                                        WhyWrongExpandableSection(
                                            breakdown = whyBreakdown,
                                            tagSuffix = "${message.timestamp}_$corrIdx"
                                        )
                                        TextButton(
                                            onClick = { onPracticeError(corr) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Practice this pattern", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!isUser && onRateFeedback != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                IconButton(
                    onClick = { onRateFeedback(ReplyFeedback.USEFUL) },
                    modifier = Modifier.testTag("rate_useful_${message.timestamp}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ThumbUp,
                        contentDescription = if (feedback == ReplyFeedback.USEFUL) "Helpful selected — tap to undo" else "Mark reply as helpful",
                        tint = if (feedback == ReplyFeedback.USEFUL) CefrA1 else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = { onRateFeedback(ReplyFeedback.LESS_USEFUL) },
                    modifier = Modifier.testTag("rate_less_useful_${message.timestamp}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ThumbDown,
                        contentDescription = if (feedback == ReplyFeedback.LESS_USEFUL) "Less helpful selected — tap to undo" else "Mark reply as less helpful",
                        tint = if (feedback == ReplyFeedback.LESS_USEFUL) CefrC1 else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                AnimatedVisibility(visible = feedback != null) {
                    Text(
                        text = if (feedback == ReplyFeedback.USEFUL) "Helpful" else "Noted",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (feedback == ReplyFeedback.USEFUL) CefrA1 else CefrC1,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }
            }
        }
    }
}

private fun formatTutorMarkdown(raw: String): AnnotatedString {
    val pattern = Regex("""\*\*(.+?)\*\*|\*([^*\n]+?)\*""")
    return buildAnnotatedString {
        var cursor = 0
        for (match in pattern.findAll(raw)) {
            if (match.range.first > cursor) {
                append(raw.substring(cursor, match.range.first))
            }
            val bold = match.groups[1]?.value
            val italic = match.groups[2]?.value
            when {
                bold != null -> {
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(bold)
                    pop()
                }
                italic != null -> {
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    append(italic)
                    pop()
                }
            }
            cursor = match.range.last + 1
        }
        if (cursor < raw.length) {
            append(raw.substring(cursor))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SituationPickerSheet(
    language: CoachLanguage,
    skill: CoachSkill,
    situation: CoachingSituation,
    onApply: (CoachLanguage, CoachSkill, CoachingSituation) -> Unit,
    onDismiss: () -> Unit
) {
    var draftLanguage by remember { mutableStateOf(language) }
    var draftSkill by remember { mutableStateOf(skill) }
    var draftContext by remember { mutableStateOf(situation.context) }
    var draftFamiliarity by remember { mutableStateOf(situation.topicFamiliarity) }
    var draftPace by remember { mutableStateOf(situation.timePressure) }
    var draftInstruction by remember { mutableStateOf(situation.instructionDetail) }
    var draftChoice by remember { mutableStateOf(situation.learnerChoice) }
    var draftFormat by remember { mutableStateOf(situation.responseFormat) }
    var draftDuration by remember { mutableStateOf(situation.sessionDuration) }
    var draftMomentState by remember { mutableStateOf(situation.learnerMomentState) }
    var draftStressPreference by remember { mutableStateOf(situation.stressPreference) }
    var draftCopingStrategy by remember { mutableStateOf(situation.copingStrategy) }
    var draftObservableAvoidance by remember { mutableStateOf(situation.observableAvoidance) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Session Setup", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                "Pick the language, skill, and real-world pressure level for your free AI Tutor session.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("Language (All 7 Free)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CoachLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = draftLanguage == lang,
                        onClick = { draftLanguage = lang },
                        label = { Text(lang.label) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text("Target Skill", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CoachSkill.entries.forEach { sk ->
                    FilterChip(
                        selected = draftSkill == sk,
                        onClick = { draftSkill = sk },
                        label = { Text(sk.label) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text("Session Context", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SessionContext.entries.forEach { ctx ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (draftContext == ctx) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (draftContext == ctx) TealPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { draftContext = ctx }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(ctx.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(ctx.guidance, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Text("Topic Familiarity", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TopicFamiliarity.entries.forEach { fam ->
                    FilterChip(
                        selected = draftFamiliarity == fam,
                        onClick = { draftFamiliarity = fam },
                        label = { Text(fam.label) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text("Time Pressure", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimePressure.entries.forEach { pace ->
                    FilterChip(
                        selected = draftPace == pace,
                        onClick = { draftPace = pace },
                        label = { Text(pace.label) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text("Instruction Detail", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InstructionDetail.entries.forEach { item ->
                    FilterChip(
                        selected = draftInstruction == item,
                        onClick = { draftInstruction = item },
                        label = { Text(item.label) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text("Learner Choice", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LearnerChoice.entries.forEach { item ->
                    FilterChip(
                        selected = draftChoice == item,
                        onClick = { draftChoice = item },
                        label = { Text(item.label) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text("Response Format", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResponseFormat.entries.forEach { item ->
                    FilterChip(
                        selected = draftFormat == item,
                        onClick = { draftFormat = item },
                        label = { Text(item.label) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text("Session Duration", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SessionDuration.entries.forEach { item ->
                    FilterChip(
                        selected = draftDuration == item,
                        onClick = { draftDuration = item },
                        label = { Text(item.label) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text("Current Mood (This Session)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LearnerMomentState.entries.forEach { item ->
                    FilterChip(
                        selected = draftMomentState == item,
                        onClick = { draftMomentState = item },
                        label = { Text(item.label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sheet_moment_chip_${item.name.lowercase()}")
                    )
                }
            }

            Text("Task Pressure Preference", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LearnerStressPreference.entries.forEach { item ->
                    FilterChip(
                        selected = draftStressPreference == item,
                        onClick = { draftStressPreference = item },
                        label = { Text(item.label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sheet_stress_chip_${item.name.lowercase()}")
                    )
                }
            }

            Text("Coping Support Style", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CopingStrategy.entries.forEach { item ->
                    FilterChip(
                        selected = draftCopingStrategy == item,
                        onClick = { draftCopingStrategy = item },
                        label = { Text(item.label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sheet_coping_chip_${item.name.lowercase()}")
                    )
                }
            }

            Text("Task Avoidance Pattern", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ObservableAvoidance.entries.forEach { item ->
                    FilterChip(
                        selected = draftObservableAvoidance == item,
                        onClick = { draftObservableAvoidance = item },
                        label = { Text(item.label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sheet_avoidance_chip_${item.name.lowercase()}")
                    )
                }
            }

            Button(
                onClick = {
                    onApply(
                        draftLanguage,
                        draftSkill,
                        CoachingSituation(
                            context = draftContext,
                            topicFamiliarity = draftFamiliarity,
                            timePressure = draftPace,
                            instructionDetail = draftInstruction,
                            learnerChoice = draftChoice,
                            responseFormat = draftFormat,
                            sessionDuration = draftDuration,
                            learnerMomentState = draftMomentState,
                            stressPreference = draftStressPreference,
                            copingStrategy = draftCopingStrategy,
                            observableAvoidance = draftObservableAvoidance
                        )
                    )
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("apply_situation_btn")
            ) {
                Text("Apply Session Settings", fontWeight = FontWeight.Bold)
            }
        }
    }
}
