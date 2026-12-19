package com.example.banglatranslator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.NotificationsPaused
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.model.ContextualCheckInOption
import com.example.banglatranslator.model.ContextualCheckInPrompt
import com.example.banglatranslator.model.ContextualWrapUpStage
import com.example.banglatranslator.model.SessionWorkflowSummary
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

/**
 * Unobtrusive inline check-in card for Translator and Phrasebook real-world tasks.
 * Explains plainly what is happening and what helps, lets users optionally add
 * external-app context or an open-ended "why" note, and offers "Not now" or "Busy now".
 */
@Composable
fun ContextualCheckInCard(
    prompt: ContextualCheckInPrompt,
    onSelectOption: (option: ContextualCheckInOption, selectedApp: String?, openEndedNote: String) -> Unit,
    onSkipOnce: () -> Unit,
    onPauseBusyNow: () -> Unit,
    themePrimary: Color = TealPrimary,
    themeDark: Color = TealDark,
    modifier: Modifier = Modifier
) {
    var selectedAppChip by remember(prompt.momentType, prompt.contextSnippet) { mutableStateOf<String?>(null) }
    var showOpenEndedField by remember(prompt.momentType, prompt.contextSnippet) { mutableStateOf(false) }
    var openEndedNote by remember(prompt.momentType, prompt.contextSnippet) { mutableStateOf("") }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("contextual_checkin_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f)
        ),
        border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = "Optional feedback check-in",
                    tint = themePrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = prompt.headerLabel.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = themePrimary
                )
            }

            Text(
                text = prompt.expectationNotice,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = prompt.question,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Optional external-resource quick tags ("where are you using this?")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                prompt.externalAppChips.forEach { appLabel ->
                    val isSelected = selectedAppChip == appLabel
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedAppChip = if (isSelected) null else appLabel
                        },
                        label = {
                            Text(
                                text = appLabel,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = themePrimary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .testTag("checkin_app_chip_${appLabel.lowercase().replace(" ", "_").replace("/", "_")}")
                    )
                }

                FilterChip(
                    selected = showOpenEndedField,
                    onClick = { showOpenEndedField = !showOpenEndedField },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Add open-ended note",
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (showOpenEndedField) "Hide note" else "Add why note",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = themeDark,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .testTag("checkin_toggle_open_note_btn")
                )
            }

            AnimatedVisibility(
                visible = showOpenEndedField,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                OutlinedTextField(
                    value = openEndedNote,
                    onValueChange = { openEndedNote = it },
                    placeholder = {
                        Text(
                            text = prompt.openEndedPlaceholder,
                            fontSize = 12.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkin_open_ended_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                prompt.options.forEach { option ->
                    OutlinedButton(
                        onClick = { onSelectOption(option, selectedAppChip, openEndedNote) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = themeDark
                        ),
                        border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .testTag("checkin_option_${option.id}")
                    ) {
                        Text(
                            text = option.label,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onSkipOnce,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .testTag("checkin_not_now_btn")
                ) {
                    Text(
                        text = "Not now",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onPauseBusyNow,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .testTag("checkin_busy_now_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsPaused,
                        contentDescription = "Pause check-ins while busy",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Busy now · Pause",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * Deferred session-end recap card surfaced only after several natural actions.
 * Summarizes what Bhasha AI observed in plain language and lets the learner
 * confirm ("Looks right") or clarify/correct any misunderstanding.
 */
@Composable
fun DeferredWorkflowSummaryCard(
    summary: SessionWorkflowSummary,
    onConfirmSummary: () -> Unit,
    onSubmitCorrection: (String) -> Unit,
    onDismiss: () -> Unit,
    onPauseBusyNow: () -> Unit,
    themePrimary: Color = TealPrimary,
    themeDark: Color = TealDark,
    modifier: Modifier = Modifier
) {
    var isEditingClarification by remember { mutableStateOf(false) }
    var clarificationText by remember { mutableStateOf("") }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("deferred_workflow_summary_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
        ),
        border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Summarize,
                    contentDescription = "Session recap",
                    tint = themePrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "SESSION RECAP · OPTIONAL",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = themePrimary
                )
            }

            if (summary.stage == ContextualWrapUpStage.CONFIRMED || summary.stage == ContextualWrapUpStage.CORRECTED) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircleOutline,
                        contentDescription = "Saved",
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (summary.stage == ContextualWrapUpStage.CONFIRMED) {
                            "Thanks for confirming! That helps keep our flows natural."
                        } else {
                            "Clarification saved — thanks for helping us get your workflow right!"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("wrapup_done_dismiss_btn")
                ) {
                    Text("Done", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Text(
                    text = summary.headline,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = summary.observedStepsSummary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = summary.variationsAndToolsNote,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AnimatedVisibility(
                    visible = isEditingClarification,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = clarificationText,
                            onValueChange = { clarificationText = it },
                            placeholder = {
                                Text(
                                    text = "Clarify what we missed or which app you actually used…",
                                    fontSize = 12.sp
                                )
                            },
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wrapup_clarification_input")
                        )
                        Button(
                            onClick = { onSubmitCorrection(clarificationText) },
                            enabled = clarificationText.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = themePrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("wrapup_save_clarification_btn")
                        ) {
                            Text("Save clarification", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (!isEditingClarification) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onConfirmSummary,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = themePrimary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .testTag("wrapup_looks_right_btn")
                        ) {
                            Text("Looks right", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { isEditingClarification = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = themeDark
                            ),
                            border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .testTag("wrapup_clarify_btn")
                        ) {
                            Text("Clarify / Edit", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .testTag("wrapup_skip_btn")
                    ) {
                        Text("Dismiss", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(
                        onClick = onPauseBusyNow,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .testTag("wrapup_busy_now_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsPaused,
                            contentDescription = "Pause check-ins while busy",
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Busy now · Pause", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

/**
 * Quiet status indicator displayed only when the user has tapped "Busy now",
 * giving them 1-tap control to resume optional check-ins whenever ready.
 */
@Composable
fun CheckInsPausedStatusPill(
    onResumeClick: () -> Unit,
    themePrimary: Color = TealPrimary,
    themeDark: Color = TealDark,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onResumeClick() }
            .testTag("checkin_resume_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsPaused,
                    contentDescription = "Quick check-ins are paused",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Quick check-ins paused so you can focus",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircleOutline,
                    contentDescription = "Resume optional check-ins",
                    tint = themePrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Resume",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeDark
                )
            }
        }
    }
}
