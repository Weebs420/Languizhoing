package com.example.banglatranslator.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.communication.CommunicationAcademyRepository
import com.example.banglatranslator.model.communication.PracticeMode
import com.example.banglatranslator.model.communication.QuestionEvaluationResult
import com.example.banglatranslator.ui.components.communication.EvidenceBadge
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.BhashaSpacing
import com.example.banglatranslator.ui.theme.EvidenceGuided
import com.example.banglatranslator.ui.theme.EvidenceGuidedBg
import com.example.banglatranslator.ui.theme.StatusCaution
import com.example.banglatranslator.ui.theme.StatusCautionBg
import com.example.banglatranslator.ui.theme.StatusStrong
import com.example.banglatranslator.ui.theme.StatusStrongBg

/**
 * Question Builder:
 * Practice open-ended, clarification, follow-up, reflective, and polite embedded questions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionBuilderContent(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        CommunicationAcademyRepository.init(context)
    }

    val exercises = CommunicationAcademyRepository.questionExercises
    var selectedIndex by remember { mutableIntStateOf(0) }
    val exercise = exercises[selectedIndex]

    var draftQuestion by remember(exercise.id) { mutableStateOf("") }
    var showHint by remember(exercise.id) { mutableStateOf(false) }
    var evaluation by remember(exercise.id) { mutableStateOf<QuestionEvaluationResult?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(BhashaSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                exercises.forEachIndexed { idx, item ->
                    FilterChip(
                        selected = selectedIndex == idx,
                        onClick = { selectedIndex = idx },
                        label = { Text(item.targetSkill.label, fontSize = 12.sp) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("question_chip_${item.id}")
                    )
                }
            }
        }

        item {
            Card(
                shape = BhashaShapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(BhashaSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = exercise.situationContext,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = exercise.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = BhashaShapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "\"${exercise.speakerLine}\"",
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text(
                        text = "Your task: ${exercise.instruction}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            AnimatedVisibility(visible = showHint) {
                Surface(
                    shape = BhashaShapes.medium,
                    color = EvidenceGuidedBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("question_hint_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = EvidenceGuided, modifier = Modifier.size(18.dp))
                        Column {
                            Text(
                                text = "Guided hint (marks Guided evidence)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EvidenceGuided
                            )
                            Text(
                                text = exercise.guidedHint,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        item {
            evaluation?.let { result ->
                Card(
                    shape = BhashaShapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("question_evaluation_card")
                ) {
                    Column(
                        modifier = Modifier.padding(BhashaSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Question Evaluation",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            EvidenceBadge(evidence = result.evidence)
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            QuestionCheckPill("Question", result.isQuestionForm)
                            QuestionCheckPill("Open-ended", result.isOpenEnded)
                            QuestionCheckPill("Polite", result.isPoliteOrEmbedded)
                            QuestionCheckPill("Relevant", result.isRelevant)
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                        Text(
                            text = "What you did well",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusStrong
                        )
                        Text(text = result.whatWasDoneWell, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)

                        Text(
                            text = "One improvement to try",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(text = result.oneImprovement, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)

                        Text(
                            text = "Grammar: ${result.grammarNote}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Naturalness: ${result.naturalnessNote}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            shape = BhashaShapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Multiple valid natural examples",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                result.improvedExamples.forEach { sample ->
                                    Text(
                                        text = "• \"$sample\"",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    evaluation = null
                                    draftQuestion = ""
                                    showHint = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                                shape = BhashaShapes.medium
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Try Again")
                            }
                            Button(
                                onClick = {
                                    selectedIndex = (selectedIndex + 1) % exercises.size
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("question_next_exercise_btn"),
                                shape = BhashaShapes.medium
                            ) {
                                Text("Next Prompt")
                            }
                        }
                    }
                }
            } ?: Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showHint = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("question_hint_btn"),
                    shape = BhashaShapes.medium
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (showHint) "Hint shown (Guided)" else "Need a hint (marks Guided)", fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = draftQuestion,
                    onValueChange = { draftQuestion = it },
                    label = { Text("Write your question here") },
                    minLines = 2,
                    maxLines = 4,
                    shape = BhashaShapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("question_builder_input")
                )

                Button(
                    onClick = {
                        val result = CommunicationAcademyRepository.evaluateQuestionLocally(
                            exercise = exercise,
                            learnerInput = draftQuestion,
                            hintUsed = showHint
                        )
                        evaluation = result
                        CommunicationAcademyRepository.recordLearningLoopCompleted(
                            mode = PracticeMode.QUESTION_BUILDER,
                            scenarioCategory = exercise.targetSkill.name.lowercase(),
                            difficultyHint = "mixed",
                            turnCount = 1,
                            assistedAttempts = if (showHint) 1 else 0
                        )
                    },
                    enabled = draftQuestion.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("question_evaluate_btn"),
                    shape = BhashaShapes.medium
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Evaluate My Question", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun QuestionCheckPill(label: String, passed: Boolean) {
    val fg = if (passed) StatusStrong else StatusCaution
    val bg = if (passed) StatusStrongBg else StatusCautionBg
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (passed) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            }
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = fg)
        }
    }
}
