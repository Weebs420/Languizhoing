package com.example.banglatranslator.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.GeminiTranslationService
import com.example.banglatranslator.model.ConversationTurn
import com.example.banglatranslator.model.TactileCueProfile
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DualMicConversationSheet(
    initialSpeakerALang: TargetLanguage = TargetLanguage.ENGLISH_US,
    initialSpeakerBLang: TargetLanguage = TargetLanguage.BANGLA,
    onSpeakTranslation: (String, TargetLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val tactile = rememberTactileFeedbackController()

    var speakerALang by remember {
        mutableStateOf(
            if (initialSpeakerALang == TargetLanguage.AUTO_DETECT) TargetLanguage.ENGLISH_US else initialSpeakerALang
        )
    }
    var speakerBLang by remember {
        mutableStateOf(
            if (initialSpeakerBLang == TargetLanguage.AUTO_DETECT) TargetLanguage.BANGLA else initialSpeakerBLang
        )
    }
    var activeMicSide by remember { mutableStateOf<String?>(null) } // "A" or "B"
    var rotateTopSpeaker by remember { mutableStateOf(false) }
    var autoSpeakReplies by remember { mutableStateOf(true) }
    var isTranslatingTurn by remember { mutableStateOf(false) }
    var turnElapsedMs by remember { mutableLongStateOf(0L) }
    var turns by remember { mutableStateOf<List<ConversationTurn>>(emptyList()) }

    LaunchedEffect(isTranslatingTurn) {
        if (isTranslatingTurn) {
            turnElapsedMs = 0L
            while (true) {
                kotlinx.coroutines.delay(100L)
                turnElapsedMs += 100L
            }
        } else {
            turnElapsedMs = 0L
        }
    }
    var activeLangPickerSide by remember { mutableStateOf<String?>(null) }
    var manualDraft by remember { mutableStateOf("") }
    var manualSpeakerSide by remember { mutableStateOf("B") }
    val manualInputFocusRequester = remember { FocusRequester() }

    fun submitUtterance(side: String, spokenText: String) {
        val clean = spokenText.trim()
        if (clean.isBlank() || isTranslatingTurn) return
        val src = if (side == "A") speakerALang else speakerBLang
        val dst = if (side == "A") speakerBLang else speakerALang
        isTranslatingTurn = true
        tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
        coroutineScope.launch {
            val res = GeminiTranslationService.translate(
                banglaText = clean,
                targetLanguage = dst,
                tone = Tone.NEUTRAL,
                isBanglaToTarget = src == TargetLanguage.BANGLA,
                sourceLanguage = src
            )
            val turn = ConversationTurn(
                id = "turn_${System.currentTimeMillis()}_${turns.size}",
                speakerSide = side,
                sourceLanguage = src,
                targetLanguage = dst,
                sourceText = clean,
                translatedText = res.translation,
                pronunciation = res.pronunciation
            )
            turns = listOf(turn) + turns
            isTranslatingTurn = false
            if (autoSpeakReplies && res.translation.isNotBlank()) {
                onSpeakTranslation(res.translation, dst)
            }
        }
    }

    val voiceController = rememberVoiceDictationController(context = context) { transcript ->
        val side = activeMicSide ?: "B"
        activeMicSide = null
        submitUtterance(side, transcript)
    }

    ModalBottomSheet(
        onDismissRequest = {
            voiceController.stopListening()
            onDismiss()
        },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("dual_mic_conversation_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Utility Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Split Conversation Mode",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark
                    )
                    Text(
                        text = "Dual-mic live bilingual interpreter",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(
                        onClick = { rotateTopSpeaker = !rotateTopSpeaker },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (rotateTopSpeaker) TealPrimary.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .testTag("toggle_rotate_top_speaker")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ScreenRotation,
                            contentDescription = "Flip top speaker 180 degrees",
                            tint = if (rotateTopSpeaker) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { autoSpeakReplies = !autoSpeakReplies },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (autoSpeakReplies) TealPrimary.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .testTag("toggle_auto_speak_conversation")
                    ) {
                        Icon(
                            imageVector = if (autoSpeakReplies) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Toggle auto speak replies",
                            tint = if (autoSpeakReplies) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = {
                            voiceController.stopListening()
                            onDismiss()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_dual_mic_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close conversation mode"
                        )
                    }
                }
            }

            // Speaker A Top Split Panel (optionally rotated 180° for face-to-face partner)
            SpeakerMicPanel(
                speakerLabel = "Partner (Speaker A)",
                language = speakerALang,
                isActiveMic = voiceController.isListening && activeMicSide == "A",
                isBusy = isTranslatingTurn,
                accentColor = Color(0xFF0369A1),
                modifier = Modifier
                    .fillMaxWidth()
                    .rotate(if (rotateTopSpeaker) 180f else 0f),
                onPickLanguage = { activeLangPickerSide = "A" },
                onMicClick = {
                    if (isTranslatingTurn) return@SpeakerMicPanel
                    tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                    if (voiceController.isListening && activeMicSide == "A") {
                        voiceController.stopListening()
                        activeMicSide = null
                    } else {
                        activeMicSide = "A"
                        voiceController.startListening(speakerALang)
                    }
                },
                testTagPrefix = "speaker_a"
            )

            // Center Live Transcript Feed + Manual Fallback Input
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (voiceController.isListening) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = TealPrimary.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (voiceController.partialTranscript.isNotBlank()) {
                                    "Listening: “${voiceController.partialTranscript}”"
                                } else {
                                    "Listening to Speaker ${activeMicSide ?: "B"}…"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TealDark,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    voiceController.errorMessage?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dual_mic_voice_error_bar")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = err,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { voiceController.clearError() },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Dismiss",
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                                FilledTonalButton(
                                    onClick = {
                                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                        voiceController.clearError()
                                        runCatching { manualInputFocusRequester.requestFocus() }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("dual_mic_type_instead_btn")
                                ) {
                                    Icon(Icons.Default.Keyboard, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Type Instead", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (isTranslatingTurn) {
                        val elapsedTenths = turnElapsedMs / 100L
                        val elapsedText = "${elapsedTenths / 10}.${elapsedTenths % 10}s"
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = TealPrimary,
                                trackColor = TealPrimary.copy(alpha = 0.16f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Got it — translating message…",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TealPrimary
                                )
                                Text(
                                    text = if (turnElapsedMs < 800L) "Usually ~1–2s" else "$elapsedText elapsed",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (turns.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = TealPrimary.copy(alpha = 0.65f),
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "Tap either microphone to start talking",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap the rotate icon above to flip the top panel 180° across a table.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(turns, key = { it.id }) { turn ->
                                val isSpeakerA = turn.speakerSide == "A"
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSpeakerA) Color(0xFF0369A1).copy(alpha = 0.35f)
                                        else TealPrimary.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${turn.sourceLanguage.flagEmoji} ${turn.sourceLanguage.displayName.substringBefore(" ")} → ${turn.targetLanguage.flagEmoji} ${turn.targetLanguage.displayName.substringBefore(" ")}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSpeakerA) Color(0xFF0369A1) else TealDark
                                            )
                                            IconButton(
                                                onClick = { onSpeakTranslation(turn.translatedText, turn.targetLanguage) },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.VolumeUp,
                                                    contentDescription = "Speak translated turn",
                                                    tint = TealPrimary
                                                )
                                            }
                                        }
                                        Text(
                                            text = turn.sourceText,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = turn.translatedText,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Quick fallback type-and-send bar when quiet or no mic service
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = manualSpeakerSide == "A",
                            onClick = { manualSpeakerSide = if (manualSpeakerSide == "A") "B" else "A" },
                            label = {
                                Text(
                                    text = if (manualSpeakerSide == "A") "As A" else "As B",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                        OutlinedTextField(
                            value = manualDraft,
                            onValueChange = { manualDraft = it },
                            placeholder = {
                                Text(
                                    text = if (manualSpeakerSide == "A") "Type as ${speakerALang.displayName.substringBefore(" ")}…" else "Type as ${speakerBLang.displayName.substringBefore(" ")}…",
                                    fontSize = 12.sp
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(manualInputFocusRequester)
                        )
                        IconButton(
                            onClick = {
                                if (!isTranslatingTurn && manualDraft.isNotBlank()) {
                                    val msg = manualDraft
                                    manualDraft = ""
                                    submitUtterance(manualSpeakerSide, msg)
                                }
                            },
                            enabled = !isTranslatingTurn && manualDraft.isNotBlank(),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (!isTranslatingTurn && manualDraft.isNotBlank()) TealPrimary
                                    else TealPrimary.copy(alpha = 0.45f)
                                )
                                .testTag("conversation_manual_send_btn")
                        ) {
                            if (isTranslatingTurn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send turn",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Speaker B Bottom Thumb-Zone Split Panel
            SpeakerMicPanel(
                speakerLabel = "You (Speaker B)",
                language = speakerBLang,
                isActiveMic = voiceController.isListening && activeMicSide == "B",
                isBusy = isTranslatingTurn,
                accentColor = TealPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                onPickLanguage = { activeLangPickerSide = "B" },
                onMicClick = {
                    if (isTranslatingTurn) return@SpeakerMicPanel
                    tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                    if (voiceController.isListening && activeMicSide == "B") {
                        voiceController.stopListening()
                        activeMicSide = null
                    } else {
                        activeMicSide = "B"
                        voiceController.startListening(speakerBLang)
                    }
                },
                testTagPrefix = "speaker_b"
            )
        }

        activeLangPickerSide?.let { side ->
            val currentLang = if (side == "A") speakerALang else speakerBLang
            ModalBottomSheet(
                onDismissRequest = { activeLangPickerSide = null }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (side == "A") "Choose Partner Language (A)" else "Choose Your Language (B)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TargetLanguage.targetLanguages.forEach { lang ->
                            FilterChip(
                                selected = lang == currentLang,
                                onClick = {
                                    if (side == "A") speakerALang = lang else speakerBLang = lang
                                    activeLangPickerSide = null
                                },
                                label = { Text("${lang.flagEmoji} ${lang.displayName.substringBefore(" ")}") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeakerMicPanel(
    speakerLabel: String,
    language: TargetLanguage,
    isActiveMic: Boolean,
    isBusy: Boolean = false,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onPickLanguage: () -> Unit,
    onMicClick: () -> Unit,
    testTagPrefix: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isActiveMic) accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(if (isActiveMic) 2.dp else 1.dp, accentColor.copy(alpha = if (isActiveMic) 0.9f else 0.4f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onPickLanguage)
                    .testTag("${testTagPrefix}_lang_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = language.flagEmoji, fontSize = 20.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = speakerLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = "${language.displayName} ▾",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onMicClick,
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActiveMic) MaterialTheme.colorScheme.error else accentColor,
                    disabledContainerColor = accentColor.copy(alpha = 0.5f),
                    disabledContentColor = Color.White
                ),
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .testTag("${testTagPrefix}_mic_btn")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = if (isActiveMic) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isActiveMic) "Stop listening" else "Speak",
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        isBusy -> "Working…"
                        isActiveMic -> "Listening…"
                        else -> "Speak"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
