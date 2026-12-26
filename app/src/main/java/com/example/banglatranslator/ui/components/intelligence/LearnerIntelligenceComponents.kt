package com.example.banglatranslator.ui.components.intelligence

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.analytics.RecommendationFeedbackOption
import com.example.banglatranslator.model.intelligence.CoachAssistSuggestion
import com.example.banglatranslator.model.intelligence.DailyMissionSnapshot
import com.example.banglatranslator.model.intelligence.DailyMissionStep
import com.example.banglatranslator.model.intelligence.RecommendedAction
import com.example.banglatranslator.model.intelligence.RecommendedTarget
import com.example.banglatranslator.model.intelligence.TranslationPracticeSuggestion
import com.example.banglatranslator.model.intelligence.TranslationToneCounts
import com.example.banglatranslator.model.intelligence.UnifiedLearnerProfile
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.EvidenceGuided
import com.example.banglatranslator.ui.theme.EvidenceGuidedBg
import com.example.banglatranslator.ui.theme.EvidenceIndependent
import com.example.banglatranslator.ui.theme.EvidenceIndependentBg
import com.example.banglatranslator.ui.theme.StatusStrong
import com.example.banglatranslator.ui.theme.StatusStrongBg

/**
 * Adaptive 10-minute Daily Communication Mission card with interactive step toggles
 * and direct one-tap launchers to real practice modules.
 */
@Composable
fun DailyCommunicationMissionCard(
    mission: DailyMissionSnapshot,
    onToggleStep: (String) -> Unit,
    onLaunchStep: (DailyMissionStep) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(true) }
    val progress = if (mission.totalCount > 0) {
        (mission.completedCount.toFloat() / mission.totalCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val allDone = mission.totalCount > 0 && mission.completedCount >= mission.totalCount

    Card(
        shape = BhashaShapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (allDone) StatusStrong.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_mission_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (allDone) StatusStrongBg else EvidenceIndependentBg
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = if (allDone) StatusStrong else EvidenceIndependent,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(16.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Today's mission",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${mission.themeLabel} · ${mission.totalEstimatedMinutes} min",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (allDone) StatusStrongBg else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "${mission.completedCount}/${mission.totalCount}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (allDone) StatusStrong else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("daily_mission_progress_badge")
                        )
                    }
                    IconButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.testTag("daily_mission_expand_toggle")
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expanded) "Collapse mission steps" else "Expand mission steps"
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (allDone) StatusStrong else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    mission.steps.forEachIndexed { index, step ->
                        if (index > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("mission_step_row_${step.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onToggleStep(step.id) },
                                modifier = Modifier.testTag("mission_step_toggle_${step.id}")
                            ) {
                                Icon(
                                    imageVector = if (step.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = if (step.completed) "Mark ${step.title} incomplete" else "Mark ${step.title} complete",
                                    tint = if (step.completed) StatusStrong else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable { onLaunchStep(step) }
                                    .padding(vertical = 6.dp)
                                    .testTag("mission_step_launch_${step.id}"),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = step.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (step.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    textDecoration = if (step.completed) TextDecoration.LineThrough else TextDecoration.None,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = step.detail,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${step.estimatedMinutes}m",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { onLaunchStep(step) },
                                modifier = Modifier.testTag("mission_step_go_${step.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open ${step.title}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Single evidence-based recommendation banner pointing to the highest-value next action.
 */
@Composable
fun RecommendedNextCard(
    action: RecommendedAction,
    onLaunch: (RecommendedAction) -> Unit,
    modifier: Modifier = Modifier,
    selectedFeedback: RecommendationFeedbackOption? = null,
    onFeedbackSelected: ((RecommendationFeedbackOption) -> Unit)? = null
) {
    Card(
        shape = BhashaShapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("recommended_next_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "RECOMMENDED NEXT · ${action.estimatedMinutes} MIN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = action.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = action.rationale,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = { onLaunch(action) },
                shape = BhashaShapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("recommended_next_start_btn")
            ) {
                Text("Start now", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
            if (onFeedbackSelected != null) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recommended_feedback_section")
                ) {
                    Text(
                        text = "Was this suggestion helpful?",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RecommendationFeedbackOption.entries.forEach { option ->
                            FilterChip(
                                selected = selectedFeedback == option,
                                onClick = { onFeedbackSelected(option) },
                                label = { Text(option.label, fontSize = 11.sp) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("recommended_feedback_${option.name.lowercase()}")
                            )
                        }
                    }
                    if (selectedFeedback != null) {
                        Text(
                            text = "Saved as preference only — doesn't change mastery evidence.",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("recommended_feedback_saved_note")
                        )
                    }
                }
            }
        }
    }
}

/**
 * Privacy-first, opt-in human Coach Assist card.
 * Always shows an explicit metadata-only consent dialog before invoking [onConsentOpenCoach].
 */
@Composable
fun CoachAssistHandoffCard(
    suggestion: CoachAssistSuggestion,
    onConsentOpenCoach: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showConsentDialog by remember { mutableStateOf(false) }

    Card(
        shape = BhashaShapes.large,
        colors = CardDefaults.cardColors(containerColor = EvidenceGuidedBg.copy(alpha = 0.55f)),
        border = BorderStroke(1.dp, EvidenceGuided.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("coach_assist_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = EvidenceGuided,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Optional Coach Assist · ${suggestion.categoryLabel}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = EvidenceGuided
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("coach_assist_dismiss_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss Coach Assist suggestion",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = suggestion.reasonSummary,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedButton(
                onClick = { showConsentDialog = true },
                shape = BhashaShapes.medium,
                border = BorderStroke(1.dp, EvidenceGuided),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("coach_assist_review_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = EvidenceGuided,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Review summary & explore coaches",
                    color = EvidenceGuided,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Share only practice summary?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Your raw practice messages, replies, and voice recordings are never shared automatically. If you choose to open Coach, only these summary counts apply:",
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    suggestion.shareableFields.forEach { field ->
                        Text(
                            text = "• $field",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConsentDialog = false
                        onConsentOpenCoach()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("coach_assist_confirm_btn")
                ) {
                    Text("Open Coach")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConsentDialog = false },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("coach_assist_cancel_btn")
                ) {
                    Text("Not now")
                }
            },
            modifier = Modifier.testTag("coach_assist_consent_dialog")
        )
    }
}

/**
 * Direct Translation-to-Practice handoff card rendered under a translation result.
 * Turns passive sentence lookup into an immediate Roleplay, Listening, or Question drill.
 */
@Composable
fun TranslationToPracticeCard(
    suggestion: TranslationPracticeSuggestion,
    onOpenSuggested: (TranslationPracticeSuggestion) -> Unit,
    onQuickJump: (RecommendedTarget) -> Unit,
    modifier: Modifier = Modifier,
    isPhraseSaved: Boolean = false,
    onSavePhrase: (() -> Unit)? = null
) {
    val primaryLabel = when (suggestion.target) {
        RecommendedTarget.ROLEPLAY -> "Open Roleplay"
        RecommendedTarget.LISTEN -> "Open Listening Lab"
        RecommendedTarget.QUESTIONS -> "Open Question Builder"
        RecommendedTarget.LOOPS -> "Open Grammar Loop"
        RecommendedTarget.VOCAB -> "Review Saved Cards"
        RecommendedTarget.COACH -> "Open Coach"
    }

    Card(
        shape = BhashaShapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("translation_to_practice_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "NEXT BEST PRACTICE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EvidenceIndependentBg
                ) {
                    Text(
                        text = suggestion.reasonChip,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EvidenceIndependent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "Translate → Understand → Save → Practice",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
            )

            Text(
                text = suggestion.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = suggestion.subtitle,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onSavePhrase != null) {
                    OutlinedButton(
                        onClick = onSavePhrase,
                        shape = BhashaShapes.medium,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("translation_practice_save_btn")
                    ) {
                        Text(
                            text = if (isPhraseSaved) "Saved" else "Save",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Button(
                    onClick = { onOpenSuggested(suggestion) },
                    shape = BhashaShapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("translation_practice_primary_btn")
                ) {
                    Text(primaryLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = suggestion.target == RecommendedTarget.ROLEPLAY,
                    onClick = { onQuickJump(RecommendedTarget.ROLEPLAY) },
                    label = { Text("Roleplay", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("translation_quick_roleplay_chip")
                )
                FilterChip(
                    selected = suggestion.target == RecommendedTarget.LISTEN,
                    onClick = { onQuickJump(RecommendedTarget.LISTEN) },
                    label = { Text("Listen", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("translation_quick_listen_chip")
                )
                FilterChip(
                    selected = suggestion.target == RecommendedTarget.QUESTIONS,
                    onClick = { onQuickJump(RecommendedTarget.QUESTIONS) },
                    label = { Text("Ask", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("translation_quick_questions_chip")
                )
            }
        }
    }
}

/**
 * Compact cross-feature learner intelligence snapshot for the AI Tutor Profile tab.
 * Shows metadata counts only — zero raw learner text.
 */
@Composable
fun UnifiedIntelligenceSummaryCard(
    profile: UnifiedLearnerProfile,
    toneCounts: TranslationToneCounts,
    weeklyIndependentEvents: Int,
    modifier: Modifier = Modifier
) {
    Card(
        shape = BhashaShapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("unified_intelligence_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EvidenceIndependentBg
                ) {
                    Icon(
                        imageVector = Icons.Default.Insights,
                        contentDescription = null,
                        tint = EvidenceIndependent,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(16.dp)
                    )
                }
                Column {
                    Text(
                        text = "Unified Learner Profile",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Focus: ${profile.primaryFocusArea}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = BhashaShapes.medium,
                    color = EvidenceIndependentBg,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("unified_weekly_independent_tile")
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "$weeklyIndependentEvents",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = EvidenceIndependent
                        )
                        Text("Weekly independent", fontSize = 10.sp, color = EvidenceIndependent)
                    }
                }
                Surface(
                    shape = BhashaShapes.medium,
                    color = EvidenceGuidedBg,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "${profile.weeklyCompletedLoops}/${profile.weeklyGoalLoops}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = EvidenceGuided
                        )
                        Text("Weekly loops", fontSize = 10.sp, color = EvidenceGuided)
                    }
                }
                Surface(
                    shape = BhashaShapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "${toneCounts.total}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("Translations", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Text(
                text = "North Star: Weekly independent communication demonstrations (${profile.totalIndependentDemonstrations} total lifetime; guided turns are counted separately).",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (toneCounts.total > 0) {
                Text(
                    text = "Recent register mix: ${toneCounts.formal} Formal · ${toneCounts.neutral} Neutral · ${toneCounts.casual} Casual",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Translate or complete a practice loop to sharpen personalized recommendations across Tutor and Practice Studio.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

