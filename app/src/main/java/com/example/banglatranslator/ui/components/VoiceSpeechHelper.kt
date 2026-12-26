package com.example.banglatranslator.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import com.example.banglatranslator.model.TargetLanguage

enum class TranscriptConfidenceLevel {
    HIGH,
    MEDIUM,
    LOW,
    UNKNOWN
}

data class TranscriptConfidenceAssessment(
    val level: TranscriptConfidenceLevel,
    val rawScore: Float?,
    val message: String,
    val shouldWarnLearner: Boolean
)

/**
 * Separates speech-recognition transcript reliability from language quality.
 * Low recognizer confidence warns the learner to verify the recognized text
 * instead of treating a transcription mistake as a grammar or speaking error.
 */
fun assessTranscriptConfidence(confidence: Float?): TranscriptConfidenceAssessment {
    if (confidence == null || !confidence.isFinite() || confidence !in 0f..1f) {
        return TranscriptConfidenceAssessment(
            level = TranscriptConfidenceLevel.UNKNOWN,
            rawScore = null,
            message = "Verify the recognized text before using it for language feedback.",
            shouldWarnLearner = false
        )
    }
    return when {
        confidence >= 0.80f -> TranscriptConfidenceAssessment(
            level = TranscriptConfidenceLevel.HIGH,
            rawScore = confidence,
            message = "Clear transcript match (${(confidence * 100).toInt()}% recognizer confidence).",
            shouldWarnLearner = false
        )
        confidence >= 0.55f -> TranscriptConfidenceAssessment(
            level = TranscriptConfidenceLevel.MEDIUM,
            rawScore = confidence,
            message = "Moderate transcript confidence (${(confidence * 100).toInt()}%) — double-check the text before practicing.",
            shouldWarnLearner = true
        )
        else -> TranscriptConfidenceAssessment(
            level = TranscriptConfidenceLevel.LOW,
            rawScore = confidence,
            message = "Low transcript confidence (${(confidence * 100).toInt()}%) — verify the text first; this is not a speaking score.",
            shouldWarnLearner = true
        )
    }
}

data class VoiceDictationController(
    val isListening: Boolean,
    val partialTranscript: String,
    val errorMessage: String?,
    val isSpeechServiceAvailable: Boolean,
    val startListening: (TargetLanguage) -> Unit,
    val stopListening: () -> Unit,
    val clearError: () -> Unit,
    val lastTranscriptConfidence: Float? = null,
    val transcriptAssessment: TranscriptConfidenceAssessment = assessTranscriptConfidence(null),
    val clearTranscriptWarning: () -> Unit = {}
)

/**
 * Reusable Compose helper managing runtime RECORD_AUDIO permission and on-device
 * Android SpeechRecognizer with safe cleanup and graceful fallback notifications.
 */
@Composable
fun rememberVoiceDictationController(
    context: Context,
    onFinalTranscript: (String) -> Unit
): VoiceDictationController {
    var isListening by remember { mutableStateOf(false) }
    var partialTranscript by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var lastTranscriptConfidence by remember { mutableStateOf<Float?>(null) }
    var warningDismissed by remember { mutableStateOf(false) }
    var pendingLanguage by remember { mutableStateOf<TargetLanguage?>(null) }
    var lastStartTimestampMs by remember { mutableLongStateOf(0L) }

    val isAvailable = remember(context) {
        SpeechRecognizer.isRecognitionAvailable(context)
    }

    val recognizer = remember(context, isAvailable) {
        if (isAvailable) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else null
    }

    val latestOnFinal by rememberUpdatedState(onFinalTranscript)

    DisposableEffect(recognizer) {
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                errorMessage = null
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isListening = false
            }

            override fun onError(error: Int) {
                isListening = false
                errorMessage = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio capture unavailable on this device."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required for voice input."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Speech recognition network unavailable."
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                        "Didn't catch speech — try speaking clearly or tap a quick phrase."
                    else -> "Voice recognition unavailable right now."
                }
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                val rawConfidence = results
                    ?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
                    ?.firstOrNull()
                    ?.takeIf { it.isFinite() && it in 0f..1f }
                if (!spoken.isNullOrBlank()) {
                    partialTranscript = ""
                    lastTranscriptConfidence = rawConfidence
                    warningDismissed = false
                    latestOnFinal(spoken)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                if (!partial.isNullOrBlank()) {
                    partialTranscript = partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        onDispose {
            runCatching {
                recognizer?.stopListening()
                recognizer?.destroy()
            }
        }
    }

    fun launchRecognition(language: TargetLanguage) {
        val activeRecognizer = recognizer
        if (activeRecognizer == null) {
            isListening = false
            errorMessage = "On-device speech service is unavailable on this emulator/device."
            return
        }
        val localeTag = language.toLocale().toLanguageTag()
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        partialTranscript = ""
        errorMessage = null
        lastTranscriptConfidence = null
        warningDismissed = false
        lastStartTimestampMs = System.currentTimeMillis()
        isListening = true
        runCatching {
            activeRecognizer.startListening(intent)
        }.onFailure {
            isListening = false
            errorMessage = "Speech recognition service could not start on this device."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingLanguage
        pendingLanguage = null
        if (granted && target != null) {
            launchRecognition(target)
        } else {
            isListening = false
            errorMessage = "Microphone permission denied. Grant audio access to use voice translation."
        }
    }

    val rawAssessment = remember(lastTranscriptConfidence) {
        assessTranscriptConfidence(lastTranscriptConfidence)
    }
    val effectiveAssessment = remember(rawAssessment, warningDismissed) {
        if (warningDismissed) rawAssessment.copy(shouldWarnLearner = false) else rawAssessment
    }

    return VoiceDictationController(
        isListening = isListening,
        partialTranscript = partialTranscript,
        errorMessage = errorMessage,
        isSpeechServiceAvailable = isAvailable && recognizer != null,
        startListening = { lang ->
            val now = System.currentTimeMillis()
            if (isListening || now - lastStartTimestampMs < 500L) return@VoiceDictationController
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                launchRecognition(lang)
            } else {
                pendingLanguage = lang
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        },
        stopListening = {
            val now = System.currentTimeMillis()
            // Ignore accidental second-tap cancellations right after mic startup
            if (!isListening || now - lastStartTimestampMs < 500L) return@VoiceDictationController
            isListening = false
            runCatching { recognizer?.stopListening() }
        },
        clearError = { errorMessage = null },
        lastTranscriptConfidence = lastTranscriptConfidence,
        transcriptAssessment = effectiveAssessment,
        clearTranscriptWarning = { warningDismissed = true }
    )
}
