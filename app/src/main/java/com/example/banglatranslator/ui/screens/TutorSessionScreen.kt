package com.example.banglatranslator.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.model.tutor.ObjectiveProgressState
import com.example.banglatranslator.model.tutor.TutorApiErrorKind
import com.example.banglatranslator.model.tutor.TutorAssessment
import com.example.banglatranslator.model.tutor.TutorCoachStyles
import com.example.banglatranslator.model.tutor.TutorObjectiveCatalog
import com.example.banglatranslator.model.tutor.TutorTask
import com.example.banglatranslator.ui.theme.CefrA1
import com.example.banglatranslator.ui.theme.CefrB1
import com.example.banglatranslator.ui.theme.CefrB2
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary
import com.example.banglatranslator.ui.viewmodel.TutorSessionMessageItem
import com.example.banglatranslator.ui.viewmodel.TutorViewModel

/**
 * First release English grammar learning loop:
 * Explain -> Guided Practice -> Independent Practice -> Local Room Evidence.
 * Never claims CEFR proficiency or invents mastery percentages.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorSessionScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val viewModel: TutorViewModel = viewModel(
        factory = viewModelFactory {
            initializer { TutorViewModel(context.applicationContext) }
        }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showPrivacySheet by remember { mutableStateOf(false) }
    var confirmResetDialog by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(TealDark, TealPrimary)))
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("grammar_loop_back_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to AI Tutor",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "English Grammar Loop",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Explain • Guided • Independent • Local evidence",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = { showPrivacySheet = true },
                    modifier = Modifier.testTag("grammar_loop_privacy_btn")
                ) {
                    Icon(
                        Icons.Default.Tune,
                        contentDescription = "Privacy, style, and reset controls",
                        tint = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Status banner
            AnimatedVisibility(visible = state.statusBanner != null) {
                state.statusBanner?.let { banner ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = banner,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.dismissStatusBanner() }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Dismiss status",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Objective Picker
            Text(
                text = "1. Choose Grammar Objective",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TutorObjectiveCatalog.objectives.forEach { obj ->
                    FilterChip(
                        selected = state.selectedObjectiveId == obj.id,
                        onClick = { viewModel.selectObjective(obj.id) },
                        label = { Text(obj.title, fontSize = 12.sp) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("objective_chip_${obj.id}")
                    )
                }
            }

            // Honest Progress Card (no CEFR claims or fake percentages)
            val progressColor = when (state.progress.state) {
                ObjectiveProgressState.PROVISIONALLY_DEMONSTRATED -> CefrA1
                ObjectiveProgressState.REVIEW_DUE -> CefrB1
                ObjectiveProgressState.PRACTISING -> CefrB2
                ObjectiveProgressState.NOT_ASSESSED -> MaterialTheme.colorScheme.outline
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = progressColor.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, progressColor.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("objective_progress_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Status: ${state.progress.state.label}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = progressColor
                        )
                        Text(
                            text = "Hinted: ${state.progress.hintedAttempts} • Independent: ${state.progress.independentAttempts} • Open error codes: ${state.recurringErrors.size}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = null,
                        tint = progressColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // 3-Step Deterministic Route Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val steps = listOf(
                    TutorTask.EXPLAIN to "Explain",
                    TutorTask.GUIDED_PRACTICE to "Guided",
                    TutorTask.INDEPENDENT_PRACTICE to "Independent"
                )
                steps.forEach { (task, label) ->
                    val selected = state.currentTask == task
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.advanceTask(task) },
                        label = { Text(label, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("loop_step_${task.name.lowercase()}")
                    )
                }
            }

            // Pre-send AI Consent Gate
            if (!state.consentAccepted) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tutor_consent_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = TealPrimary)
                            Text("Before you send an answer", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Only your active objective, optional level hint, recent error codes, chosen tone, and current message are sent to the HTTPS tutor endpoint. No Big Five traits or audience personas are sent.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { viewModel.acceptConsent() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("accept_tutor_consent_btn")
                        ) {
                            Text("I Understand — Enable Tutor Send", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Reviewed Local Objective Explanation & Examples
            val obj = state.activeObjective
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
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
                        Text(
                            text = obj.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                val next = if (state.explanationLanguage == "bn") "en" else "bn"
                                viewModel.setExplanationLanguage(next)
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("toggle_explanation_lang_btn")
                        ) {
                            Text(if (state.explanationLanguage == "bn") "বাংলা ON" else "EN Only", fontSize = 12.sp)
                        }
                    }
                    Text(
                        text = obj.explanationEn,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (state.explanationLanguage == "bn") {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = obj.explanationBn,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    obj.examples.forEach { (en, bn) ->
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text("• $en", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            if (state.explanationLanguage == "bn") {
                                Text("  $bn", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { viewModel.requestLiveExplanation() },
                        enabled = !state.isLoading && state.consentAccepted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("ask_live_explanation_btn")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ask Live Tutor for Extra Explanation")
                    }
                }
            }

            // Active Exercise Card
            val exercise = state.activeExercise
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f)
                ),
                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("active_exercise_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val badgeLabel = if (state.currentTask == TutorTask.INDEPENDENT_PRACTICE) {
                            "INDEPENDENT CHECK"
                        } else {
                            "GUIDED PRACTICE (HINTED)"
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = TealPrimary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = badgeLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = exercise.instruction,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp
                    )
                    if (exercise.expectedResponseForm.isNotBlank()) {
                        Text(
                            text = "Expected: ${exercise.expectedResponseForm}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (exercise.hints.isNotEmpty() && state.currentTask != TutorTask.INDEPENDENT_PRACTICE) {
                        if (state.hintRevealed) {
                            exercise.hints.forEachIndexed { idx, hint ->
                                Text(
                                    text = "Hint ${idx + 1}: $hint",
                                    fontSize = 12.sp,
                                    color = TealDark
                                )
                            }
                        } else {
                            TextButton(
                                onClick = { viewModel.revealHint() },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reveal_hint_btn")
                            ) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Show Hint (marks attempt as hinted)")
                            }
                        }
                    }
                }
            }

            // Explicit Error Recovery Card (never fakes an assessment!)
            state.lastError?.let { err ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tutor_error_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${err.code}: ${err.message}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            lineHeight = 16.sp
                        )
                        if (err.kind != TutorApiErrorKind.NOT_CONFIGURED) {
                            TextButton(
                                onClick = { viewModel.retryLastError() },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("retry_tutor_error_btn")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Retry (draft preserved)")
                            }
                        }
                    }
                }
            }

            // Session Turn Feed
            state.feed.forEach { item ->
                GrammarLoopMessageCard(item = item)
            }
        }

        // Bottom Composer
        Surface(
            tonalElevation = 3.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                state.inputValidationMessage?.let { msg ->
                    Text(
                        text = msg,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.draftInput,
                        onValueChange = { viewModel.updateDraft(it) },
                        placeholder = { Text("Type your English sentence or a question...", fontSize = 13.sp) },
                        maxLines = 3,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("grammar_loop_input")
                    )
                    Button(
                        onClick = { viewModel.submitLearnerAnswer() },
                        enabled = !state.isLoading,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("grammar_loop_send_btn")
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send answer to tutor",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPrivacySheet) {
        ModalBottomSheet(onDismissRequest = { showPrivacySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Coach Style & Privacy", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Coach style changes tone and explanation format only — never the rubric or scoring rules.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TutorCoachStyles.all.forEach { style ->
                        FilterChip(
                            selected = state.coachStyleId == style.id,
                            onClick = { viewModel.setCoachStyle(style.id) },
                            label = { Text(style.label, fontSize = 12.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Save Raw Turn History", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "When off, raw conversation text is not written to local Room history.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.historyEnabled,
                        onCheckedChange = { viewModel.setHistoryEnabled(it) },
                        modifier = Modifier.testTag("history_enabled_switch")
                    )
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.clearCurrentSession()
                            showPrivacySheet = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("clear_loop_session_btn")
                    ) {
                        Text("Clear Session")
                    }
                    Button(
                        onClick = {
                            showPrivacySheet = false
                            confirmResetDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("reset_all_loop_btn")
                    ) {
                        Text("Reset All")
                    }
                }
            }
        }
    }

    if (confirmResetDialog) {
        AlertDialog(
            onDismissRequest = { confirmResetDialog = false },
            title = { Text("Reset all local tutor records?") },
            text = { Text("This deletes all saved grammar sessions, turns, assessed attempts, and recurring error records inside a single transaction.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetAllRecords()
                        confirmResetDialog = false
                    },
                    modifier = Modifier.testTag("confirm_reset_all_loop_btn")
                ) {
                    Text("Reset All", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun GrammarLoopMessageCard(item: TutorSessionMessageItem) {
    val bgColor = if (item.isLearner) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (item.isLearner) "You (${item.task.name.lowercase().replace('_', ' ')})" else "Bhasha AI Tutor",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = item.text, fontSize = 13.sp, lineHeight = 18.sp)
            if (item.examples.isNotEmpty()) {
                item.examples.forEach { ex ->
                    Text("• $ex", fontSize = 12.sp, color = TealDark)
                }
            }
            item.assessment?.let { assessment ->
                GrammarAssessmentBlock(assessment = assessment)
            }
        }
    }
}

@Composable
private fun GrammarAssessmentBlock(assessment: TutorAssessment) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val evLabel = if (assessment.evidence == LearningEvidence.INDEPENDENT) {
                "Independent evidence"
            } else {
                "Hinted practice evidence"
            }
            Text(
                text = "Rubric Assessment • $evLabel",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TealDark
            )
            assessment.criteria.forEach { c ->
                Text(
                    text = "• ${c.criterionId}: ${c.score}/4 — \"${c.evidenceText}\"",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (assessment.feedback.isNotBlank()) {
                Text(
                    text = assessment.feedback,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            assessment.correctedAnswer?.let { corrected ->
                Text(
                    text = "Model answer: $corrected",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CefrA1
                )
            }
        }
    }
}
