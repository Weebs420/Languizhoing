package com.example.banglatranslator.ui.screens

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.VocabularyRepository
import com.example.banglatranslator.data.communication.CommunicationRepository
import com.example.banglatranslator.model.communication.CommunicationFeedback
import com.example.banglatranslator.model.communication.CommunicationScenario
import com.example.banglatranslator.model.communication.CompletedTurnRecord
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.ui.components.communication.CommunicationFeedbackCard
import com.example.banglatranslator.ui.components.communication.ListenPromptBubble
import com.example.banglatranslator.ui.components.communication.TurnProgressStepper
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.BhashaSpacing
import com.example.banglatranslator.ui.theme.EvidenceGuided
import com.example.banglatranslator.ui.theme.EvidenceGuidedBg
import com.example.banglatranslator.ui.theme.EvidenceIndependent
import com.example.banglatranslator.ui.theme.EvidenceIndependentBg
import com.example.banglatranslator.ui.theme.StatusCaution
import com.example.banglatranslator.ui.theme.StatusCautionBg
import com.example.banglatranslator.ui.theme.StatusStrong
import com.example.banglatranslator.ui.theme.StatusStrongBg
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConversationSimulatorScreen(
    scenario: CommunicationScenario,
    onBack: () -> Unit,
    onPracticeAnother: () -> Unit,
    modifier: Modifier = Modifier,
    targetPhrase: String? = null
) {
    val context = LocalContext.current
    var currentTurnIndex by remember(scenario.id) { mutableIntStateOf(0) }
    var hideTranscript by remember(scenario.id, currentTurnIndex) { mutableStateOf(false) }
    var showHint by remember(scenario.id, currentTurnIndex) { mutableStateOf(false) }
    var selectedChoiceId by remember(scenario.id, currentTurnIndex) { mutableStateOf<String?>(null) }
    var replyDraft by remember(scenario.id, currentTurnIndex) { mutableStateOf("") }
    var currentFeedback by remember(scenario.id, currentTurnIndex) { mutableStateOf<CommunicationFeedback?>(null) }
    var isSessionComplete by remember(scenario.id) { mutableStateOf(false) }
    var selectedReflectionTag by remember(scenario.id) { mutableStateOf<String?>(null) }
    val completedTurns = remember(scenario.id) { mutableStateListOf<CompletedTurnRecord>() }
    val savedPhraseKeys = remember(scenario.id) { mutableStateMapOf<String, Boolean>() }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        runCatching {
            engine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    engine?.language = Locale.US
                    ttsReady = true
                }
            }
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching { tts?.stop(); tts?.shutdown() }
        }
    }
    LaunchedEffect(Unit) {
        VocabularyRepository.init(context)
        CommunicationRepository.init(context)
    }

    val speakText: (String) -> Unit = { line ->
        if (ttsReady && tts != null) {
            runCatching {
                tts.speak(line, TextToSpeech.QUEUE_FLUSH, null, "bhasha_sim_${System.currentTimeMillis()}")
            }
        } else {
            Toast.makeText(context, "Audio playback unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler { onBack() }

    val turn = scenario.turns.getOrNull(currentTurnIndex)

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("simulator_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Practice Hub",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = scenario.title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${scenario.tone.label} • ${scenario.frameworkLevelLabel}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = BhashaSpacing.lg, vertical = BhashaSpacing.md),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!targetPhrase.isNullOrBlank() && !isSessionComplete && turn != null) {
                Surface(
                    shape = BhashaShapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("simulator_target_phrase_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Try using this phrase",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "\"$targetPhrase\"",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (isSessionComplete || turn == null) {
                // Session Recap Screen
                val independentCount = completedTurns.count { it.feedback.evidence == LearningEvidence.INDEPENDENT }
                val guidedCount = completedTurns.count { it.feedback.evidence == LearningEvidence.HINTED }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("simulator_recap_card"),
                    shape = BhashaShapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(BhashaSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = StatusStrong,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = "Session Complete",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${completedTurns.size}/${scenario.turns.size} turns practiced",
                                    fontSize = 12.sp,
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
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "$independentCount",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EvidenceIndependent
                                    )
                                    Text(
                                        text = "Independent turns",
                                        fontSize = 11.sp,
                                        color = EvidenceIndependent
                                    )
                                }
                            }
                            Surface(
                                shape = BhashaShapes.medium,
                                color = EvidenceGuidedBg,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "$guidedCount",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EvidenceGuided
                                    )
                                    Text(
                                        text = "Guided (hint used)",
                                        fontSize = 11.sp,
                                        color = EvidenceGuided
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Optional reflection: What felt hardest in this chat?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Tone", "Listening", "Finding words", "Clear next step").forEach { tag ->
                                FilterChip(
                                    selected = selectedReflectionTag == tag,
                                    onClick = { selectedReflectionTag = tag },
                                    label = { Text(tag, fontSize = 12.sp) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }

                if (scenario.keyPhrases.isNotEmpty()) {
                    Text(
                        text = "Key phrases to remember",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    scenario.keyPhrases.forEachIndexed { idx, kp ->
                        val isSaved = savedPhraseKeys[kp.phrase] == true || VocabularyRepository.isWordSaved(kp.phrase)
                        Card(
                            shape = BhashaShapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = kp.phrase,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = kp.banglaMeaning,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val added = VocabularyRepository.saveWord(
                                            word = kp.phrase,
                                            meaning = kp.banglaMeaning,
                                            example = kp.exampleUsage,
                                            pos = "phrase"
                                        )
                                        savedPhraseKeys[kp.phrase] = true
                                        Toast.makeText(
                                            context,
                                            if (added) "Saved to Vocab!" else "Already in Vocab",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.testTag("recap_save_phrase_btn_$idx")
                                ) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Default.BookmarkAdded else Icons.Default.BookmarkAdd,
                                        contentDescription = if (isSaved) "Phrase saved" else "Save phrase to Vocabulary",
                                        tint = if (isSaved) StatusStrong else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPracticeAnother,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("simulator_practice_another_btn"),
                        shape = BhashaShapes.medium
                    ) {
                        Text("Practice Another")
                    }
                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("simulator_done_btn"),
                        shape = BhashaShapes.medium
                    ) {
                        Text("Done")
                    }
                }
            } else {
                // Active Turn
                TurnProgressStepper(
                    currentStep = currentTurnIndex + 1,
                    totalSteps = scenario.turns.size,
                    goalText = turn.goalHint
                )

                ListenPromptBubble(
                    speakerName = turn.speakerName,
                    speakerLine = turn.speakerLine,
                    hideTranscript = hideTranscript,
                    onToggleTranscript = { hideTranscript = !hideTranscript },
                    onPlayAudio = { speakText(turn.speakerLine) }
                )

                // Optional Empathy Choice Warm-up
                if (turn.empathyChoiceOptions.isNotEmpty() && currentFeedback == null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = BhashaShapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Quick Empathy Check — which response listens best?",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            turn.empathyChoiceOptions.forEach { option ->
                                val isSelected = selectedChoiceId == option.id
                                val borderColor = when {
                                    isSelected && option.isStrongest -> StatusStrong
                                    isSelected -> StatusCaution
                                    else -> MaterialTheme.colorScheme.outline
                                }
                                val bgColor = when {
                                    isSelected && option.isStrongest -> StatusStrongBg.copy(alpha = 0.65f)
                                    isSelected -> StatusCautionBg.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                Surface(
                                    shape = BhashaShapes.medium,
                                    color = bgColor,
                                    border = BorderStroke(1.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(BhashaShapes.medium)
                                        .clickable {
                                            selectedChoiceId = option.id
                                            if (option.isStrongest && replyDraft.isBlank()) {
                                                // Copying sample text marks guided hint usage transparently
                                                showHint = true
                                            }
                                        }
                                        .testTag("empathy_option_${option.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "\"${option.text}\"",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isSelected) {
                                            Text(
                                                text = option.rationale,
                                                fontSize = 12.sp,
                                                color = if (option.isStrongest) StatusStrong else StatusCaution
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Hint Banner
                AnimatedVisibility(visible = showHint) {
                    Surface(
                        shape = BhashaShapes.medium,
                        color = EvidenceGuidedBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("simulator_hint_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = EvidenceGuided,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Guided hint (marks this turn as Guided)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EvidenceGuided
                                )
                                Text(
                                    text = turn.guidedHintText,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Feedback Card after submission
                currentFeedback?.let { fb ->
                    CommunicationFeedbackCard(
                        feedback = fb,
                        onPlaySuggestion = { speakText(fb.suggestedResponse) }
                    )

                    Button(
                        onClick = {
                            if (currentTurnIndex < scenario.turns.lastIndex) {
                                currentTurnIndex += 1
                            } else {
                                val indCount = completedTurns.count { it.feedback.evidence == LearningEvidence.INDEPENDENT }
                                val guidedCount = completedTurns.count { it.feedback.evidence == LearningEvidence.HINTED }
                                CommunicationRepository.recordSessionComplete(
                                    scenarioId = scenario.id,
                                    independentTurnCount = indCount,
                                    guidedTurnCount = guidedCount
                                )
                                isSessionComplete = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("simulator_next_turn_btn"),
                        shape = BhashaShapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = if (currentTurnIndex < scenario.turns.lastIndex) "Next Turn" else "Finish & Reflect",
                            fontWeight = FontWeight.Bold
                        )
                    }
                } ?: run {
                    // Self-reflection check before submitting
                    Text(
                        text = turn.reflectionCheckQuestion,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = { showHint = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("simulator_hint_btn"),
                        shape = BhashaShapes.medium
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (showHint) "Hint shown (Guided)" else "Need a hint (marks Guided)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it },
                        label = { Text("Type your response to ${turn.speakerName}") },
                        minLines = 2,
                        maxLines = 5,
                        shape = BhashaShapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("simulator_reply_input")
                    )

                    Button(
                        onClick = {
                            val fb = CommunicationRepository.evaluateReplyLocally(
                                scenario = scenario,
                                turn = turn,
                                learnerReply = replyDraft,
                                hintUsed = showHint
                            )
                            currentFeedback = fb
                            completedTurns.add(
                                CompletedTurnRecord(
                                    turnNumber = turn.turnNumber,
                                    speakerLine = turn.speakerLine,
                                    learnerReply = replyDraft.trim(),
                                    feedback = fb
                                )
                            )
                        },
                        enabled = replyDraft.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("simulator_submit_reply_btn"),
                        shape = BhashaShapes.medium
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Check Response (8 Dimensions)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
