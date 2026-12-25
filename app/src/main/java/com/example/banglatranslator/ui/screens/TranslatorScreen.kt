package com.example.banglatranslator.ui.screens

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.ActionCycleRepository
import com.example.banglatranslator.data.ConsumerClassificationRepository
import com.example.banglatranslator.data.ElevenLabsTtsService
import com.example.banglatranslator.data.FeedbackRepository
import com.example.banglatranslator.data.ai.AiOrchestrator
import com.example.banglatranslator.data.NpdPipelineRepository
import com.example.banglatranslator.data.OfflinePackRepository
import com.example.banglatranslator.data.ProductDecisionsRepository
import com.example.banglatranslator.data.ProductLifecycleRepository
import com.example.banglatranslator.data.ProcessingLevelRepository
import com.example.banglatranslator.data.ServiceCharacteristicsRepository
import com.example.banglatranslator.data.StpStrategyRepository
import com.example.banglatranslator.data.CausalStoryRepository
import com.example.banglatranslator.data.CommunicationProcessRepository
import com.example.banglatranslator.data.ContextualInterviewRepository
import com.example.banglatranslator.data.ControlDynamicsRepository
import com.example.banglatranslator.data.MentalModelRepository
import com.example.banglatranslator.data.NoiseFixAction
import com.example.banglatranslator.data.TranslationEngine
import com.example.banglatranslator.data.TranslationHistoryRepository
import com.example.banglatranslator.data.UserPersonaRepository
import com.example.banglatranslator.model.ContextualObservationSurface
import com.example.banglatranslator.model.DiscoveryTipTarget
import com.example.banglatranslator.model.DisplayDensityMode
import com.example.banglatranslator.model.FeedbackCategory
import com.example.banglatranslator.model.QuickStartStepId
import com.example.banglatranslator.model.RoadmapActionTarget
import com.example.banglatranslator.model.SupportActionTarget
import com.example.banglatranslator.model.TactileCueProfile
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.TranslationHistoryItem
import com.example.banglatranslator.model.TranslationRequestFingerprint
import com.example.banglatranslator.model.TranslationResult
import com.example.banglatranslator.ui.AppTab
import com.example.banglatranslator.ui.TranslatorPrefill
import com.example.banglatranslator.ui.components.AppGuideBottomSheet
import com.example.banglatranslator.ui.components.CapabilityRoadmapBottomSheet
import com.example.banglatranslator.ui.components.CheckInsPausedStatusPill
import com.example.banglatranslator.ui.components.CommunicationFlowTriggerChip
import com.example.banglatranslator.ui.components.CommunicationProcessBottomSheet
import com.example.banglatranslator.ui.components.ContextualCheckInCard
import com.example.banglatranslator.ui.components.DashboardStreakCounterCard
import com.example.banglatranslator.ui.components.DeferredWorkflowSummaryCard
import com.example.banglatranslator.ui.components.DisplayDensityBottomSheet
import com.example.banglatranslator.ui.components.DocumentStudioBottomSheet
import com.example.banglatranslator.ui.components.DualMicConversationSheet
import com.example.banglatranslator.ui.components.DuplicateTranslationGuardBanner
import com.example.banglatranslator.ui.components.EngineTransparencyBanner
import com.example.banglatranslator.ui.components.EverydayQuickShortcutsRow
import com.example.banglatranslator.ui.components.ExecutionPreviewPill
import com.example.banglatranslator.ui.components.FeedbackDialog
import com.example.banglatranslator.ui.components.FeedbackRecoveryStrip
import com.example.banglatranslator.ui.components.FirstRunQuickStartCard
import com.example.banglatranslator.ui.components.GoalMatchCheckStrip
import com.example.banglatranslator.ui.components.MultiFactorCausalChainCard
import com.example.banglatranslator.ui.components.OfflinePacksBottomSheet
import com.example.banglatranslator.ui.components.PocketQuickCardBottomSheet
import com.example.banglatranslator.ui.components.ProactiveDiscoveryTipCard
import com.example.banglatranslator.ui.components.ShareInvitePreviewSheet
import com.example.banglatranslator.ui.components.StarterKitsBottomSheet
import com.example.banglatranslator.ui.components.SupportCenterBottomSheet
import com.example.banglatranslator.ui.components.ToneThresholdGuideCard
import com.example.banglatranslator.ui.components.TranslationConfidenceBadge
import com.example.banglatranslator.ui.components.TranslationReliabilityDialog
import com.example.banglatranslator.ui.components.UrgentPhrasesBottomSheet
import com.example.banglatranslator.ui.components.UserPersonasBottomSheet
import com.example.banglatranslator.ui.components.rememberTactileFeedbackController
import com.example.banglatranslator.ui.components.rememberVoiceDictationController
import com.example.banglatranslator.data.VocabularyRepository
import com.example.banglatranslator.data.communication.CommunicationRepository
import com.example.banglatranslator.data.intelligence.LearnerIntelligenceEngine
import com.example.banglatranslator.data.intelligence.TranslationWorkspaceEnricher
import com.example.banglatranslator.model.intelligence.LearningEvent
import com.example.banglatranslator.model.intelligence.RecommendedTarget
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.ui.PracticePrefill
import com.example.banglatranslator.ui.TutorPracticePrefill
import com.example.banglatranslator.ui.components.BhashaVisionArtworkBackdrop
import com.example.banglatranslator.ui.components.BhashaVisionJourneyStrip
import com.example.banglatranslator.ui.components.BhashaVisionPillar
import com.example.banglatranslator.ui.components.intelligence.TranslationToPracticeCard
import com.example.banglatranslator.ui.components.intelligence.TranslationWorkspaceCard
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.BhashaSpacing
import com.example.banglatranslator.ui.theme.TealAccent
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslatorScreen(
    modifier: Modifier = Modifier,
    prefill: TranslatorPrefill? = null,
    onPrefillConsumed: () -> Unit = {},
    onNavigateToTab: (AppTab) -> Unit = {},
    onOpenVocabFlashcards: () -> Unit = {},
    onPracticeInTutor: (TutorPracticePrefill) -> Unit = {},
    onOpenPractice: (PracticePrefill) -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val tactile = rememberTactileFeedbackController()

    var text by remember { mutableStateOf("") }
    var sourceLanguage by remember { mutableStateOf(TargetLanguage.BANGLA) }
    var targetLanguage by remember { mutableStateOf(TargetLanguage.ENGLISH_US) }
    var tone by remember { mutableStateOf(Tone.CASUAL) }
    var activePickerSide by remember { mutableStateOf<String?>(null) }
    var showSamplesDrawer by remember { mutableStateOf(false) }

    var result by remember { mutableStateOf<TranslationResult?>(null) }
    var isTranslating by remember { mutableStateOf(false) }
    var translationElapsedMs by remember { mutableLongStateOf(0L) }
    var copiedField by remember { mutableStateOf<String?>(null) }
    var swapRotation by remember { mutableFloatStateOf(0f) }
    var lastSwapAtMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isTranslating) {
        if (isTranslating) {
            translationElapsedMs = 0L
            while (true) {
                delay(100L)
                translationElapsedMs += 100L
            }
        } else {
            translationElapsedMs = 0L
        }
    }
    val historyList by TranslationHistoryRepository.history.collectAsState()
    var showHistorySheet by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var isTranslationHelpful by remember { mutableStateOf<Boolean?>(null) }
    var isGoalMatchConfirmed by remember { mutableStateOf(false) }

    var isGrayscaleAuditMode by remember { mutableStateOf(false) }

    val uxPrefs = remember(context) {
        context.applicationContext.getSharedPreferences("translator_ux_prefs", Context.MODE_PRIVATE)
    }
    var useClassicBanglaLayout by remember {
        mutableStateOf(uxPrefs.getBoolean("use_classic_bangla_layout", false))
    }
    var showTransitionNotice by remember {
        mutableStateOf(!uxPrefs.getBoolean("dismissed_transition_notice", false))
    }
    var showWelcomeOverviewCard by remember {
        mutableStateOf(!uxPrefs.getBoolean("dismissed_welcome_overview", false))
    }
    var isLiteralExpanded by remember {
        mutableStateOf(uxPrefs.getBoolean("expanded_literal_breakdown", false))
    }
    var isInsightsExpanded by remember {
        mutableStateOf(uxPrefs.getBoolean("expanded_cultural_insights", false))
    }
    var isResultDetailsExpanded by remember { mutableStateOf(false) }
    val personasList by UserPersonaRepository.personas.collectAsState()
    val offlinePacks by OfflinePackRepository.packs.collectAsState()
    val regionalOfflinePacks by OfflinePackRepository.regionalPacks.collectAsState()
    val dismissedTipIds by ConsumerClassificationRepository.dismissedTipIds.collectAsState()
    val displayDensity by ProductDecisionsRepository.displayDensity.collectAsState()
    val referralShareCount by ServiceCharacteristicsRepository.referralShareCount.collectAsState()
    val feedbackList by FeedbackRepository.feedbackList.collectAsState()
    val quickStartDismissed by ProductLifecycleRepository.quickStartDismissed.collectAsState()
    val manualQuickStartSteps by ProductLifecycleRepository.manualCompletedSteps.collectAsState()
    val retentionSnapshot by ProductLifecycleRepository.retentionSnapshot.collectAsState()
    val contextualState by ContextualInterviewRepository.state.collectAsState()
    val downloadedPacksCount = remember(offlinePacks, regionalOfflinePacks) {
        offlinePacks.count { it.isDownloaded } + regionalOfflinePacks.count { it.isDownloaded }
    }
    var showAppGuideSheet by remember { mutableStateOf(false) }
    var showUserPersonasSheet by remember { mutableStateOf(false) }
    var showDualMicSheet by remember { mutableStateOf(false) }
    var showOfflinePacksSheet by remember { mutableStateOf(false) }
    var showRoadmapSheet by remember { mutableStateOf(false) }
    var showUrgentPhrasesSheet by remember { mutableStateOf(false) }
    var showReliabilityDialog by remember { mutableStateOf(false) }
    var showStarterKitsSheet by remember { mutableStateOf(false) }
    var showDisplayDensitySheet by remember { mutableStateOf(false) }
    var showSupportCenterSheet by remember { mutableStateOf(false) }
    var showDocumentStudioSheet by remember { mutableStateOf(false) }
    var showPocketCardSheet by remember { mutableStateOf(false) }
    val senderRole by CommunicationProcessRepository.selectedSenderRole.collectAsState()
    val lastUsedMediaChannel by CommunicationProcessRepository.lastUsedMediaChannel.collectAsState()
    LaunchedEffect(Unit) {
        CommunicationProcessRepository.init(context)
    }
    var showShareInviteSheet by remember { mutableStateOf(false) }
    var showCommunicationProcessSheet by remember { mutableStateOf(false) }
    var showFeedbackRecoveryStrip by remember { mutableStateOf(false) }
    var lastTranslatedFingerprint by remember { mutableStateOf<TranslationRequestFingerprint?>(null) }
    var showDuplicateGuard by remember { mutableStateOf(false) }
    var prefilledFeedbackCategory by remember { mutableStateOf(FeedbackCategory.GENERAL) }
    var prefilledFeedbackText by remember { mutableStateOf("") }

    LaunchedEffect(text, sourceLanguage, targetLanguage, tone, useClassicBanglaLayout) {
        showDuplicateGuard = false
    }
    var recentLanguages by remember {
        val savedCodes = uxPrefs.getString("recent_language_codes", null)
        val initial = if (!savedCodes.isNullOrBlank()) {
            savedCodes.split(",").mapNotNull { TargetLanguage.fromCodeOrName(it) }
        } else {
            listOf(TargetLanguage.ENGLISH_US, TargetLanguage.SPANISH, TargetLanguage.ARABIC, TargetLanguage.HINDI)
        }
        mutableStateOf(initial)
    }

    fun recordRecentLanguage(lang: TargetLanguage) {
        if (lang == TargetLanguage.AUTO_DETECT) return
        val updated = (listOf(lang) + recentLanguages.filter { it != lang }).take(4)
        recentLanguages = updated
        uxPrefs.edit().putString("recent_language_codes", updated.joinToString(",") { it.code }).apply()
    }

    fun setClassicLayoutMode(classic: Boolean) {
        useClassicBanglaLayout = classic
        uxPrefs.edit().putBoolean("use_classic_bangla_layout", classic).apply()
        if (classic) {
            if (sourceLanguage != TargetLanguage.BANGLA && targetLanguage != TargetLanguage.BANGLA) {
                sourceLanguage = TargetLanguage.BANGLA
                if (targetLanguage == TargetLanguage.BANGLA) {
                    targetLanguage = TargetLanguage.ENGLISH_US
                }
            }
        }
    }

    val themePrimary = if (isGrayscaleAuditMode) Color(0xFF334155) else TealPrimary
    val themeDark = if (isGrayscaleAuditMode) Color(0xFF0F172A) else TealDark
    val themeAccent = if (isGrayscaleAuditMode) Color(0xFF475569) else TealAccent
    val themeGradient = if (isGrayscaleAuditMode) {
        listOf(Color(0xFF1E293B), Color(0xFF475569))
    } else {
        listOf(TealDark, TealPrimary)
    }

    // TextToSpeech for pronunciation with Auditory-Visual Mapping
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isTtsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var isPreparingAudio by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val speech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
            }
        }
        speech.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                isPreparingAudio = false
                isSpeaking = true
            }
            override fun onDone(utteranceId: String?) {
                isPreparingAudio = false
                isSpeaking = false
            }
            override fun onError(utteranceId: String?) {
                isPreparingAudio = false
                isSpeaking = false
            }
        })
        tts = speech
        onDispose {
            ElevenLabsTtsService.stopPlayback()
            try {
                speech.stop()
                speech.shutdown()
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    fun speakWithLocalTts(content: String, effectiveLanguage: TargetLanguage) {
        tts?.let { engine ->
            engine.language = effectiveLanguage.toLocale()
            isPreparingAudio = false
            isSpeaking = true
            engine.speak(content, TextToSpeech.QUEUE_FLUSH, null, "tts_utterance_${System.currentTimeMillis()}")
            Toast.makeText(context, "Playing ${effectiveLanguage.displayName} audio pronunciation…", Toast.LENGTH_SHORT).show()
        } ?: run {
            isPreparingAudio = false
            isSpeaking = false
            Toast.makeText(context, "Speech engine initializing…", Toast.LENGTH_SHORT).show()
        }
    }

    fun speakText(content: String, language: TargetLanguage, resolvedTextForAuto: String = content) {
        if (isPreparingAudio) return
        val effectiveLanguage = if (language == TargetLanguage.AUTO_DETECT) {
            result?.sourceLanguage?.takeIf { it != TargetLanguage.AUTO_DETECT }
                ?: TranslationEngine.detectLanguage(resolvedTextForAuto)
        } else {
            language
        }
        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
        if (ElevenLabsTtsService.hasActiveProxy()) {
            isPreparingAudio = true
            coroutineScope.launch {
                ElevenLabsTtsService.speak(
                    context = context,
                    text = content,
                    language = effectiveLanguage,
                    onStarted = {
                        isPreparingAudio = false
                        isSpeaking = true
                        Toast.makeText(
                            context,
                            "Playing ${effectiveLanguage.displayName} HD voice…",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onCompleted = {
                        isPreparingAudio = false
                        isSpeaking = false
                    },
                    onFallbackToLocal = { speakWithLocalTts(content, effectiveLanguage) }
                )
            }
        } else {
            speakWithLocalTts(content, effectiveLanguage)
        }
    }

    fun performTranslation(forceRefresh: Boolean = false) {
        if (text.isBlank() || isTranslating) return
        val currentSource = sourceLanguage
        val currentTarget = if (targetLanguage == TargetLanguage.AUTO_DETECT) TargetLanguage.ENGLISH_US else targetLanguage
        val currentSourceText = text
        val candidateFingerprint = TranslationRequestFingerprint(
            normalizedText = currentSourceText.trim(),
            sourceLanguage = currentSource,
            targetLanguage = currentTarget,
            tone = tone,
            isClassicBanglaLayout = useClassicBanglaLayout
        )
        if (!forceRefresh && result != null &&
            ControlDynamicsRepository.isDuplicateRequest(candidateFingerprint, lastTranslatedFingerprint)
        ) {
            showDuplicateGuard = true
            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
            return
        }
        showDuplicateGuard = false
        coroutineScope.launch {
            isTranslating = true
            isTranslationHelpful = null
            isGoalMatchConfirmed = false
            showFeedbackRecoveryStrip = false
            val res = AiOrchestrator.translate(
                text = currentSourceText,
                targetLanguage = currentTarget,
                tone = tone,
                isBanglaToTarget = currentSource == TargetLanguage.BANGLA,
                sourceLanguage = currentSource,
                isClassicBanglaLayout = useClassicBanglaLayout
            ).value
            result = res
            isTranslating = false
            if (res.translation.isNotBlank()) {
                lastTranslatedFingerprint = candidateFingerprint
                ProductLifecycleRepository.recordDailyPractice()
                LearnerIntelligenceEngine.recordEvent(
                    LearningEvent.TranslationCompleted(
                        languagePair = "${currentSource.code}_${currentTarget.code}",
                        tone = tone.name.lowercase()
                    )
                )
                TranslationHistoryRepository.addEntry(
                    TranslationHistoryItem(
                        sourceText = currentSourceText,
                        translatedText = res.translation,
                        sourceLanguage = res.detectedSourceLanguage ?: res.sourceLanguage.displayName,
                        sourceLangCode = res.sourceLanguage.code,
                        targetLanguage = currentTarget,
                        tone = tone,
                        detectedDialect = res.detectedDialect,
                        isGeminiPowered = res.isGeminiPowered,
                        literalMeaning = res.literal,
                        pronunciation = res.pronunciation,
                        isBanglaToTarget = res.isBanglaToTarget,
                        engineVersion = res.engineVersion
                    )
                )
            }
        }
    }

    val voiceController = rememberVoiceDictationController(context) { spoken ->
        text = spoken
        performTranslation()
    }

    LaunchedEffect(Unit) {
        FeedbackRepository.init(context)
        TranslationHistoryRepository.init(context)
        UserPersonaRepository.init(context)
        OfflinePackRepository.init(context)
        ConsumerClassificationRepository.init(context)
        ServiceCharacteristicsRepository.init(context)
        ProductDecisionsRepository.init(context)
        NpdPipelineRepository.init(context)
        ProductLifecycleRepository.init(context)
        ProcessingLevelRepository.init(context)
        ContextualInterviewRepository.init(context)
        VocabularyRepository.init(context)
        LearnerIntelligenceEngine.init(context)
        CommunicationRepository.init(context)
    }

    LaunchedEffect(prefill?.id) {
        if (prefill != null) {
            text = prefill.text
            sourceLanguage = prefill.sourceLanguage
            targetLanguage = prefill.targetLanguage
            onPrefillConsumed()
            performTranslation()
            ContextualInterviewRepository.recordPhrasebookHandoffTranslation(prefill.text)
        }
    }

    fun restoreFromHistory(item: TranslationHistoryItem) {
        val resolvedSource = item.resolvedSourceLanguage()
        text = item.sourceText
        sourceLanguage = resolvedSource
        targetLanguage = item.targetLanguage
        tone = item.tone
        isTranslationHelpful = null
        isGoalMatchConfirmed = false
        showFeedbackRecoveryStrip = false
        result = TranslationResult(
            originalBangla = item.sourceText,
            translation = item.translatedText,
            literal = item.literalMeaning,
            sourceLanguage = resolvedSource,
            targetLanguage = item.targetLanguage,
            tone = item.tone,
            detectedDialect = item.detectedDialect,
            pronunciation = item.pronunciation,
            isGeminiPowered = item.isGeminiPowered,
            detectedSourceLanguage = if (!item.sourceLanguage.equals(resolvedSource.displayName, ignoreCase = true)) item.sourceLanguage else null,
            isBanglaToTarget = item.isBanglaToTarget,
            engineVersion = item.engineVersion
        )
        Toast.makeText(context, "Restored translation into editor", Toast.LENGTH_SHORT).show()
    }

    fun copyToClipboard(content: String, label: String) {
        clipboardManager.setText(AnnotatedString(content))
        tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
        copiedField = label
        coroutineScope.launch {
            delay(2500)
            if (copiedField == label) copiedField = null
        }
    }

    fun shareText(content: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, content)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share translation via")
        context.startActivity(shareIntent)
    }

    fun pasteFromClipboard() {
        val clip = clipboardManager.getText()
        if (clip != null && clip.text.isNotBlank()) {
            text = clip.text
            performTranslation()
            Toast.makeText(context, "Pasted & translating", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
        }
    }

    data class SampleEntry(val phrase: String, val lang: TargetLanguage)

    val samplePhraseCategories = listOf(
        "🌍 Multilingual Samples" to listOf(
            SampleEntry("How are you doing today?", TargetLanguage.ENGLISH_US),
            SampleEntry("¿Cómo estás? Muchas gracias.", TargetLanguage.SPANISH),
            SampleEntry("مرحبا، كيف حالك؟ شكراً جزيلاً", TargetLanguage.ARABIC),
            SampleEntry("आप कैसे हैं? धन्यवाद!", TargetLanguage.HINDI),
            SampleEntry("Bonjour ! Comment ça va ?", TargetLanguage.FRENCH),
            SampleEntry("おはようございます！お元気ですか？", TargetLanguage.JAPANESE)
        ),
        "🔥 Bangla Raw & Slang" to listOf(
            SampleEntry("ধুর বাল! প্যারা নাই, চিল!", TargetLanguage.BANGLA),
            SampleEntry("কী বাল করছো ভাই?", TargetLanguage.BANGLA),
            SampleEntry("বেশি চোদাস না, কাজ কর।", TargetLanguage.BANGLA)
        ),
        "💼 Everyday & Gen Z Bangla" to listOf(
            SampleEntry("ভাই, আজকে অফিসে অনেক প্যারা গেছে। চিল করতে চাই, চলো কোথাও ঘুরে আসি।", TargetLanguage.BANGLA),
            SampleEntry("পরীক্ষায় একবারে কোপ দিয়া আসছি!", TargetLanguage.BANGLA),
            SampleEntry("আমার জন্য একটু wait করো, আমি প্রায় চলে এসেছি।", TargetLanguage.BANGLA)
        )
    )

    val mainScrollState = rememberScrollState()

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(mainScrollState)
        ) {
        // Top Header: Clear Identity & Purposeful Utilities
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = themeGradient
                    )
                )
        ) {
            BhashaVisionArtworkBackdrop(modifier = Modifier.matchParentSize())
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ব⇄",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ProductDecisionsRepository.brandName,
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = ProductDecisionsRepository.brandPositioning,
                            color = Color.White.copy(alpha = 0.96f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = ProductDecisionsRepository.brandTagline,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Utility & Status Header Pills (consistent concise labels & >=48dp touch targets)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Curated Starter Kits Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showStarterKitsSheet = true }
                            .testTag("header_starter_kits_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Luggage,
                                contentDescription = "Open curated traveler and learner starter kits",
                                tint = TealDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Kits",
                                color = TealDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Unified Help & Support Center Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showSupportCenterSheet = true }
                            .testTag("header_support_center_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SupportAgent,
                                contentDescription = "Open help and support center",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Help",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Invite & Share Bilingual Preview Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showShareInviteSheet = true }
                            .testTag("header_share_invite_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share Bhasha AI preview with friends",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Share",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Display Comfort (Compact vs Relaxed) Quick Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showDisplayDensitySheet = true }
                            .testTag("header_display_density_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Adjust display comfort and density",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Display: ${displayDensity.shortLabel}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // High Contrast / Mono Audit Mode toggle pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isGrayscaleAuditMode) Color.White else Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { isGrayscaleAuditMode = !isGrayscaleAuditMode }
                            .testTag("grayscale_audit_toggle")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Contrast,
                                contentDescription = "Toggle monochrome contrast mode",
                                tint = if (isGrayscaleAuditMode) Color(0xFF0F172A) else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isGrayscaleAuditMode) "Contrast: Mono" else "Contrast",
                                color = if (isGrayscaleAuditMode) Color(0xFF0F172A) else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // History quick button
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showHistorySheet = true }
                            .testTag("header_history_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "View Translation History",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "History (${historyList.size})",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Feedback quick button
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showFeedbackDialog = true }
                            .testTag("header_feedback_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Feedback,
                                contentDescription = "Share Feedback",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Feedback",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Familiar Version Switcher Pill (minimizes transition mismatch)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (useClassicBanglaLayout) Color.White else Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { setClassicLayoutMode(!useClassicBanglaLayout) }
                            .testTag("layout_version_toggle")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (useClassicBanglaLayout) Icons.Default.Translate else Icons.Default.Public,
                                contentDescription = "Switch translator layout version",
                                tint = if (useClassicBanglaLayout) TealDark else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (useClassicBanglaLayout) "Classic Bangla" else "Universal Any⇄Any",
                                color = if (useClassicBanglaLayout) TealDark else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Multi-Paragraph Document Studio Pill (long-form translation)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showDocumentStudioSheet = true }
                            .testTag("header_doc_studio_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "Open multi-paragraph Document Studio",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Doc Studio",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Pocket Quick Card Pill (lightweight zero-typing instant phrases)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showPocketCardSheet = true }
                            .testTag("header_pocket_cards_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Style,
                                contentDescription = "Open Pocket Quick Cards",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Pocket",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Split Dual-Mic Conversation Mode Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showDualMicSheet = true }
                            .testTag("open_dual_mic_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = "Open split conversation mode",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Converse",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Urgent Medical & Transit Phrases Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFB91C1C).copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showUrgentPhrasesSheet = true }
                            .testTag("open_urgent_phrases_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = "Open urgent medical and transit phrases",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Urgent SOS",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Offline Language Packs Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showOfflinePacksSheet = true }
                            .testTag("open_offline_packs_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DownloadForOffline,
                                contentDescription = "Manage offline language packs",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Offline ($downloadedPacksCount)",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // What's New & Roadmap Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showRoadmapSheet = true }
                            .testTag("open_roadmap_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "What's new and feature roadmap",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "What's New",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Engine & Capabilities Header Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        modifier = Modifier.testTag("header_model_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Gemini 3.8 · Any⇄Any",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Uncensored / Direct Register Header Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        modifier = Modifier.testTag("header_register_pill")
                    ) {
                        Text(
                            text = "Uncensored · Natural Mapping",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Smooth Version Transition Strip: lets returning users stay on Classic Bangla ⇄ Target or switch anytime
        AnimatedVisibility(
            visible = useClassicBanglaLayout || showTransitionNotice,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp)
                    .testTag("version_transition_banner"),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHorizontalCircle,
                            contentDescription = null,
                            tint = themePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (useClassicBanglaLayout) {
                                "Using Classic Bangla ⇄ Partner layout."
                            } else {
                                "New: Any-to-Any & Auto-Detect. Prefer Classic Bangla?"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = themeDark,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            onClick = { setClassicLayoutMode(!useClassicBanglaLayout) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = if (useClassicBanglaLayout) "Try Any⇄Any" else "Use Classic",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = themePrimary
                            )
                        }
                        if (!useClassicBanglaLayout) {
                            IconButton(
                                onClick = {
                                    showTransitionNotice = false
                                    uxPrefs.edit().putBoolean("dismissed_transition_notice", true).apply()
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss layout notice",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Grayscale / Mono Audit Mode Banner (verifies visual hierarchy without color)
        AnimatedVisibility(
            visible = isGrayscaleAuditMode,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp)
                    .testTag("grayscale_audit_banner"),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1E293B),
                border = BorderStroke(1.dp, Color(0xFF475569))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Grayscale audit active",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "GRAYSCALE / MONO ON — AUDIT BANNER",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Hierarchy checked via typography scale, weights, borders & contrast without hue.",
                                color = Color(0xFFCBD5E1),
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    TextButton(
                        onClick = { isGrayscaleAuditMode = false },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Exit",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(displayDensity.sectionSpacingDp.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(displayDensity.sectionSpacingDp.dp)
        ) {
            // 0. DAILY LEARNING STREAK TRACKER & COUNTER CARD
            DashboardStreakCounterCard(
                snapshot = retentionSnapshot,
                onPracticeClick = onOpenVocabFlashcards
            )

            // 0b. 6-PILLAR COMMUNICATION VISION STRIP
            BhashaVisionJourneyStrip(
                onPillarClick = { pillar ->
                    when (pillar) {
                        BhashaVisionPillar.TRANSLATE -> {
                            showStarterKitsSheet = false
                            coroutineScope.launch { mainScrollState.animateScrollTo(260) }
                        }
                        BhashaVisionPillar.UNDERSTAND -> onNavigateToTab(AppTab.GUIDE)
                        BhashaVisionPillar.LISTEN -> onOpenPractice(
                            PracticePrefill(target = RecommendedTarget.LISTEN)
                        )
                        BhashaVisionPillar.PRACTICE -> onOpenPractice(
                            PracticePrefill(target = RecommendedTarget.ROLEPLAY)
                        )
                        BhashaVisionPillar.SPEAK -> onNavigateToTab(AppTab.AI_TUTOR)
                        BhashaVisionPillar.REMEMBER -> onOpenVocabFlashcards()
                    }
                }
            )

            // 1. UNIVERSAL LANGUAGE STAGE (Spatial Mapping: Any Source ⇄ Any Target + Quick Target Chips)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bilateral_language_bar"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "1. Language Pair · Source (Left) translates into Target (Right). Tap ⇄ to reverse flow.",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left Slot: Classic locked Bangla or Universal independent Source Picker
                        if (useClassicBanglaLayout && sourceLanguage == TargetLanguage.BANGLA) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.35f)),
                                modifier = Modifier.weight(1.1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = "🇧🇩", fontSize = 18.sp)
                                    Column {
                                        Text(
                                            text = "Bangla",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = themeDark,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "SOURCE",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                border = BorderStroke(1.5.dp, themePrimary.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1.1f)
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { activePickerSide = "source" }
                                    .testTag("source_language_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(text = sourceLanguage.flagEmoji, fontSize = 18.sp)
                                        Column {
                                            Text(
                                                text = if (sourceLanguage == TargetLanguage.AUTO_DETECT) {
                                                    "Auto-Detect"
                                                } else {
                                                    sourceLanguage.displayName.substringBefore(" ")
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = themeDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "SOURCE ▾",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = themePrimary
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Choose source language",
                                        tint = themePrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Middle: Genuine Bidirectional Swap Button (48dp touch target + anti-undo toggle guard)
                        val isSwapEnabled = !isTranslating
                        Surface(
                            shape = CircleShape,
                            color = themePrimary.copy(alpha = if (isSwapEnabled) 0.12f else 0.06f),
                            border = BorderStroke(1.dp, themePrimary.copy(alpha = if (isSwapEnabled) 0.45f else 0.22f)),
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(enabled = isSwapEnabled) {
                                    val now = System.currentTimeMillis()
                                    // Prevent rapid double-taps from canceling the swap back to original
                                    if (now - lastSwapAtMs < 500L) return@clickable
                                    lastSwapAtMs = now
                                    tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                    swapRotation += 180f
                                    val resolvedOldSource = if (sourceLanguage == TargetLanguage.AUTO_DETECT) {
                                        result?.sourceLanguage?.takeIf { it != TargetLanguage.AUTO_DETECT }
                                            ?: if (targetLanguage != TargetLanguage.BANGLA) TargetLanguage.BANGLA else TargetLanguage.ENGLISH_US
                                    } else {
                                        sourceLanguage
                                    }
                                    val oldTarget = targetLanguage
                                    val previousOutput = result?.translation?.trim()
                                    sourceLanguage = oldTarget
                                    targetLanguage = resolvedOldSource
                                    if (!previousOutput.isNullOrBlank()) {
                                        text = previousOutput
                                    }
                                    if (text.isNotBlank()) {
                                        performTranslation()
                                    }
                                }
                                .testTag("swap_languages_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = "Swap source and target languages",
                                    tint = themePrimary,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .rotate(swapRotation)
                                )
                            }
                        }

                        // Right Slot: Classic locked Bangla or Universal independent Target Picker
                        if (useClassicBanglaLayout && targetLanguage == TargetLanguage.BANGLA) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.35f)),
                                modifier = Modifier.weight(1.1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = "🇧🇩", fontSize = 18.sp)
                                    Column {
                                        Text(
                                            text = "Bangla",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "TARGET",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = themePrimary
                                        )
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.5.dp, themePrimary.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1.1f)
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { activePickerSide = "target" }
                                    .testTag("target_language_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(text = targetLanguage.flagEmoji, fontSize = 18.sp)
                                        Column {
                                            Text(
                                                text = targetLanguage.displayName.substringBefore(" "),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "TARGET ▾",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = themePrimary
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Choose target language",
                                        tint = themePrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Quick-Switch Language Pills (prioritized internally by target segment preferences)
                    val chipLanguages = StpStrategyRepository.recommendedQuickLanguages(useClassicBanglaLayout)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        chipLanguages.forEach { lang ->
                            val isSelected = if (useClassicBanglaLayout && targetLanguage == TargetLanguage.BANGLA) {
                                sourceLanguage == lang
                            } else {
                                targetLanguage == lang
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (useClassicBanglaLayout && targetLanguage == TargetLanguage.BANGLA) {
                                        sourceLanguage = lang
                                    } else {
                                        if (sourceLanguage == lang) {
                                            sourceLanguage = targetLanguage
                                        }
                                        targetLanguage = lang
                                    }
                                    recordRecentLanguage(lang)
                                    performTranslation()
                                },
                                label = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(lang.flagEmoji, fontSize = 14.sp)
                                        Text(
                                            text = lang.displayName.substringBefore(" "),
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = themePrimary,
                                    selectedLabelColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("quick_lang_${lang.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 2. SOURCE COMPOSER CARD
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bangla_input_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Bar with Active Source Language, Detected Pill & Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (sourceLanguage == TargetLanguage.AUTO_DETECT) {
                                    "AUTO-DETECT INPUT"
                                } else {
                                    "${sourceLanguage.displayName.uppercase()} INPUT"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 0.6.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            val detectedLabel = result?.detectedSourceLanguage
                            if (sourceLanguage == TargetLanguage.AUTO_DETECT && !detectedLabel.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = detectedLabel,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeDark,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        val wordCount = if (text.isBlank()) 0 else text.trim().split(Regex("\\s+")).size
                        Text(
                            text = "$wordCount ${if (wordCount == 1) "word" else "words"} · ${text.length}/4000",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "2. Enter or paste phrase — idioms, street slang, Banglish & any global language are translated faithfully.",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = text,
                        onValueChange = { if (it.length <= 4000) text = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = displayDensity.inputMinHeightDp.dp)
                            .testTag("bangla_text_field"),
                        placeholder = {
                            Text(
                                text = when (sourceLanguage) {
                                    TargetLanguage.AUTO_DETECT -> "Type or paste any language — we'll detect it automatically…"
                                    TargetLanguage.BANGLA -> "Type or paste Bangla (slang, idioms, Banglish, or everyday speech)…"
                                    else -> "Type or paste ${sourceLanguage.displayName} to translate into ${targetLanguage.displayName}…"
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                fontSize = 14.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            focusedBorderColor = themePrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    val isSameSourceAndTarget = sourceLanguage != TargetLanguage.AUTO_DETECT &&
                        sourceLanguage == targetLanguage
                    val mismatchedScriptLang = remember(text, sourceLanguage) {
                        if (sourceLanguage == TargetLanguage.AUTO_DETECT || text.trim().length < 2) {
                            null
                        } else {
                            val detected = TranslationEngine.detectUnambiguousScriptLanguage(text)
                            val matchesArabicFamily = (detected == TargetLanguage.ARABIC && sourceLanguage == TargetLanguage.URDU) ||
                                (detected == TargetLanguage.URDU && sourceLanguage == TargetLanguage.ARABIC)
                            if (detected != null && detected != sourceLanguage && !matchesArabicFamily) detected else null
                        }
                    }

                    AnimatedVisibility(visible = isSameSourceAndTarget || mismatchedScriptLang != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .testTag("direction_recovery_bar")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SwapHoriz,
                                        contentDescription = null,
                                        tint = themeDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isSameSourceAndTarget) {
                                            "Both languages are set to ${targetLanguage.displayName}. Pick the right direction in one tap:"
                                        } else {
                                            "This text looks like ${mismatchedScriptLang!!.displayName} — currently translating from ${sourceLanguage.displayName}."
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isSameSourceAndTarget) {
                                        val altTarget = if (targetLanguage == TargetLanguage.BANGLA) {
                                            TargetLanguage.ENGLISH_US
                                        } else {
                                            TargetLanguage.BANGLA
                                        }
                                        Button(
                                            onClick = {
                                                tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                                targetLanguage = altTarget
                                                performTranslation(forceRefresh = true)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = themePrimary),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("fix_same_lang_target_btn")
                                        ) {
                                            Text(
                                                text = "Translate to ${altTarget.displayName.substringBefore(" ")}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else if (mismatchedScriptLang != null) {
                                        Button(
                                            onClick = {
                                                tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                                val previousSource = sourceLanguage
                                                sourceLanguage = mismatchedScriptLang
                                                if (targetLanguage == mismatchedScriptLang) {
                                                    targetLanguage = if (previousSource != mismatchedScriptLang) {
                                                        previousSource
                                                    } else if (mismatchedScriptLang == TargetLanguage.BANGLA) {
                                                        TargetLanguage.ENGLISH_US
                                                    } else {
                                                        TargetLanguage.BANGLA
                                                    }
                                                }
                                                performTranslation(forceRefresh = true)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = themePrimary),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("switch_detected_script_btn")
                                        ) {
                                            Text(
                                                text = "Switch to ${mismatchedScriptLang.displayName.substringBefore(" ")}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                            sourceLanguage = TargetLanguage.AUTO_DETECT
                                            if (mismatchedScriptLang != null && targetLanguage == mismatchedScriptLang) {
                                                targetLanguage = if (mismatchedScriptLang == TargetLanguage.BANGLA) {
                                                    TargetLanguage.ENGLISH_US
                                                } else {
                                                    TargetLanguage.BANGLA
                                                }
                                            }
                                            performTranslation(forceRefresh = true)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.55f)),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("switch_auto_detect_btn")
                                    ) {
                                        Text(
                                            text = "Auto-Detect",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = themeDark
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    AnimatedVisibility(visible = voiceController.isListening) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = themePrimary.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("voice_listening_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (voiceController.partialTranscript.isNotBlank()) {
                                        "Listening: “${voiceController.partialTranscript}”"
                                    } else {
                                        "Listening… Speak clearly now"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = themeDark,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { voiceController.stopListening() },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Stop", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    voiceController.errorMessage?.let { voiceErr ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("voice_error_recovery_bar")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = voiceErr,
                                        fontSize = 12.sp,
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
                                            contentDescription = "Dismiss voice notice",
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                            voiceController.clearError()
                                            pasteFromClipboard()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("voice_recover_paste_btn")
                                    ) {
                                        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Paste Text", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    FilledTonalButton(
                                        onClick = {
                                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                            voiceController.clearError()
                                            showSamplesDrawer = true
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("voice_recover_samples_btn")
                                    ) {
                                        Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Samples", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                            voiceController.clearError()
                                            showUrgentPhrasesSheet = true
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("voice_recover_urgent_btn")
                                    ) {
                                        Icon(
                                            Icons.Default.MedicalServices,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Urgent Cards",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Ergonomic Thumb-Zone Composer Action Row (Voice, Listen, Samples, Paste, Clear — >=48dp touch targets & 10dp spacing)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Voice Speech-to-Text Input Pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (voiceController.isListening) MaterialTheme.colorScheme.error else themePrimary.copy(alpha = 0.14f),
                            border = BorderStroke(
                                1.dp,
                                if (voiceController.isListening) MaterialTheme.colorScheme.error else themePrimary.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (voiceController.isListening) {
                                        voiceController.stopListening()
                                    } else {
                                        val voiceLang = if (sourceLanguage == TargetLanguage.AUTO_DETECT) {
                                            TargetLanguage.BANGLA
                                        } else {
                                            sourceLanguage
                                        }
                                        voiceController.startListening(voiceLang)
                                    }
                                }
                                .testTag("voice_dictation_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (voiceController.isListening) Icons.Default.Stop else Icons.Default.Mic,
                                    contentDescription = if (voiceController.isListening) "Stop voice input" else "Speak to translate",
                                    tint = if (voiceController.isListening) Color.White else themePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (voiceController.isListening) "Stop Mic" else "Voice",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (voiceController.isListening) Color.White else themePrimary
                                )
                            }
                        }
                        if (text.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = themePrimary.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { speakText(text, sourceLanguage, resolvedTextForAuto = text) }
                                    .testTag("source_tts_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = "Listen to source text",
                                        tint = themePrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Listen",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themePrimary
                                    )
                                }
                            }
                        }

                        // Inline Samples Drawer Toggle
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (showSamplesDrawer) themePrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (showSamplesDrawer) themePrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showSamplesDrawer = !showSamplesDrawer }
                                .testTag("toggle_samples_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = "Sample phrases",
                                    tint = if (showSamplesDrawer) themePrimary else themeDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Samples",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showSamplesDrawer) themePrimary else themeDark
                                )
                            }
                        }

                        // Paste Affordance
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { pasteFromClipboard() }
                                .testTag("paste_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = "Paste text",
                                    tint = themeDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Paste",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeDark
                                )
                            }
                        }

                        // Clear Affordance
                        if (text.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        text = ""
                                        result = null
                                    }
                                    .testTag("clear_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear text",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Clear",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 1-Tap Everyday Quick Shortcuts Strip
                    EverydayQuickShortcutsRow(
                        onSelectShortcut = { shortcut ->
                            text = shortcut.sourceText
                            sourceLanguage = shortcut.sourceLang
                            targetLanguage = shortcut.targetLang
                            tone = shortcut.tone
                            recordRecentLanguage(shortcut.targetLang)
                            performTranslation()
                        }
                    )

                    // Expandable Samples Drawer inside Composer
                    AnimatedVisibility(
                        visible = showSamplesDrawer,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            samplePhraseCategories.forEach { (catTitle, samples) ->
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = catTitle,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeDark
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        samples.forEach { sample ->
                                            Surface(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .heightIn(min = 48.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        text = sample.phrase
                                                        if (sourceLanguage != TargetLanguage.AUTO_DETECT) {
                                                            sourceLanguage = sample.lang
                                                        }
                                                        if (targetLanguage == sample.lang) {
                                                            targetLanguage = if (sample.lang == TargetLanguage.ENGLISH_US) {
                                                                TargetLanguage.BANGLA
                                                            } else {
                                                                TargetLanguage.ENGLISH_US
                                                            }
                                                        }
                                                        showSamplesDrawer = false
                                                        performTranslation()
                                                    }
                                                    .widthIn(max = 240.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                                border = CardDefaults.outlinedCardBorder()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(text = sample.lang.flagEmoji, fontSize = 14.sp)
                                                    Text(
                                                        text = sample.phrase,
                                                        fontSize = 12.sp,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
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

            // 3. TONE REGISTER & HONORIFIC MODEL
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (targetLanguage == TargetLanguage.BANGLA) {
                        "BANGLA HONORIFIC & TONE (তুই / তুমি / আপনি)"
                    } else {
                        "TONE REGISTER"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "3. Choose social register to calibrate formality, slang intensity, and pronoun politeness.",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Tone.values().forEach { t ->
                        val isSelected = tone == t
                        val dynamicHint = if (targetLanguage == TargetLanguage.BANGLA) {
                            when (t) {
                                Tone.CASUAL -> "তুই · Friend"
                                Tone.NEUTRAL -> "তুমি · Everyday"
                                Tone.FORMAL -> "আপনি · Polite"
                            }
                        } else {
                            t.hint
                        }
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 56.dp)
                                .clickable {
                                    tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                    if (tone == t && result != null && text.isNotBlank()) {
                                        Toast.makeText(context, "Already using ${t.label} tone", Toast.LENGTH_SHORT).show()
                                    } else {
                                        tone = t
                                        performTranslation()
                                        ContextualInterviewRepository.recordTranslatorToneShift(
                                            sourceText = text,
                                            targetLanguageLabel = targetLanguage.displayName,
                                            toneLabel = t.label
                                        )
                                    }
                                }
                                .testTag("tone_chip_${t.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) themePrimary else MaterialTheme.colorScheme.surface
                            ),
                            border = if (isSelected) BorderStroke(2.dp, themeDark) else CardDefaults.outlinedCardBorder()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = if (isSelected) "Selected" else "Unselected",
                                        tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = t.label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = dynamicHint,
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            ToneThresholdGuideCard(
                themePrimary = themePrimary,
                themeDark = themeDark,
                onToggleTick = { tactile.trigger(TactileCueProfile.LIGHT_SELECTION) }
            )

            // Live Pre-Translation Execution Plan & Tone Preview Pill
            val executionPreview = remember(text, sourceLanguage, targetLanguage, tone, downloadedPacksCount) {
                ActionCycleRepository.buildExecutionPreview(
                    text = text,
                    sourceLanguage = sourceLanguage,
                    targetLanguage = targetLanguage,
                    tone = tone,
                    downloadedPacksCount = downloadedPacksCount
                )
            }
            ExecutionPreviewPill(
                preview = executionPreview,
                themePrimary = themePrimary,
                themeDark = themeDark,
                onApplySuggestedTone = { nextTone ->
                    tone = nextTone
                    performTranslation()
                    Toast.makeText(context, "Switched to ${nextTone.label} tone", Toast.LENGTH_SHORT).show()
                }
            )

            // 4. PRIMARY TRANSLATE ACTION (Result appears immediately below!)
            val isTranslateAfforded = text.isNotBlank() && !isTranslating
            Button(
                onClick = {
                    tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                    performTranslation()
                },
                enabled = isTranslateAfforded,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("translate_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = themePrimary,
                    contentColor = Color.White,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 3.dp,
                    pressedElevation = 1.dp,
                    disabledElevation = 0.dp
                )
            ) {
                if (isTranslating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Translating…",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                } else if (text.isBlank()) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "Enter text to translate",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Enter text above to translate",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val sourceLabel = if (sourceLanguage == TargetLanguage.AUTO_DETECT) {
                        "Auto"
                    } else {
                        sourceLanguage.displayName.substringBefore(" ")
                    }
                    Text(
                        text = "Translate $sourceLabel → ${targetLanguage.displayName}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(
                visible = showDuplicateGuard,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                DuplicateTranslationGuardBanner(
                    themePrimary = themePrimary,
                    themeDark = themeDark,
                    onForceRefresh = {
                        tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                        performTranslation(forceRefresh = true)
                    },
                    onDismiss = {
                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                        showDuplicateGuard = false
                    }
                )
            }

            // Active Progress Card with immediate acknowledgement, progress bar, and timing estimate
            AnimatedVisibility(
                visible = isTranslating,
                enter = fadeIn(tween(80)) + expandVertically(tween(120)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(120))
            ) {
                val pulseTransition = rememberInfiniteTransition(label = "translation_pulse")
                val shimmerAlpha by pulseTransition.animateFloat(
                    initialValue = 0.08f,
                    targetValue = 0.22f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "shimmer_alpha"
                )
                val elapsedSecTenths = translationElapsedMs / 100L
                val formattedElapsed = "${elapsedSecTenths / 10}.${elapsedSecTenths % 10}s"
                val statusHeadline = when {
                    translationElapsedMs < 800L -> "Request received — translating…"
                    translationElapsedMs < 2500L -> "Matching idioms & tone…"
                    else -> "Still working on longer phrasing…"
                }
                val timingHint = when {
                    translationElapsedMs < 800L -> "Usually ~1–2s"
                    translationElapsedMs < 2500L -> "$formattedElapsed elapsed · ~1–2s typical"
                    else -> "$formattedElapsed elapsed"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("translation_progress_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, themeAccent.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = themePrimary
                                )
                                Text(
                                    text = statusHeadline,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = themePrimary
                                )
                            }
                            Text(
                                text = timingHint,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = themePrimary,
                            trackColor = themePrimary.copy(alpha = 0.16f)
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(16.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = shimmerAlpha))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.62f)
                                .height(16.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = shimmerAlpha))
                        )
                    }
                }
            }

            // SIGNIFIER 5: Translation Output with Clear Action Labels & Engine State Beacon
            AnimatedVisibility(
                visible = result != null && result?.translation?.isNotBlank() == true,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                result?.let { currentResult ->
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Peak-End Rule: Animated Feedback Signifier
                        AnimatedVisibility(
                            visible = copiedField != null,
                            enter = fadeIn() + slideInVertically(),
                            exit = fadeOut() + slideOutVertically()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = themePrimary,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${copiedField ?: "Text"} copied to clipboard!",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // 5. PRIMARY TRANSLATION OUTPUT (Directly below Translate button)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("result_card"),
                            shape = BhashaShapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = if (isSpeaking) BorderStroke(2.dp, themeAccent) else BorderStroke(1.5.dp, themePrimary)
                        ) {
                            Column(modifier = Modifier.padding(displayDensity.cardPaddingDp.dp)) {
                                // Top status bar: Output Language + Bookmark Star + Engine Indicator
                                val matchingHistoryItem = historyList.firstOrNull {
                                    it.sourceText.trim() == text.trim() &&
                                        it.targetLanguage == currentResult.targetLanguage &&
                                        it.tone == currentResult.tone
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = currentResult.targetLanguage.flagEmoji,
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            text = "${currentResult.targetLanguage.displayName} · ${currentResult.tone.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (matchingHistoryItem != null) {
                                            IconButton(
                                                onClick = {
                                                    TranslationHistoryRepository.toggleFavorite(matchingHistoryItem.id)
                                                    val nextMsg = if (matchingHistoryItem.isFavorite) {
                                                        "Removed from starred translations"
                                                    } else {
                                                        "Saved to starred translations ★"
                                                    }
                                                    Toast.makeText(context, nextMsg, Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("result_favorite_button")
                                            ) {
                                                Icon(
                                                    imageVector = if (matchingHistoryItem.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                                    contentDescription = if (matchingHistoryItem.isFavorite) "Remove bookmark" else "Bookmark translation",
                                                    tint = if (matchingHistoryItem.isFavorite) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }

                                        val reliabilityReport = remember(currentResult, offlinePacks) {
                                            ServiceCharacteristicsRepository.evaluateTranslationReliability(currentResult)
                                        }
                                        TranslationConfidenceBadge(
                                            report = reliabilityReport,
                                            onClick = { showReliabilityDialog = true }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                SelectionContainer {
                                    Text(
                                        text = currentResult.translation,
                                        fontSize = displayDensity.outputFontSizeSp.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        lineHeight = displayDensity.outputLineHeightSp.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                currentResult.pronunciation?.let { pron ->
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RecordVoiceOver,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = themeAccent
                                        )
                                        Text(
                                            text = pron,
                                            fontSize = 13.sp,
                                            fontStyle = FontStyle.Italic,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (currentResult.detectedDialect != null || currentResult.detectedSourceLanguage != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        currentResult.detectedSourceLanguage?.let { src ->
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "Source: $src",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = themeDark,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        currentResult.detectedDialect?.let { dialect ->
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = "Register: $dialect",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                val savedVocabEntries by VocabularyRepository.savedEntries.collectAsState()
                                val wordToSave = remember(currentResult) {
                                    if (currentResult.sourceLanguage == TargetLanguage.BANGLA) {
                                        currentResult.translation.trim()
                                    } else {
                                        currentResult.originalBangla.trim()
                                    }
                                }
                                val meaningToSave = remember(currentResult) {
                                    if (currentResult.sourceLanguage == TargetLanguage.BANGLA) {
                                        currentResult.originalBangla.trim()
                                    } else {
                                        currentResult.translation.trim()
                                    }
                                }
                                val isWordSaved = remember(wordToSave, savedVocabEntries) {
                                    VocabularyRepository.isWordSaved(wordToSave)
                                }

                                Spacer(modifier = Modifier.height(BhashaSpacing.md))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                Spacer(modifier = Modifier.height(BhashaSpacing.sm))

                                // Immediate learning actions: Listen, Save word, Copy (>=48dp targets)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(BhashaSpacing.sm),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            if (isSpeaking) {
                                                ElevenLabsTtsService.stopPlayback()
                                                tts?.stop()
                                                isPreparingAudio = false
                                                isSpeaking = false
                                            } else if (!isPreparingAudio) {
                                                speakText(currentResult.translation, currentResult.targetLanguage)
                                            }
                                        },
                                        enabled = !isPreparingAudio,
                                        shape = BhashaShapes.medium,
                                        contentPadding = PaddingValues(horizontal = BhashaSpacing.sm, vertical = 10.dp),
                                        colors = if (isSpeaking || isPreparingAudio) ButtonDefaults.outlinedButtonColors(
                                            containerColor = themePrimary.copy(alpha = 0.15f),
                                            disabledContainerColor = themePrimary.copy(alpha = 0.12f),
                                            disabledContentColor = themePrimary
                                        ) else ButtonDefaults.outlinedButtonColors(),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("tts_button")
                                    ) {
                                        if (isPreparingAudio) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(14.dp),
                                                strokeWidth = 2.dp,
                                                color = themePrimary
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (isSpeaking) Icons.Default.GraphicEq else Icons.Default.VolumeUp,
                                                contentDescription = if (isSpeaking) "Stop speech" else "Listen audio pronunciation",
                                                modifier = Modifier.size(16.dp),
                                                tint = themePrimary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(BhashaSpacing.xs))
                                        Text(
                                            text = when {
                                                isPreparingAudio -> "Loading…"
                                                isSpeaking -> "Stop"
                                                else -> "Listen"
                                            },
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = themePrimary,
                                            maxLines = 1
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            if (isWordSaved) {
                                                onOpenVocabFlashcards()
                                            } else {
                                                val added = VocabularyRepository.saveWord(
                                                    word = wordToSave,
                                                    meaning = meaningToSave,
                                                    example = currentResult.translation
                                                )
                                                Toast.makeText(
                                                    context,
                                                    if (added) "Saved to Vocab & Flashcards" else "Already saved in Vocab",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        shape = BhashaShapes.medium,
                                        contentPadding = PaddingValues(horizontal = BhashaSpacing.sm, vertical = 10.dp),
                                        colors = if (isWordSaved) ButtonDefaults.outlinedButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer
                                        ) else ButtonDefaults.outlinedButtonColors(),
                                        modifier = Modifier
                                            .weight(1.1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("save_word_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isWordSaved) Icons.Default.BookmarkAdded else Icons.Default.BookmarkAdd,
                                            contentDescription = if (isWordSaved) "Open saved word in flashcards" else "Save word to flashcards",
                                            modifier = Modifier.size(16.dp),
                                            tint = if (isWordSaved) themePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(BhashaSpacing.xs))
                                        Text(
                                            text = if (isWordSaved) "Saved" else "Save word",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }

                                    val copyLabel = currentResult.targetLanguage.displayName
                                    Button(
                                        onClick = {
                                            copyToClipboard(currentResult.translation, copyLabel)
                                            ContextualInterviewRepository.recordTranslatorCopyOrShare(
                                                isShare = false,
                                                sourceText = text,
                                                targetLanguageLabel = currentResult.targetLanguage.displayName
                                            )
                                        },
                                        shape = BhashaShapes.medium,
                                        colors = ButtonDefaults.buttonColors(containerColor = themePrimary),
                                        contentPadding = PaddingValues(horizontal = BhashaSpacing.sm, vertical = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("copy_button")
                                    ) {
                                        Icon(
                                            imageVector = if (copiedField == copyLabel) Icons.Default.Check else Icons.Default.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(BhashaSpacing.xs))
                                        Text(
                                            text = if (copiedField == copyLabel) "Copied" else "Copy",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(BhashaSpacing.sm))

                                // Direct Translate -> Tutor practice handoff + compact Share action
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(BhashaSpacing.sm),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            onPracticeInTutor(
                                                TutorPracticePrefill(
                                                    sourceText = currentResult.originalBangla,
                                                    translatedText = currentResult.translation,
                                                    targetLanguage = currentResult.targetLanguage,
                                                    tone = currentResult.tone
                                                )
                                            )
                                        },
                                        shape = BhashaShapes.medium,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("practice_in_tutor_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SmartToy,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(BhashaSpacing.xs))
                                        Text(
                                            text = "Practice this in Tutor",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                    OutlinedIconButton(
                                        onClick = {
                                            shareText(currentResult.translation)
                                            ContextualInterviewRepository.recordTranslatorCopyOrShare(
                                                isShare = true,
                                                sourceText = text,
                                                targetLanguageLabel = currentResult.targetLanguage.displayName
                                            )
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("share_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Share translation",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(BhashaSpacing.sm))

                                val workspaceInsight = remember(
                                    currentResult.originalBangla,
                                    currentResult.translation,
                                    currentResult.tone
                                ) {
                                    TranslationWorkspaceEnricher.enrich(
                                        sourceText = currentResult.originalBangla,
                                        naturalTranslation = currentResult.translation,
                                        tone = currentResult.tone
                                    )
                                }
                                TranslationWorkspaceCard(
                                    insight = workspaceInsight,
                                    isExpressionSaved = { phrase ->
                                        savedVocabEntries.any { it.word.equals(phrase.trim(), ignoreCase = true) }
                                    },
                                    onSaveExpression = { phrase, banglaMeaning, example ->
                                        val added = VocabularyRepository.saveWord(
                                            word = phrase,
                                            meaning = banglaMeaning,
                                            example = example
                                        )
                                        Toast.makeText(
                                            context,
                                            if (added) "Expression saved to Vocab" else "Already saved in Vocab",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onSpeakLine = { line ->
                                        if (!isPreparingAudio) {
                                            speakText(line, currentResult.targetLanguage)
                                        }
                                    },
                                    onChallengeEvaluated = { eval ->
                                        LearnerIntelligenceEngine.recordEvent(
                                            LearningEvent.PracticeCompleted(
                                                activityType = "translation_challenge",
                                                scenarioCategory = currentResult.tone.name.lowercase(),
                                                wasGuided = eval.evidence != LearningEvidence.INDEPENDENT,
                                                turnCount = 1
                                            )
                                        )
                                    },
                                    onOpenGuide = { onNavigateToTab(AppTab.GUIDE) }
                                )

                                Spacer(modifier = Modifier.height(BhashaSpacing.sm))

                                val commProgressMap by CommunicationRepository.progressMap.collectAsState()
                                val practiceSuggestion = remember(
                                    currentResult.sourceLanguage,
                                    currentResult.targetLanguage,
                                    currentResult.tone,
                                    currentResult.isBanglaToTarget,
                                    commProgressMap
                                ) {
                                    LearnerIntelligenceEngine.suggestPracticeFromTranslation(
                                        sourceLanguageCode = currentResult.sourceLanguage.code,
                                        targetLanguageCode = currentResult.targetLanguage.code,
                                        tone = currentResult.tone.name,
                                        isBanglaToTarget = currentResult.isBanglaToTarget,
                                        progressMap = commProgressMap
                                    )
                                }
                                TranslationToPracticeCard(
                                    suggestion = practiceSuggestion,
                                    onOpenSuggested = { suggested ->
                                        onOpenPractice(
                                            PracticePrefill(
                                                target = suggested.target,
                                                scenarioId = suggested.scenarioId,
                                                sourceTone = currentResult.tone
                                            )
                                        )
                                    },
                                    onQuickJump = { target ->
                                        onOpenPractice(
                                            PracticePrefill(
                                                target = target,
                                                scenarioId = if (target == practiceSuggestion.target) practiceSuggestion.scenarioId else null,
                                                sourceTone = currentResult.tone
                                            )
                                        )
                                    }
                                )

                                Spacer(modifier = Modifier.height(BhashaSpacing.sm))

                                // Secondary reliability, tone-match, and causal breakdown tucked behind expandable details
                                Surface(
                                    shape = BhashaShapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { isResultDetailsExpanded = !isResultDetailsExpanded }
                                        .testTag("result_details_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .padding(horizontal = BhashaSpacing.md, vertical = BhashaSpacing.sm),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (isResultDetailsExpanded) "Hide translation details" else "More details (reliability, tone & why)",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = if (isResultDetailsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = if (isResultDetailsExpanded) "Hide translation details" else "Show translation details",
                                            tint = themePrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = isResultDetailsExpanded) {
                                    Column(
                                        modifier = Modifier.padding(top = BhashaSpacing.sm),
                                        verticalArrangement = Arrangement.spacedBy(BhashaSpacing.sm)
                                    ) {
                                        val cardReliabilityReport = remember(currentResult, offlinePacks) {
                                            ServiceCharacteristicsRepository.evaluateTranslationReliability(currentResult)
                                        }
                                        val engineClarity = remember(cardReliabilityReport) {
                                            MentalModelRepository.buildEngineClarity(cardReliabilityReport)
                                        }
                                        EngineTransparencyBanner(
                                            clarity = engineClarity,
                                            onRetryWithAi = {
                                                tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                                performTranslation()
                                            },
                                            onOpenOfflinePacks = {
                                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                                showOfflinePacksSheet = true
                                            }
                                        )

                                        val evaluationSnapshot = remember(currentResult, isGoalMatchConfirmed) {
                                            ActionCycleRepository.buildEvaluationSnapshot(
                                                result = currentResult,
                                                isGoalConfirmed = isGoalMatchConfirmed
                                            )
                                        }
                                        GoalMatchCheckStrip(
                                            evaluation = evaluationSnapshot,
                                            themePrimary = themePrimary,
                                            themeDark = themeDark,
                                            onConfirmGoalMatch = {
                                                val nextConfirmed = !isGoalMatchConfirmed
                                                isGoalMatchConfirmed = nextConfirmed
                                                if (nextConfirmed) {
                                                    tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                                                    isTranslationHelpful = true
                                                    showFeedbackRecoveryStrip = false
                                                    ProcessingLevelRepository.recordGoalMatchConfirmation()
                                                    FeedbackRepository.submitFeedback(
                                                        com.example.banglatranslator.model.UserFeedback(
                                                            rating = 5,
                                                            category = com.example.banglatranslator.model.FeedbackCategory.TRANSLATION_QUALITY,
                                                            feedbackText = "Confirmed intent & tone match",
                                                            sourceContext = text,
                                                            translationContext = currentResult.translation
                                                        )
                                                    )
                                                    Toast.makeText(context, "Confirmed: fits your communication intent!", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            onCompareAlternateTone = { altTone ->
                                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                                tone = altTone
                                                isGoalMatchConfirmed = false
                                                performTranslation()
                                                Toast.makeText(context, "Comparing ${altTone.label} tone…", Toast.LENGTH_SHORT).show()
                                            }
                                        )

                                        val causalChain = remember(currentResult) {
                                            CausalStoryRepository.buildCausalChain(currentResult)
                                        }
                                        MultiFactorCausalChainCard(
                                            chain = causalChain,
                                            themePrimary = themePrimary,
                                            themeDark = themeDark,
                                            onTryCounterfactualTone = { nextTone ->
                                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                                tone = nextTone
                                                isGoalMatchConfirmed = false
                                                performTranslation()
                                                Toast.makeText(
                                                    context,
                                                    "Switched to ${nextTone.label} to show how phrasing shifts",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        )
                                    }
                                }

                                // Immediate & Unobtrusive Translation Quality Feedback
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isTranslationHelpful != null) {
                                            if (isTranslationHelpful == true) "✓ Marked accurate" else "Feedback noted"
                                        } else {
                                            "Was this translation accurate?"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isTranslationHelpful != null) themePrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (isTranslationHelpful != null) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                isTranslationHelpful = true
                                                showFeedbackRecoveryStrip = false
                                                Toast.makeText(context, "Thanks for the feedback! Marked accurate.", Toast.LENGTH_SHORT).show()
                                                FeedbackRepository.submitFeedback(
                                                    com.example.banglatranslator.model.UserFeedback(
                                                        rating = 5,
                                                        category = com.example.banglatranslator.model.FeedbackCategory.TRANSLATION_QUALITY,
                                                        feedbackText = "Accurate translation",
                                                        sourceContext = text,
                                                        translationContext = currentResult.translation
                                                    )
                                                )
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("feedback_thumb_up")
                                        ) {
                                            Icon(
                                                imageVector = if (isTranslationHelpful == true) Icons.Default.ThumbUp else Icons.Default.ThumbUpOffAlt,
                                                contentDescription = "Accurate translation",
                                                tint = if (isTranslationHelpful == true) themePrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                isTranslationHelpful = false
                                                showFeedbackRecoveryStrip = true
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("feedback_thumb_down")
                                        ) {
                                            Icon(
                                                imageVector = if (isTranslationHelpful == false) Icons.Default.ThumbDown else Icons.Default.ThumbDownOffAlt,
                                                contentDescription = "Inaccurate translation",
                                                tint = if (isTranslationHelpful == false) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { showFeedbackDialog = true },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("feedback_dialog_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ChatBubbleOutline,
                                                contentDescription = "Send detailed feedback",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }

                                FeedbackRecoveryStrip(
                                    visible = showFeedbackRecoveryStrip,
                                    currentTone = tone,
                                    onSelectToneAndRetry = { newTone ->
                                        tone = newTone
                                        showFeedbackRecoveryStrip = false
                                        performTranslation()
                                        Toast.makeText(
                                            context,
                                            "Retrying in ${newTone.label} tone…",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onOpenOfflinePacks = {
                                        showFeedbackRecoveryStrip = false
                                        showOfflinePacksSheet = true
                                    },
                                    onOpenDetailedFeedback = { issueTag ->
                                        prefilledFeedbackCategory = issueTag.feedbackCategory
                                        prefilledFeedbackText = issueTag.preFilledNote
                                        showFeedbackDialog = true
                                    },
                                    onDismiss = { showFeedbackRecoveryStrip = false }
                                )

                                // 8-Element Communication Process Live Check
                                val commSnapshot = remember(
                                    senderRole,
                                    text,
                                    sourceLanguage,
                                    targetLanguage,
                                    tone,
                                    currentResult,
                                    isTranslationHelpful,
                                    downloadedPacksCount
                                ) {
                                    CommunicationProcessRepository.analyzeFlow(
                                        senderRole = senderRole,
                                        sourceText = text,
                                        sourceLanguage = sourceLanguage,
                                        targetLanguage = targetLanguage,
                                        tone = tone,
                                        result = currentResult,
                                        isFeedbackPositive = isTranslationHelpful,
                                        downloadedPacksCount = downloadedPacksCount
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                CommunicationFlowTriggerChip(
                                    snapshot = commSnapshot,
                                    themePrimary = themePrimary,
                                    themeDark = themeDark,
                                    onClick = { showCommunicationProcessSheet = true }
                                )
                            }
                        }

                        val translatorCheckInPrompt = contextualState.activePrompt?.takeIf {
                            it.surface == ContextualObservationSurface.TRANSLATOR && !contextualState.isBusyPaused
                        }
                        AnimatedVisibility(
                            visible = translatorCheckInPrompt != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            translatorCheckInPrompt?.let { prompt ->
                                ContextualCheckInCard(
                                    prompt = prompt,
                                    themePrimary = themePrimary,
                                    themeDark = themeDark,
                                    onSelectOption = { option, selectedApp, openEndedNote ->
                                        tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                                        ContextualInterviewRepository.submitQuickAnswer(
                                            option = option,
                                            selectedExternalApp = selectedApp,
                                            openEndedNote = openEndedNote,
                                            sourceContext = text,
                                            translationContext = currentResult.translation
                                        )
                                        Toast.makeText(context, option.confirmationMessage, Toast.LENGTH_SHORT).show()
                                    },
                                    onSkipOnce = {
                                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                        ContextualInterviewRepository.dismissCurrentPrompt()
                                    },
                                    onPauseBusyNow = {
                                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                        ContextualInterviewRepository.pauseForBusyNow()
                                        Toast.makeText(
                                            context,
                                            "Got it — check-ins paused so you can focus",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }
                        }

                        val translatorWrapUp = contextualState.wrapUpSummary?.takeIf { !contextualState.isBusyPaused }
                        AnimatedVisibility(
                            visible = translatorWrapUp != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            translatorWrapUp?.let { summary ->
                                DeferredWorkflowSummaryCard(
                                    summary = summary,
                                    themePrimary = themePrimary,
                                    themeDark = themeDark,
                                    onConfirmSummary = {
                                        tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                                        ContextualInterviewRepository.confirmWrapUpSummary()
                                    },
                                    onSubmitCorrection = { correction ->
                                        tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                                        ContextualInterviewRepository.submitWrapUpCorrection(correction)
                                    },
                                    onDismiss = {
                                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                        ContextualInterviewRepository.dismissWrapUpSummary()
                                    },
                                    onPauseBusyNow = {
                                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                        ContextualInterviewRepository.pauseForBusyNow()
                                        Toast.makeText(
                                            context,
                                            "Got it — check-ins paused so you can focus",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = contextualState.isBusyPaused,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            CheckInsPausedStatusPill(
                                themePrimary = themePrimary,
                                themeDark = themeDark,
                                onResumeClick = {
                                    tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                    ContextualInterviewRepository.resumeCheckIns()
                                    Toast.makeText(
                                        context,
                                        "Optional quick check-ins resumed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }

                        // Collapsible Literal Breakdown Card
                        if (currentResult.literal.isNotBlank()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("literal_breakdown_card"),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clickable {
                                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                                val next = !isLiteralExpanded
                                                isLiteralExpanded = next
                                                uxPrefs.edit().putBoolean("expanded_literal_breakdown", next).apply()
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                            .testTag("literal_breakdown_toggle"),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "LITERAL WORD-BY-WORD",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = if (isLiteralExpanded) "Hide" else "Show",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = themePrimary
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ExpandMore,
                                                contentDescription = if (isLiteralExpanded) "Collapse literal rendering" else "Expand literal rendering",
                                                tint = themePrimary,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .rotate(if (isLiteralExpanded) 180f else 0f)
                                            )
                                        }
                                    }

                                    AnimatedVisibility(
                                        visible = isLiteralExpanded,
                                        enter = fadeIn(tween(150)) + expandVertically(tween(200)),
                                        exit = fadeOut(tween(120)) + shrinkVertically(tween(180))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 14.dp, end = 6.dp, bottom = 12.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            SelectionContainer(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = currentResult.literal,
                                                    fontSize = 14.sp,
                                                    fontStyle = FontStyle.Italic,
                                                    lineHeight = 20.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(
                                                onClick = { copyToClipboard(currentResult.literal, "Literal") },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (copiedField == "Literal") Icons.Default.Check else Icons.Default.ContentCopy,
                                                    contentDescription = "Copy Literal",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Collapsible Linguistic & Cultural Insights Card
                        if (currentResult.notes.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cultural_insights_card"),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clickable {
                                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                                val next = !isInsightsExpanded
                                                isInsightsExpanded = next
                                                uxPrefs.edit().putBoolean("expanded_cultural_insights", next).apply()
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                            .testTag("cultural_insights_toggle"),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lightbulb,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "CULTURAL INSIGHTS",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "${currentResult.notes.size} ${if (currentResult.notes.size == 1) "note" else "notes"}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ExpandMore,
                                                contentDescription = if (isInsightsExpanded) "Collapse cultural insights" else "Expand cultural insights",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .rotate(if (isInsightsExpanded) 180f else 0f)
                                            )
                                        }
                                    }

                                    AnimatedVisibility(
                                        visible = isInsightsExpanded,
                                        enter = fadeIn(tween(150)) + expandVertically(tween(200)),
                                        exit = fadeOut(tween(120)) + shrinkVertically(tween(180))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            currentResult.notes.forEach { note ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = "•",
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                    Text(
                                                        text = note,
                                                        fontSize = 13.sp,
                                                        lineHeight = 19.sp,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        val consumerSignal = remember(currentResult, dismissedTipIds) {
                            ConsumerClassificationRepository.classifyConsumptionContext(
                                inputText = currentResult.originalBangla,
                                sourceLanguage = currentResult.sourceLanguage,
                                targetLanguage = currentResult.targetLanguage,
                                tone = currentResult.tone,
                                isOfflineFallback = !currentResult.isGeminiPowered,
                                dismissedIds = dismissedTipIds
                            )
                        }
                        AnimatedVisibility(
                            visible = consumerSignal.suggestedDiscoveryTip != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            consumerSignal.suggestedDiscoveryTip?.let { tip ->
                                ProactiveDiscoveryTipCard(
                                    tip = tip,
                                    onActionClick = { target ->
                                        when (target) {
                                            DiscoveryTipTarget.OFFLINE_PACKS -> showOfflinePacksSheet = true
                                            DiscoveryTipTarget.SPLIT_CONVERSATION -> showDualMicSheet = true
                                            DiscoveryTipTarget.VOCAB_FLASHCARDS -> onOpenVocabFlashcards()
                                            DiscoveryTipTarget.GRAMMAR_GUIDE -> onNavigateToTab(AppTab.GUIDE)
                                            DiscoveryTipTarget.URGENT_PHRASES -> showUrgentPhrasesSheet = true
                                        }
                                    },
                                    onDismissTip = { tipId ->
                                        ConsumerClassificationRepository.dismissTip(tipId)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // ==========================================
            // FIRST-RUN QUICK-START CHECKLIST + STREAK RETENTION
            // ==========================================
            FirstRunQuickStartCard(
                visible = !quickStartDismissed,
                hasTranslatedSample = historyList.isNotEmpty(),
                hasOfflinePackReady = downloadedPacksCount > 0,
                hasExploredKitsOrVocab = historyList.any { it.isFavorite },
                manualCompletedSteps = manualQuickStartSteps,
                onTriggerStep = { stepId ->
                    ProductLifecycleRepository.markQuickStartStepDone(stepId)
                    when (stepId) {
                        QuickStartStepId.TRY_TONE -> {
                            tone = if (tone == Tone.CASUAL) Tone.FORMAL else Tone.CASUAL
                            performTranslation()
                            coroutineScope.launch { mainScrollState.animateScrollTo(0) }
                        }
                        QuickStartStepId.PREPARE_OFFLINE -> {
                            showOfflinePacksSheet = true
                        }
                        QuickStartStepId.EXPLORE_KITS_OR_STAR -> {
                            showStarterKitsSheet = true
                        }
                    }
                },
                onDismiss = { ProductLifecycleRepository.setQuickStartDismissed(true) }
            )

            // Streak tracker is now surfaced at the top of the main dashboard.

            // ==========================================
            // HOW IT WORKS & WHAT'S POSSIBLE (BELOW TRANSLATION)
            // ==========================================
            AnimatedVisibility(
                visible = showWelcomeOverviewCard,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("welcome_overview_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, themePrimary.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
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
                                    imageVector = Icons.Default.Explore,
                                    contentDescription = null,
                                    tint = themePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "How It Works · What's Possible",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = themeDark
                                )
                            }
                            IconButton(
                                onClick = {
                                    showWelcomeOverviewCard = false
                                    uxPrefs.edit().putBoolean("dismissed_welcome_overview", true).apply()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dismiss_welcome_overview_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Minimize welcome guide",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Text(
                            text = "• Translate Any ⇄ Any language (or Auto-Detect) with instant audio pronunciation & local history.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "• Capture real Bangla street slang, Banglish, idioms & তুই / তুমি / আপনি politeness tiers without censorship.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "• Explore bottom tabs for Phrasebook idioms, Oxford 3000/5000 Vocab, 1:1 Coaching, and Spoken Grammar.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { showAppGuideSheet = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = themePrimary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_full_tour_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "See Full Tour",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = { showUserPersonasSheet = true },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.55f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_personas_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = null,
                                    tint = themeDark,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "User Personas",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeDark
                                )
                            }

                            OutlinedButton(
                                onClick = { showRoadmapSheet = true },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.55f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_roadmap_from_welcome_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = themeDark,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "What's New",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeDark
                                )
                            }

                            TextButton(
                                onClick = {
                                    showWelcomeOverviewCard = false
                                    uxPrefs.edit().putBoolean("dismissed_welcome_overview", true).apply()
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "Got it",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (!showWelcomeOverviewCard) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HelpOutline,
                                contentDescription = null,
                                tint = themePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "How It Works & User Personas",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "3-step workflow, tabs tour & target audience profiles",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = themePrimary.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showAppGuideSheet = true }
                                    .testTag("header_guide_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Explore,
                                        contentDescription = "How the app works and what is possible",
                                        tint = themeDark,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "How It Works",
                                        color = themeDark,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showUserPersonasSheet = true }
                                    .testTag("open_personas_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Groups,
                                        contentDescription = "View and create user personas",
                                        tint = themeDark,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "User Personas",
                                        color = themeDark,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showDualMicSheet = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("overview_converse_btn")
                            ) {
                                Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(15.dp), tint = themeDark)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Converse", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = themeDark, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showRoadmapSheet = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, themePrimary.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("overview_roadmap_btn")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp), tint = themeDark)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("What's New", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = themeDark, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // ==========================================
            // RECENT TRANSLATION HISTORY SECTION
            // ==========================================
            if (historyList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recent_history_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Section Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Recent Translations",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${historyList.size}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            TextButton(
                                onClick = { showHistorySheet = true },
                                modifier = Modifier.testTag("view_all_history_btn")
                            ) {
                                Text(
                                    text = "View All",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Preview of latest 3 items
                        val recentItems = historyList.take(3)
                        recentItems.forEach { item ->
                            HistoryItemCard(
                                item = item,
                                onRestore = { restoreFromHistory(item) },
                                onToggleFavorite = { TranslationHistoryRepository.toggleFavorite(item.id) },
                                onDelete = { TranslationHistoryRepository.deleteEntry(item.id) },
                                onCopy = { copyToClipboard(item.translatedText, "history_${item.id}") },
                                onSpeak = {
                                    speakText(item.translatedText, item.targetLanguage)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
        }

        // Ergonomic Thumb-Zone Quick Action Dock (easy acquisition regardless of scroll position)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("thumb_zone_action_dock")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showHistorySheet = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("dock_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Open History",
                        modifier = Modifier.size(18.dp),
                        tint = themeDark
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "History",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeDark
                    )
                }

                OutlinedButton(
                    onClick = { showFeedbackDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("dock_feedback_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Feedback,
                        contentDescription = "Open Feedback",
                        modifier = Modifier.size(18.dp),
                        tint = themeDark
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Feedback",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeDark
                    )
                }

                Button(
                    onClick = {
                        if (text.isBlank()) {
                            pasteFromClipboard()
                        } else {
                            performTranslation()
                            coroutineScope.launch {
                                mainScrollState.animateScrollTo(0)
                            }
                        }
                    },
                    enabled = !isTranslating,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = themePrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("dock_translate_button")
                ) {
                    Icon(
                        imageVector = if (text.isBlank()) Icons.Default.ContentPaste else Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isTranslating -> "Translating…"
                            text.isBlank() -> "Paste & Translate"
                            else -> "Translate"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Full History Bottom Sheet
        if (showHistorySheet) {
            TranslationHistoryBottomSheet(
                historyList = historyList,
                onDismiss = { showHistorySheet = false },
                onRestore = { item ->
                    restoreFromHistory(item)
                    showHistorySheet = false
                },
                onToggleFavorite = { id -> TranslationHistoryRepository.toggleFavorite(id) },
                onDelete = { id -> TranslationHistoryRepository.deleteEntry(id) },
                onClearAll = { TranslationHistoryRepository.clearHistory() },
                onCopy = { content -> copyToClipboard(content, "history_sheet") },
                onSpeak = { content, lang ->
                    speakText(content, lang)
                }
            )
        }

        // Feedback Modal Bottom Sheet
        if (showFeedbackDialog) {
            FeedbackDialog(
                initialSourceContext = text,
                initialTranslationContext = result?.translation,
                initialCategory = prefilledFeedbackCategory,
                initialFeedbackText = prefilledFeedbackText,
                onDismiss = {
                    showFeedbackDialog = false
                    prefilledFeedbackCategory = FeedbackCategory.GENERAL
                    prefilledFeedbackText = ""
                },
                onSubmit = { feedback ->
                    FeedbackRepository.submitFeedback(feedback)
                    showFeedbackRecoveryStrip = false
                    Toast.makeText(context, "Feedback sent! Thank you.", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Searchable Source / Target Language Picker Bottom Sheet
        activePickerSide?.let { side ->
            val availableLanguages = when {
                useClassicBanglaLayout -> TargetLanguage.targetLanguages.filter { it != TargetLanguage.BANGLA }
                side == "source" -> TargetLanguage.sourceLanguages
                else -> TargetLanguage.targetLanguages
            }
            LanguagePickerBottomSheet(
                title = if (side == "source") "Choose Source Language" else "Choose Target Language",
                languages = availableLanguages,
                recentLanguages = recentLanguages.filter { it in availableLanguages },
                selectedLanguage = if (side == "source") sourceLanguage else targetLanguage,
                onSelect = { chosen ->
                    recordRecentLanguage(chosen)
                    if (side == "source") {
                        if (chosen == targetLanguage) {
                            targetLanguage = if (sourceLanguage != TargetLanguage.AUTO_DETECT) {
                                sourceLanguage
                            } else if (chosen != TargetLanguage.BANGLA) {
                                TargetLanguage.BANGLA
                            } else {
                                TargetLanguage.ENGLISH_US
                            }
                        }
                        sourceLanguage = chosen
                    } else {
                        if (chosen == sourceLanguage) {
                            sourceLanguage = targetLanguage
                        }
                        targetLanguage = chosen
                    }
                    activePickerSide = null
                    if (text.isNotBlank()) {
                        performTranslation()
                    }
                },
                onDismiss = { activePickerSide = null }
            )
        }

        // Interactive "How It Works & What's Possible" Bottom Sheet
        if (showAppGuideSheet) {
            AppGuideBottomSheet(
                onDismiss = { showAppGuideSheet = false },
                onNavigateToTab = { tab ->
                    showAppGuideSheet = false
                    onNavigateToTab(tab)
                },
                onTryMultilingualExample = {
                    if (useClassicBanglaLayout) {
                        setClassicLayoutMode(false)
                    }
                    sourceLanguage = TargetLanguage.AUTO_DETECT
                    targetLanguage = TargetLanguage.BANGLA
                    text = "¿Cómo estás? Muchas gracias."
                    performTranslation()
                },
                onOpenPersonas = {
                    showAppGuideSheet = false
                    showUserPersonasSheet = true
                },
                onOpenRoadmap = {
                    showAppGuideSheet = false
                    showRoadmapSheet = true
                }
            )
        }

        // Interactive "User Personas" Showcase & Builder Bottom Sheet
        if (showUserPersonasSheet) {
            UserPersonasBottomSheet(
                personas = personasList,
                onDismiss = { showUserPersonasSheet = false },
                onCreatePersona = { newPersona ->
                    UserPersonaRepository.addCustomPersona(newPersona)
                    Toast.makeText(context, "Persona \"${newPersona.name}\" saved!", Toast.LENGTH_SHORT).show()
                },
                onDeleteCustomPersona = { id ->
                    UserPersonaRepository.deleteCustomPersona(id)
                    Toast.makeText(context, "Custom persona removed", Toast.LENGTH_SHORT).show()
                },
                onTryPersonaScenario = { persona ->
                    val src = TargetLanguage.fromCodeOrName(persona.sampleSourceCode) ?: TargetLanguage.AUTO_DETECT
                    val dst = TargetLanguage.fromCodeOrName(persona.sampleTargetCode) ?: TargetLanguage.ENGLISH_US
                    if (useClassicBanglaLayout && src != TargetLanguage.BANGLA && dst != TargetLanguage.BANGLA) {
                        setClassicLayoutMode(false)
                    }
                    if (useClassicBanglaLayout && src == TargetLanguage.AUTO_DETECT) {
                        setClassicLayoutMode(false)
                    }
                    sourceLanguage = src
                    targetLanguage = dst
                    tone = persona.sampleTone
                    text = persona.samplePhrase
                    performTranslation()
                }
            )
        }

        // Split Conversation Dual-Mic Interpreter Sheet
        if (showDualMicSheet) {
            DualMicConversationSheet(
                initialSpeakerALang = if (targetLanguage == TargetLanguage.AUTO_DETECT) TargetLanguage.ENGLISH_US else targetLanguage,
                initialSpeakerBLang = if (sourceLanguage == TargetLanguage.AUTO_DETECT) TargetLanguage.BANGLA else sourceLanguage,
                onSpeakTranslation = { spokenOut, lang -> speakText(spokenOut, lang) },
                onDismiss = { showDualMicSheet = false }
            )
        }

        // Offline Downloadable Language & Regional Dialect Packs Manager Sheet
        if (showOfflinePacksSheet) {
            OfflinePacksBottomSheet(
                onUseRegionalPhrase = { dialectPhrase ->
                    text = dialectPhrase
                    sourceLanguage = TargetLanguage.BANGLA
                    if (targetLanguage == TargetLanguage.BANGLA) {
                        targetLanguage = TargetLanguage.ENGLISH_US
                    }
                    performTranslation()
                },
                onDismiss = { showOfflinePacksSheet = false }
            )
        }

        // What's New & Capability Roadmap Sheet
        if (showRoadmapSheet) {
            CapabilityRoadmapBottomSheet(
                onDismiss = { showRoadmapSheet = false },
                onTriggerCapability = { target ->
                    when (target) {
                        RoadmapActionTarget.VOICE_INPUT -> {
                            coroutineScope.launch { mainScrollState.animateScrollTo(0) }
                            val voiceLang = if (sourceLanguage == TargetLanguage.AUTO_DETECT) TargetLanguage.BANGLA else sourceLanguage
                            voiceController.startListening(voiceLang)
                        }
                        RoadmapActionTarget.DUAL_MIC_CONVERSATION -> showDualMicSheet = true
                        RoadmapActionTarget.VOCAB_FLASHCARDS -> onOpenVocabFlashcards()
                        RoadmapActionTarget.OFFLINE_PACKS -> showOfflinePacksSheet = true
                        RoadmapActionTarget.TRANSLATOR_TONE -> coroutineScope.launch { mainScrollState.animateScrollTo(0) }
                        RoadmapActionTarget.SPOKEN_GUIDE -> onNavigateToTab(AppTab.GUIDE)
                    }
                }
            )
        }

        // Urgent Medical, Transit & Document Counter Card Sheet
        if (showUrgentPhrasesSheet) {
            UrgentPhrasesBottomSheet(
                onSpeakPhrase = { phraseText, lang -> speakText(phraseText, lang) },
                onSendToTranslator = { phraseText, srcLang ->
                    text = phraseText
                    sourceLanguage = srcLang
                    if (targetLanguage == srcLang) {
                        targetLanguage = TargetLanguage.BANGLA
                    }
                    tone = Tone.FORMAL
                    performTranslation()
                },
                onDismiss = { showUrgentPhrasesSheet = false }
            )
        }

        // Translation Confidence & Source Engine Reliability Diagnostic Dialog
        if (showReliabilityDialog) {
            result?.let { currentResult ->
                val report = ServiceCharacteristicsRepository.evaluateTranslationReliability(currentResult)
                TranslationReliabilityDialog(
                    report = report,
                    onRetryWithAi = { performTranslation() },
                    onOpenOfflinePacks = { showOfflinePacksSheet = true },
                    onDismiss = { showReliabilityDialog = false }
                )
            }
        }

        // Curated Starter Kits (Traveler & Fluency Learner Workflow Bundles)
        if (showStarterKitsSheet) {
            StarterKitsBottomSheet(
                downloadedPacksCount = downloadedPacksCount,
                onOpenOfflinePacks = { showOfflinePacksSheet = true },
                onOpenUrgentSos = { showUrgentPhrasesSheet = true },
                onLaunchFlashcards = { onOpenVocabFlashcards() },
                onOpenSpokenGuide = { onNavigateToTab(AppTab.GUIDE) },
                onOpenCoachingPlans = { onNavigateToTab(AppTab.COACHING) },
                onDismiss = { showStarterKitsSheet = false }
            )
        }

        // Display Comfort & Density Sheet (Compact vs Relaxed)
        if (showDisplayDensitySheet) {
            DisplayDensityBottomSheet(
                selectedMode = displayDensity,
                onSelectMode = { ProductDecisionsRepository.setDisplayDensity(it) },
                onDismiss = { showDisplayDensitySheet = false }
            )
        }

        // Unified Help & Support Center Sheet
        if (showSupportCenterSheet) {
            SupportCenterBottomSheet(
                downloadedPacksCount = downloadedPacksCount,
                totalPacksCount = offlinePacks.size + regionalOfflinePacks.size,
                currentDensity = displayDensity,
                feedbackCount = feedbackList.size,
                shareCount = referralShareCount,
                onAction = { actionTarget ->
                    when (actionTarget) {
                        SupportActionTarget.ACKNOWLEDGE_RULES_AND_REGULATIONS -> Unit
                        SupportActionTarget.OPEN_OFFLINE_PACKS -> showOfflinePacksSheet = true
                        SupportActionTarget.OPEN_URGENT_SOS -> showUrgentPhrasesSheet = true
                        SupportActionTarget.OPEN_DISPLAY_DENSITY -> showDisplayDensitySheet = true
                        SupportActionTarget.OPEN_APP_GUIDE -> showAppGuideSheet = true
                        SupportActionTarget.OPEN_FEEDBACK -> showFeedbackDialog = true
                        SupportActionTarget.OPEN_SHARE_INVITE -> showShareInviteSheet = true
                    }
                },
                onOpenCommunicationInspector = {
                    showSupportCenterSheet = false
                    showCommunicationProcessSheet = true
                },
                onDismiss = { showSupportCenterSheet = false }
            )
        }

        // Long-Form Multi-Paragraph Document Studio Sheet
        if (showDocumentStudioSheet) {
            DocumentStudioBottomSheet(
                initialSourceLanguage = sourceLanguage,
                initialTargetLanguage = targetLanguage,
                initialTone = tone,
                onSpeakText = { spokenText, lang -> speakText(spokenText, lang) },
                onDismiss = { showDocumentStudioSheet = false }
            )
        }

        // Lightweight Zero-Typing Pocket Quick Card Sheet
        if (showPocketCardSheet) {
            PocketQuickCardBottomSheet(
                onSpeakPhrase = { phraseText, lang -> speakText(phraseText, lang) },
                onSendToTranslator = { phraseText ->
                    text = phraseText
                    sourceLanguage = TargetLanguage.BANGLA
                    if (targetLanguage == TargetLanguage.BANGLA) {
                        targetLanguage = TargetLanguage.ENGLISH_US
                    }
                    performTranslation()
                },
                onDismiss = { showPocketCardSheet = false }
            )
        }

        // Shareable Invite & Cultural Nuance Preview Sheet
        if (showShareInviteSheet) {
            ShareInvitePreviewSheet(
                currentSourceText = text,
                currentTranslatedText = result?.translation,
                shareCount = referralShareCount,
                onCopyInvite = { payload ->
                    copyToClipboard(payload, "invite_preview")
                    ServiceCharacteristicsRepository.recordAppShare()
                },
                onShareInvite = { payload ->
                    ServiceCharacteristicsRepository.recordAppShare()
                    shareText(payload)
                },
                onDismiss = { showShareInviteSheet = false }
            )
        }

        // Interactive 8-Element Communication Process Inspector Sheet
        if (showCommunicationProcessSheet) {
            val activeSnapshot = remember(
                senderRole,
                text,
                sourceLanguage,
                targetLanguage,
                tone,
                result,
                isTranslationHelpful,
                downloadedPacksCount
            ) {
                CommunicationProcessRepository.analyzeFlow(
                    senderRole = senderRole,
                    sourceText = text,
                    sourceLanguage = sourceLanguage,
                    targetLanguage = targetLanguage,
                    tone = tone,
                    result = result,
                    isFeedbackPositive = isTranslationHelpful,
                    downloadedPacksCount = downloadedPacksCount
                )
            }
            CommunicationProcessBottomSheet(
                snapshot = activeSnapshot,
                lastUsedMediaChannel = lastUsedMediaChannel,
                onSelectSenderRole = { role -> CommunicationProcessRepository.setSenderRole(role) },
                onSelectReceiverTone = { newTone ->
                    if (tone != newTone) {
                        tone = newTone
                        if (text.isNotBlank()) {
                            performTranslation()
                        }
                    }
                },
                onMediaSpeak = {
                    val active = result
                    if (active != null) {
                        speakText(active.translation, active.targetLanguage)
                    } else {
                        Toast.makeText(context, "Translate a phrase first to hear audio", Toast.LENGTH_SHORT).show()
                    }
                },
                onMediaCopy = {
                    val active = result
                    if (active != null) {
                        copyToClipboard(active.translation, active.targetLanguage.displayName)
                    } else {
                        Toast.makeText(context, "Translate a phrase first to copy", Toast.LENGTH_SHORT).show()
                    }
                },
                onMediaShareCard = { showShareInviteSheet = true },
                onMediaLiveMic = { showDualMicSheet = true },
                onMediaDocStudio = { showDocumentStudioSheet = true },
                onFeedbackPositive = {
                    isTranslationHelpful = true
                    showFeedbackRecoveryStrip = false
                    Toast.makeText(context, "Marked natural — thanks!", Toast.LENGTH_SHORT).show()
                    result?.let { currentResult ->
                        FeedbackRepository.submitFeedback(
                            com.example.banglatranslator.model.UserFeedback(
                                rating = 5,
                                category = FeedbackCategory.TRANSLATION_QUALITY,
                                feedbackText = "Natural communication (8-element check)",
                                sourceContext = text,
                                translationContext = currentResult.translation
                            )
                        )
                    }
                },
                onFeedbackNeedsFix = {
                    isTranslationHelpful = false
                    showCommunicationProcessSheet = false
                    showFeedbackRecoveryStrip = true
                },
                onFeedbackOpenNote = { showFeedbackDialog = true },
                onNoiseFix = { fixAction ->
                    when (fixAction) {
                        NoiseFixAction.OPEN_OFFLINE_PACKS -> {
                            showCommunicationProcessSheet = false
                            showOfflinePacksSheet = true
                        }
                        NoiseFixAction.SWITCH_TONE_CASUAL -> {
                            tone = Tone.CASUAL
                            if (text.isNotBlank()) performTranslation()
                        }
                        NoiseFixAction.SWITCH_TONE_FORMAL -> {
                            tone = Tone.FORMAL
                            if (text.isNotBlank()) performTranslation()
                        }
                        NoiseFixAction.OPEN_URGENT_CARDS -> {
                            showCommunicationProcessSheet = false
                            showUrgentPhrasesSheet = true
                        }
                        NoiseFixAction.OPEN_FEEDBACK -> {
                            showCommunicationProcessSheet = false
                            showFeedbackDialog = true
                        }
                    }
                },
                onDismiss = { showCommunicationProcessSheet = false }
            )
        }
    }
}

/**
 * Searchable ModalBottomSheet for selecting any source or target language
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerBottomSheet(
    title: String,
    languages: List<TargetLanguage>,
    recentLanguages: List<TargetLanguage>,
    selectedLanguage: TargetLanguage,
    onSelect: (TargetLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredLanguages = remember(languages, searchQuery) {
        if (searchQuery.isBlank()) {
            languages
        } else {
            languages.filter {
                it.displayName.contains(searchQuery, ignoreCase = true) ||
                    it.localizedName.contains(searchQuery, ignoreCase = true) ||
                    it.code.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("language_picker_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close language picker",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("language_picker_search"),
                placeholder = { Text("Search language (e.g. Spanish, Bangla, Arabic)…") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search languages",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear language search")
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            // Familiar "Recent languages" quick strip at the top when not searching
            if (searchQuery.isBlank() && recentLanguages.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "RECENT LANGUAGES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentLanguages.forEach { recent ->
                            val isRecentSelected = recent == selectedLanguage
                            FilterChip(
                                selected = isRecentSelected,
                                onClick = { onSelect(recent) },
                                label = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(text = recent.flagEmoji, fontSize = 14.sp)
                                        Text(
                                            text = recent.displayName.substringBefore(" "),
                                            fontSize = 12.sp,
                                            fontWeight = if (isRecentSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TealPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("recent_lang_${recent.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                filteredLanguages.forEach { lang ->
                    val isSelected = lang == selectedLanguage
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = if (isSelected) BorderStroke(1.5.dp, TealPrimary) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(lang) }
                            .testTag("picker_lang_${lang.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(text = lang.flagEmoji, fontSize = 22.sp)
                                Column {
                                    Text(
                                        text = lang.displayName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (isSelected) TealDark else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = lang.localizedName,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = TealPrimary,
                                    modifier = Modifier.size(20.dp)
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
 * Compact item card for history entries
 */
@Composable
fun HistoryItemCard(
    item: TranslationHistoryItem,
    onRestore: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onRestore)
            .testTag("history_item_${item.id}"),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Header: Badges & Timestamp & Action icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        val srcLabel = item.resolvedSourceLanguage().displayName.substringBefore(" ")
                        val tgtLabel = item.targetLanguage.displayName.substringBefore(" ")
                        val directionLabel = "$srcLabel → $tgtLabel"
                        Text(
                            text = directionLabel,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    if (!item.detectedDialect.isNullOrEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = item.detectedDialect,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    Text(
                        text = formatRelativeTime(item.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("fav_btn_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (item.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = if (item.isFavorite) "Remove from favorites" else "Add to favorites",
                            tint = if (item.isFavorite) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_btn_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete from history",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Source Text (Bangla)
            Text(
                text = item.sourceText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Translated Text
            Text(
                text = item.translatedText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Bottom actions bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tap to load into editor ↗",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onSpeak,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Pronounce",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy translation",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full Translation History Bottom Sheet Modal
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslationHistoryBottomSheet(
    historyList: List<TranslationHistoryItem>,
    onDismiss: () -> Unit,
    onRestore: (TranslationHistoryItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDelete: (String) -> Unit,
    onClearAll: () -> Unit,
    onCopy: (String) -> Unit,
    onSpeak: (String, TargetLanguage) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showOnlyFavorites by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val filteredList = remember(historyList, searchQuery, showOnlyFavorites) {
        historyList.filter { item ->
            val matchesFilter = !showOnlyFavorites || item.isFavorite
            val matchesSearch = searchQuery.isBlank() ||
                    item.sourceText.contains(searchQuery, ignoreCase = true) ||
                    item.translatedText.contains(searchQuery, ignoreCase = true) ||
                    (item.detectedDialect?.contains(searchQuery, ignoreCase = true) == true)
            matchesFilter && matchesSearch
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("translation_history_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row: Title + Clear all + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Translation History",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (historyList.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearConfirmDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("clear_all_history_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear all history",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_history_sheet_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_input"),
                placeholder = { Text("Search translated phrases, slang or dialects...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = !showOnlyFavorites,
                    onClick = { showOnlyFavorites = false },
                    label = { Text("All (${historyList.size})") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.FormatListBulleted,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )

                FilterChip(
                    selected = showOnlyFavorites,
                    onClick = { showOnlyFavorites = true },
                    label = { Text("★ Starred (${historyList.count { it.isFavorite }})") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (showOnlyFavorites) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }

            // Content List or Empty State
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (showOnlyFavorites) Icons.Default.StarBorder else Icons.Default.HistoryEdu,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = if (showOnlyFavorites) "No starred translations yet" else "No matching translations found",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (showOnlyFavorites) "Tap the star icon on any entry to bookmark it" else "Translate phrases to build your local translation history",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    filteredList.forEach { item ->
                        HistoryItemCard(
                            item = item,
                            onRestore = { onRestore(item) },
                            onToggleFavorite = { onToggleFavorite(item.id) },
                            onDelete = { onDelete(item.id) },
                            onCopy = { onCopy(item.translatedText) },
                            onSpeak = { onSpeak(item.translatedText, item.targetLanguage) }
                        )
                    }
                }
            }
        }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Clear All Translation History?") },
            text = { Text("This will permanently remove all saved translations from this device. Bookmarked items will also be removed.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAll()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Helper to display relative timestamps (e.g., Just now, 5m ago, 2h ago, Yesterday)
 */
fun formatRelativeTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        seconds < 45 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> {
            val sdf = java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault())
            sdf.format(java.util.Date(timestamp))
        }
    }
}

