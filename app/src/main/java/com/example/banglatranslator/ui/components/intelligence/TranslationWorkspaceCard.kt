package com.example.banglatranslator.ui.components.intelligence

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.intelligence.ChallengeEvaluation
import com.example.banglatranslator.data.intelligence.TranslationWorkspaceEnricher
import com.example.banglatranslator.data.intelligence.TranslationWorkspaceInsight
import com.example.banglatranslator.model.intelligence.TranslationConfidenceLevel
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.ui.components.communication.EvidenceBadge
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.EvidenceGuidedBg
import com.example.banglatranslator.ui.theme.EvidenceIndependent
import com.example.banglatranslator.ui.theme.EvidenceIndependentBg
import com.example.banglatranslator.ui.theme.StatusCaution
import com.example.banglatranslator.ui.theme.StatusCautionBg
import com.example.banglatranslator.ui.theme.StatusStrong
import com.example.banglatranslator.ui.theme.StatusStrongBg

/**
 * Progressive-disclosure "Explore this sentence" workspace inside the Translate result card:
 * 0 = Register Alternatives (Formal / Neutral / Casual + TTS)
 * 1 = Key Word & 3 Contextual Expressions (1-tap Save to Vocab)
 * 2 = Short Mini-Dialogue (TTS playback)
 * 3 = Independent Response Challenge (separates Guided vs Independent evidence)
 */
@Composable
fun TranslationWorkspaceCard(
    insight: TranslationWorkspaceInsight,
    isExpressionSaved: (String) -> Boolean,
    onSaveExpression: (phrase: String, banglaMeaning: String, example: String) -> Unit,
    onSpeakLine: (String) -> Unit,
    onChallengeEvaluated: (ChallengeEvaluation) -> Unit,
    onOpenGuide: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember(insight.naturalTranslation) { mutableStateOf(true) }
    var selectedTab by remember(insight.naturalTranslation) { mutableIntStateOf(0) }
    var challengeDraft by remember(insight.naturalTranslation) { mutableStateOf("") }
    var showHint by remember(insight.naturalTranslation) { mutableStateOf(false) }
    var challengeResult by remember(insight.naturalTranslation) { mutableStateOf<ChallengeEvaluation?>(null) }

    Card(
        shape = BhashaShapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("translation_workspace_card")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Explore this sentence",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Alternatives • Key word • Dialogue • Challenge",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("workspace_expand_toggle")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse sentence exploration" else "Expand sentence exploration"
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Honest Confidence & Limitations banner (no fabricated numeric %)
                    val conf = insight.confidence
                    val confBg = when (conf.level) {
                        TranslationConfidenceLevel.HIGH -> StatusStrongBg.copy(alpha = 0.6f)
                        TranslationConfidenceLevel.MODERATE -> EvidenceGuidedBg.copy(alpha = 0.55f)
                        TranslationConfidenceLevel.NEEDS_CONTEXT -> StatusCautionBg.copy(alpha = 0.7f)
                    }
                    val confFg = when (conf.level) {
                        TranslationConfidenceLevel.HIGH -> StatusStrong
                        TranslationConfidenceLevel.MODERATE -> MaterialTheme.colorScheme.primary
                        TranslationConfidenceLevel.NEEDS_CONTEXT -> StatusCaution
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = confBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("workspace_confidence_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = confFg,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = conf.level.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = confFg
                                )
                            }
                            Text(
                                text = conf.summary,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            conf.limitations.take(2).forEach { note ->
                                Text(
                                    text = "• $note",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Contextual Spoken & Grammar Guide link (honorifics, Sadhu, regional)
                    insight.guideReference?.let { ref ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("workspace_guide_link_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${ref.badge} • ${ref.title}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = ref.detail,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (onOpenGuide != null) {
                                    TextButton(
                                        onClick = onOpenGuide,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("workspace_open_guide_btn")
                                    ) {
                                        Text("Guide", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val tabs = listOf("Tones", "Word", "Talk", "Try")
                        tabs.forEachIndexed { index, label ->
                            FilterChip(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                label = { Text(label, fontSize = 11.sp, maxLines = 1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("workspace_tab_${label.lowercase()}")
                            )
                        }
                    }

                    when (selectedTab) {
                        0 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                insight.alternatives.forEach { alt ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = alt.label.uppercase(),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = alt.sentence,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            IconButton(
                                                onClick = { onSpeakLine(alt.sentence) },
                                                modifier = Modifier.testTag("workspace_listen_tone_${alt.tone.name.lowercase()}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.VolumeUp,
                                                    contentDescription = "Listen to ${alt.label} version",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = EvidenceIndependentBg.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "KEY EXPRESSION · ${insight.keyWord.word}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EvidenceIndependent
                                        )
                                        Text(
                                            text = "${insight.keyWord.meaning} (${insight.keyWord.banglaHint})",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = insight.keyWord.usageNote,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = "3 Contextual Expressions",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                insight.contextualExpressions.forEachIndexed { index, expr ->
                                    val saved = isExpressionSaved(expr.phrase)
                                    if (index > 0) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = expr.phrase,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${expr.registerLabel} · ${expr.banglaMeaning}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (!saved) {
                                                    onSaveExpression(
                                                        expr.phrase,
                                                        expr.banglaMeaning,
                                                        insight.naturalTranslation
                                                    )
                                                }
                                            },
                                            modifier = Modifier.testTag("workspace_save_expr_$index")
                                        ) {
                                            Icon(
                                                imageVector = if (saved) Icons.Default.BookmarkAdded else Icons.Default.BookmarkAdd,
                                                contentDescription = if (saved) "Expression saved" else "Save expression to Vocab",
                                                tint = if (saved) EvidenceIndependent else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                insight.miniDialogue.forEachIndexed { idx, line ->
                                    val isUser = line.speaker.equals("You", ignoreCase = true)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isUser) EvidenceIndependentBg.copy(alpha = 0.55f) else EvidenceGuidedBg.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ChatBubbleOutline,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = line.speaker.uppercase(),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = line.line,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            IconButton(
                                                onClick = { onSpeakLine(line.line) },
                                                modifier = Modifier.testTag("workspace_listen_dialogue_$idx")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.VolumeUp,
                                                    contentDescription = "Listen to ${line.speaker}",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Independent Response Challenge",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = insight.challengePrompt,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = challengeDraft,
                                    onValueChange = { challengeDraft = it },
                                    placeholder = { Text("Write your own English sentence...") },
                                    minLines = 2,
                                    maxLines = 3,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("workspace_challenge_input")
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showHint = true },
                                        shape = BhashaShapes.medium,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("workspace_challenge_hint_btn")
                                    ) {
                                        Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (showHint) "Hint shown" else "Show hint", fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = {
                                            val eval = TranslationWorkspaceEnricher.evaluateChallenge(
                                                insight = insight,
                                                learnerSentence = challengeDraft,
                                                hintUsed = showHint
                                            )
                                            challengeResult = eval
                                            onChallengeEvaluated(eval)
                                        },
                                        enabled = challengeDraft.isNotBlank(),
                                        shape = BhashaShapes.medium,
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .heightIn(min = 48.dp)
                                            .testTag("workspace_challenge_submit_btn")
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Check answer", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                AnimatedVisibility(visible = showHint) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = EvidenceGuidedBg.copy(alpha = 0.6f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Hint (marks this try as Guided): ${insight.challengeHint}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(9.dp)
                                        )
                                    }
                                }

                                challengeResult?.let { result ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (result.passed) StatusStrongBg else StatusCautionBg,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("workspace_challenge_feedback")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = result.title,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (result.passed) StatusStrong else StatusCaution
                                                )
                                                EvidenceBadge(evidence = result.evidence)
                                            }
                                            Text(
                                                text = result.explanation,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Example: ${result.suggestion}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
