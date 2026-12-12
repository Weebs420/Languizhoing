package com.example.banglatranslator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.model.EvaluationMatchSnapshot
import com.example.banglatranslator.model.ExecutionPreviewSnapshot
import com.example.banglatranslator.model.Tone

/**
 * Zero-jargon Pre-Translation Live Execution Plan & Tone Preview Pill.
 * Shows the active translation route, selected social register, delivery mode,
 * and an optional 1-tap tone suggestion if input cues indicate a register mismatch.
 */
@Composable
fun ExecutionPreviewPill(
    preview: ExecutionPreviewSnapshot,
    themePrimary: Color,
    themeDark: Color,
    onApplySuggestedTone: (Tone) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("execution_preview_pill"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        contentDescription = "Translation preview settings",
                        tint = themePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${preview.routeSummary} · ${preview.toneSummary}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (preview.hasInput) {
                                "Ready via ${preview.deliveryModeLabel}"
                            } else {
                                "Mode: ${preview.deliveryModeLabel} · Type or pick a sample above"
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = preview.suggestedTone != null && preview.suggestedToneCue != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val targetTone = preview.suggestedTone
                val cueText = preview.suggestedToneCue
                if (targetTone != null && cueText != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onApplySuggestedTone(targetTone) }
                            .testTag("execution_tone_nudge_btn"),
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFD54F).copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TipsAndUpdates,
                                contentDescription = "Tone suggestion",
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = cueText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = themeDark,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Apply",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = themePrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Zero-jargon Post-Translation Goal-Match & Check Strip.
 * Helps users verify register alignment, inspect literal/cultural cues,
 * confirm intent fit, or compare an alternate tone in one tap.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalMatchCheckStrip(
    evaluation: EvaluationMatchSnapshot,
    themePrimary: Color,
    themeDark: Color,
    onConfirmGoalMatch: () -> Unit,
    onCompareAlternateTone: (Tone) -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (evaluation.isGoalConfirmed) {
        themePrimary.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }
    val borderColor = if (evaluation.isGoalConfirmed) {
        themePrimary.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("goal_match_check_strip"),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (evaluation.isGoalConfirmed) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.AutoAwesome
                    },
                    contentDescription = "Intent check summary",
                    tint = themePrimary,
                    modifier = Modifier.size(16.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = evaluation.headline,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (evaluation.isGoalConfirmed) themeDark else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${evaluation.registerDetail} · ${evaluation.nuanceDetail}",
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onConfirmGoalMatch,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (evaluation.isGoalConfirmed) {
                            themePrimary
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (evaluation.isGoalConfirmed) {
                            Color.White
                        } else {
                            themeDark
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (evaluation.isGoalConfirmed) themePrimary else themePrimary.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("goal_confirm_match_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (evaluation.isGoalConfirmed) "Goal Matched" else "Fits My Intent",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = { onCompareAlternateTone(evaluation.alternateTone) },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("goal_compare_tone_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.CompareArrows,
                        contentDescription = null,
                        tint = themePrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = evaluation.alternateToneLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
