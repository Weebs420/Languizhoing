package com.example.banglatranslator.ui.components.intelligence

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.intelligence.LearningPlanGoal
import com.example.banglatranslator.onboarding.LearnerOnboardingPreferences
import com.example.banglatranslator.onboarding.LearnerOnboardingStore
import com.example.banglatranslator.ui.theme.BhashaShapes

/**
 * Non-blocking, skippable 4-step learner setup sheet.
 * Every step allows skipping immediately, and choices can be updated anytime.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LearnerOnboardingSheet(
    initialPreferences: LearnerOnboardingPreferences,
    onSave: (LearnerOnboardingPreferences) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var step by remember { mutableIntStateOf(0) }
    var primaryLang by remember(initialPreferences) { mutableStateOf(initialPreferences.primaryLanguageCode) }
    var goal by remember(initialPreferences) { mutableStateOf(initialPreferences.learningGoal) }
    var targetLang by remember(initialPreferences) { mutableStateOf(initialPreferences.targetLanguageCode) }
    var dailyMinutes by remember(initialPreferences) { mutableIntStateOf(initialPreferences.dailyMinutes) }

    val totalSteps = 4

    ModalBottomSheet(
        onDismissRequest = onSkip,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier.testTag("learner_onboarding_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Step ${step + 1} of $totalSteps",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("onboarding_step_label")
                )
                IconButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag("onboarding_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close setup"
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (step + 1).toFloat() / totalSteps.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            when (step) {
                0 -> {
                    Text(
                        text = "What is your primary language?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Explanations and hints will adapt to your comfort language. You can change this anytime.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LearnerOnboardingStore.supportedPrimaryLanguages.forEach { option ->
                            FilterChip(
                                selected = primaryLang == option.code,
                                onClick = { primaryLang = option.code },
                                label = { Text(option.label) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("onboarding_primary_${option.code}")
                            )
                        }
                    }
                }

                1 -> {
                    Text(
                        text = "What is your main learning goal?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "We use this to prioritize relevant scenarios and weekly practice suggestions.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LearningPlanGoal.entries.forEach { option ->
                            FilterChip(
                                selected = goal == option,
                                onClick = { goal = option },
                                label = { Text(option.label) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("onboarding_goal_${option.name.lowercase()}")
                            )
                        }
                    }
                }

                2 -> {
                    Text(
                        text = "Which language are you practicing?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Choose your main target language for guided drills and vocabulary review.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LearnerOnboardingStore.supportedTargetLanguages.forEach { option ->
                            FilterChip(
                                selected = targetLang == option.code,
                                onClick = { targetLang = option.code },
                                label = { Text(option.label) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("onboarding_target_${option.code.lowercase().replace("-", "_")}")
                            )
                        }
                    }
                }

                3 -> {
                    Text(
                        text = "How much time do you have daily?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Short, steady sessions work best. Adjust your pace whenever your schedule changes.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LearnerOnboardingStore.supportedDailyMinutes.forEach { mins ->
                            FilterChip(
                                selected = dailyMinutes == mins,
                                onClick = { dailyMinutes = mins },
                                label = { Text("$mins min") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("onboarding_minutes_$mins")
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        shape = BhashaShapes.medium,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_back_btn")
                    ) {
                        Text("Back")
                    }
                }

                if (step < totalSteps - 1) {
                    Button(
                        onClick = { step += 1 },
                        shape = BhashaShapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_next_btn")
                    ) {
                        Text("Next", fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Button(
                        onClick = {
                            onSave(
                                LearnerOnboardingPreferences(
                                    primaryLanguageCode = primaryLang,
                                    learningGoal = goal,
                                    targetLanguageCode = targetLang,
                                    dailyMinutes = dailyMinutes,
                                    completed = true,
                                    skipped = false
                                )
                            )
                        },
                        shape = BhashaShapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_finish_btn")
                    ) {
                        Text("Start learning", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .heightIn(min = 48.dp)
                    .testTag("onboarding_skip_btn")
            ) {
                Text("Skip for now")
            }
        }
    }
}
