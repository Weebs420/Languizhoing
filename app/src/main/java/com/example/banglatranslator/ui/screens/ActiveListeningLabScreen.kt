package com.example.banglatranslator.ui.screens

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.VocabularyRepository
import com.example.banglatranslator.data.communication.CommunicationAcademyRepository
import com.example.banglatranslator.model.communication.ListeningParaphraseFeedback
import com.example.banglatranslator.model.communication.PracticeMode
import com.example.banglatranslator.ui.components.communication.EvidenceBadge
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.BhashaSpacing
import com.example.banglatranslator.ui.theme.EvidenceGuided
import com.example.banglatranslator.ui.theme.EvidenceGuidedBg
import com.example.banglatranslator.ui.theme.StatusCaution
import com.example.banglatranslator.ui.theme.StatusCautionBg
import com.example.banglatranslator.ui.theme.StatusStrong
import com.example.banglatranslator.ui.theme.StatusStrongBg
import java.util.Locale

/**
 * Active Listening Lab:
 * Adjustable speech playback speed (0.75x / 1.0x / 1.25x), Hide/Show transcript,
 * main-problem comprehension check, paraphrasing practice, and phrase saving.
 */
@Composable
fun ActiveListeningLabContent(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        CommunicationAcademyRepository.init(context)
        VocabularyRepository.init(context)
    }

    val exercises = CommunicationAcademyRepository.listeningExercises
    var selectedIndex by remember { mutableIntStateOf(0) }
    val exercise = exercises[selectedIndex]

    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var hideText by remember(exercise.id) { mutableStateOf(false) }
    var selectedOptionId by remember(exercise.id) { mutableStateOf<String?>(null) }
    var paraphraseDraft by remember(exercise.id) { mutableStateOf("") }
    var showHint by remember(exercise.id) { mutableStateOf(false) }
    var paraphraseFeedback by remember(exercise.id) { mutableStateOf<ListeningParaphraseFeedback?>(null) }
    var phraseSaved by remember(exercise.id) { mutableStateOf(VocabularyRepository.isWordSaved(exercise.keyPhrase.phrase)) }
    var showHeadlines by remember { mutableStateOf(false) }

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
        onDispose { runCatching { tts?.stop(); tts?.shutdown() } }
    }

    val playDialogue: () -> Unit = {
        val fullText = exercise.dialogue.joinToString(" ") { "${it.speaker}: ${it.line}" }
        if (ttsReady && tts != null) {
            runCatching {
                tts.setSpeechRate(playbackSpeed)
                tts.speak(fullText, TextToSpeech.QUEUE_FLUSH, null, "bhasha_listen_${System.currentTimeMillis()}")
            }
        } else {
            Toast.makeText(context, "Audio playback unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }

    if (showHeadlines) {
        Column(modifier = modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = BhashaSpacing.lg, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bangla News Headlines",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedButton(
                    onClick = { showHeadlines = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Back to Lab", fontSize = 12.sp)
                }
            }
            NewsScreen(modifier = Modifier.weight(1f))
        }
        return
    }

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
                        label = { Text(item.title, fontSize = 12.sp) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("listening_chip_${item.id}")
                    )
                }
                FilterChip(
                    selected = false,
                    onClick = { showHeadlines = true },
                    label = { Text("News Headlines", fontSize = 12.sp) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("listening_open_news_chip")
                )
            }
        }

        // Audio Dialogue Card
        item {
            Card(
                shape = BhashaShapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exercise.categoryLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Content level: ${exercise.difficultyHint}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = playDialogue,
                            modifier = Modifier.testTag("listening_play_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Play listening dialogue",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(0.75f to "0.75x", 1.0f to "1.0x", 1.25f to "1.25x").forEach { (speed, label) ->
                            FilterChip(
                                selected = playbackSpeed == speed,
                                onClick = { playbackSpeed = speed },
                                label = { Text(label, fontSize = 11.sp) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("listening_speed_$label")
                            )
                        }
                    }

                    if (hideText) {
                        Text(
                            text = "Text hidden — replay as many times as you need (no timer pressure).",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        exercise.dialogue.forEach { turn ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = turn.speaker,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "\"${turn.line}\"",
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { hideText = !hideText },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("listening_toggle_text_btn"),
                        shape = BhashaShapes.medium
                    ) {
                        Icon(
                            imageVector = if (hideText) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (hideText) "Show transcript" else "Hide transcript", fontSize = 12.sp)
                    }
                }
            }
        }

        // Exercise 1: Main Problem Check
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
                    Text(
                        text = "1. ${exercise.mainProblemPrompt}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    exercise.comprehensionOptions.forEach { opt ->
                        val isSelected = selectedOptionId == opt.id
                        val borderColor = when {
                            isSelected && opt.isCorrect -> StatusStrong
                            isSelected -> StatusCaution
                            else -> MaterialTheme.colorScheme.outline
                        }
                        val bg = when {
                            isSelected && opt.isCorrect -> StatusStrongBg.copy(alpha = 0.65f)
                            isSelected -> StatusCautionBg.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.surface
                        }
                        Surface(
                            shape = BhashaShapes.medium,
                            color = bg,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(BhashaShapes.medium)
                                .clickable { selectedOptionId = opt.id }
                                .testTag("listening_option_${opt.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(text = opt.text, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                                if (isSelected) {
                                    Text(
                                        text = opt.rationale,
                                        fontSize = 12.sp,
                                        color = if (opt.isCorrect) StatusStrong else StatusCaution
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Exercise 2: Paraphrase Check
        item {
            Card(
                shape = BhashaShapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(BhashaSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "2. ${exercise.paraphrasePrompt}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    AnimatedVisibility(visible = showHint) {
                        Surface(shape = BhashaShapes.medium, color = EvidenceGuidedBg, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = EvidenceGuided, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${exercise.speakerIntentionHint} (Marks Guided)",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { showHint = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("listening_hint_btn"),
                        shape = BhashaShapes.medium
                    ) {
                        Text(if (showHint) "Hint shown (Guided)" else "Need a hint (marks Guided)", fontSize = 12.sp)
                    }

                    OutlinedTextField(
                        value = paraphraseDraft,
                        onValueChange = { paraphraseDraft = it },
                        label = { Text("Paraphrase in your own words") },
                        minLines = 2,
                        maxLines = 4,
                        shape = BhashaShapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("listening_paraphrase_input")
                    )

                    Button(
                        onClick = {
                            val fb = CommunicationAcademyRepository.evaluateParaphraseLocally(
                                exercise = exercise,
                                learnerParaphrase = paraphraseDraft,
                                hintUsed = showHint
                            )
                            paraphraseFeedback = fb
                            CommunicationAcademyRepository.recordLearningLoopCompleted(
                                mode = PracticeMode.ACTIVE_LISTENING,
                                scenarioCategory = exercise.categoryLabel.lowercase(),
                                difficultyHint = exercise.difficultyHint.lowercase(),
                                turnCount = exercise.dialogue.size,
                                assistedAttempts = if (showHint) 1 else 0
                            )
                        },
                        enabled = paraphraseDraft.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("listening_check_paraphrase_btn"),
                        shape = BhashaShapes.medium
                    ) {
                        Text("Check My Understanding", fontWeight = FontWeight.Bold)
                    }

                    paraphraseFeedback?.let { fb ->
                        Surface(
                            shape = BhashaShapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("listening_paraphrase_feedback")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = fb.verdictTitle,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    EvidenceBadge(evidence = fb.evidence)
                                }
                                Text(text = fb.explanation, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "Sample paraphrase: \"${fb.sampleParaphrase}\"",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Key Phrase Takeaway
        item {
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(text = exercise.keyPhrase.phrase, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = exercise.keyPhrase.banglaMeaning, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(
                        onClick = {
                            VocabularyRepository.saveWord(
                                word = exercise.keyPhrase.phrase,
                                meaning = exercise.keyPhrase.banglaMeaning,
                                example = exercise.keyPhrase.exampleUsage,
                                pos = "phrase"
                            )
                            phraseSaved = true
                            Toast.makeText(context, "Saved to Vocab!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("listening_save_phrase_btn")
                    ) {
                        Icon(
                            imageVector = if (phraseSaved) Icons.Default.BookmarkAdded else Icons.Default.BookmarkAdd,
                            contentDescription = if (phraseSaved) "Phrase saved" else "Save phrase to Vocabulary",
                            tint = if (phraseSaved) StatusStrong else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
