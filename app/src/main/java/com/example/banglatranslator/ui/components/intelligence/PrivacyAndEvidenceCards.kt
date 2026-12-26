package com.example.banglatranslator.ui.components.intelligence

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.model.intelligence.UnifiedLearnerProfile
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.EvidenceGuidedBg
import com.example.banglatranslator.ui.theme.EvidenceIndependent
import com.example.banglatranslator.ui.theme.EvidenceIndependentBg
import com.example.banglatranslator.ui.theme.StatusStrong
import com.example.banglatranslator.ui.theme.StatusStrongBg

/**
 * Separates Activity, Skill Evidence, and Mastery visually so learners see real,
 * specific progress without misleading fluency percentages.
 */
@Composable
fun SkillEvidenceTimelineCard(
    profile: UnifiedLearnerProfile,
    modifier: Modifier = Modifier
) {
    val milestones = buildList {
        if (profile.totalGuidedTurns > 0) {
            add("Guided practice started · ${profile.totalGuidedTurns} assisted ${if (profile.totalGuidedTurns == 1) "turn" else "turns"}")
        }
        if (profile.totalIndependentDemonstrations > 0) {
            add("Independent responses · ${profile.totalIndependentDemonstrations} completed without hints")
        }
        if (profile.scenariosDemonstrated > 0) {
            add("Scenarios demonstrated · ${profile.scenariosDemonstrated} across varied situations")
        }
        if (profile.weeklyCompletedLoops > 0) {
            add("Weekly loops · ${profile.weeklyCompletedLoops} / ${profile.weeklyGoalLoops} finished")
        }
    }

    Card(
        shape = BhashaShapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("skill_evidence_timeline_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Timeline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = "Evidence & Progress Milestones",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Activity ≠ skill evidence ≠ independent mastery",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EvidenceTierPill(
                    label = "Guided",
                    value = "${profile.totalGuidedTurns}",
                    bg = EvidenceGuidedBg,
                    fg = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                EvidenceTierPill(
                    label = "Independent",
                    value = "${profile.totalIndependentDemonstrations}",
                    bg = EvidenceIndependentBg,
                    fg = EvidenceIndependent,
                    modifier = Modifier.weight(1f)
                )
                EvidenceTierPill(
                    label = "Demonstrated",
                    value = "${profile.scenariosDemonstrated}",
                    bg = StatusStrongBg,
                    fg = StatusStrong,
                    modifier = Modifier.weight(1f)
                )
            }

            if (milestones.isEmpty()) {
                Text(
                    text = "Complete your first roleplay, listening exercise, or unassisted challenge to begin recording skill evidence.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    milestones.forEach { item ->
                        Text(
                            text = "• $item",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EvidenceTierPill(
    label: String,
    value: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg.copy(alpha = 0.7f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = fg)
            Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Plain-language Privacy & AI Limitations Center exposing real active safeguards
 * without adding non-functional placeholder controls.
 */
@Composable
fun PrivacyAndTransparencyCard(
    cloudSyncSignedIn: Boolean,
    modifier: Modifier = Modifier,
    onOpenPrivacyCenter: (() -> Unit)? = null
) {
    Card(
        shape = BhashaShapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("privacy_transparency_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Privacy & AI Transparency",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            PrivacyStatusRow(label = "Local learning data", status = "Enabled · on device")
            PrivacyStatusRow(
                label = "Optional cloud sync",
                status = if (cloudSyncSignedIn) "Connected" else "Local-only"
            )
            PrivacyStatusRow(label = "Coach Assist sharing", status = "Consent required · summary only")

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "AI-generated explanations may occasionally contain mistakes. Verify important usage with trusted materials or a qualified teacher.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                    Text(
                        text = "Speech recognition can misinterpret words due to background noise, accents, or microphone quality.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                }
            }

            if (onOpenPrivacyCenter != null) {
                OutlinedButton(
                    onClick = onOpenPrivacyCenter,
                    shape = BhashaShapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_privacy_center_btn")
                ) {
                    Text("Open Privacy Center", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun PrivacyStatusRow(label: String, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
        Text(
            text = status,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
