package com.example.banglatranslator.ui.components.intelligence

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.intelligence.ErrorDiagnosisCategory
import com.example.banglatranslator.data.intelligence.LearningPlanGoal
import com.example.banglatranslator.data.intelligence.PersonalLearningPlanGenerator
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.EvidenceIndependent
import com.example.banglatranslator.ui.theme.EvidenceIndependentBg

/**
 * Interactive 7-day Personal Learning Plan card displayed inside AI Tutor -> Profile.
 * Dynamically adapts its weekly focus based on goal, daily time, recurring errors, and guided turns.
 */
@Composable
fun PersonalLearningPlanCard(
    recurringErrorCount: Int,
    guidedTurnCount: Int,
    modifier: Modifier = Modifier
) {
    var selectedGoal by remember { mutableStateOf(LearningPlanGoal.PROFESSIONAL) }
    var selectedMinutes by remember { mutableIntStateOf(15) }

    val plan = remember(selectedGoal, selectedMinutes, recurringErrorCount, guidedTurnCount) {
        PersonalLearningPlanGenerator.generate(
            goal = selectedGoal,
            dailyMinutes = selectedMinutes,
            recurringErrorCount = recurringErrorCount,
            guidedTurnCount = guidedTurnCount
        )
    }

    Card(
        shape = BhashaShapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("personal_learning_plan_card")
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
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Personal Learning Plan",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = plan.adaptationNote,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LearningPlanGoal.entries.forEach { goal ->
                    FilterChip(
                        selected = selectedGoal == goal,
                        onClick = { selectedGoal = goal },
                        label = { Text(goal.label, fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("plan_goal_${goal.name.lowercase()}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PersonalLearningPlanGenerator.supportedDailyMinutes.forEach { mins ->
                    FilterChip(
                        selected = selectedMinutes == mins,
                        onClick = { selectedMinutes = mins },
                        label = { Text("${mins}m", fontSize = 11.sp) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("plan_minutes_$mins")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    plan.days.forEachIndexed { index, item ->
                        if (index > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.dayName.take(3).uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(34.dp)
                            )
                            Text(
                                text = item.activityTitle,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EvidenceIndependentBg.copy(alpha = 0.75f)
                            ) {
                                Text(
                                    text = "${item.focusTag} · ${item.durationMinutes}m",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EvidenceIndependent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
 * Filter chips grouping tutor corrections by error category (Grammar, Word choice,
 * Sentence structure, Tone & register, Pronunciation, Listening).
 */
@Composable
fun ErrorDiagnosisCategoryBar(
    counts: Map<ErrorDiagnosisCategory, Int>,
    selectedCategory: ErrorDiagnosisCategory?,
    onSelectCategory: (ErrorDiagnosisCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val total = counts.values.sum()
    if (total == 0) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilterChip(
            selected = selectedCategory == null,
            onClick = { onSelectCategory(null) },
            label = { Text("All types ($total)", fontSize = 11.sp) },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("error_cat_all")
        )
        ErrorDiagnosisCategory.entries.forEach { category ->
            val count = counts[category] ?: 0
            if (count > 0) {
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onSelectCategory(category) },
                    label = { Text("${category.label} ($count)", fontSize = 11.sp) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("error_cat_${category.name.lowercase()}")
                )
            }
        }
    }
}
