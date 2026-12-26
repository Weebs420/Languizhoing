package com.example.banglatranslator.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.analytics.LearningFunnelStage
import com.example.banglatranslator.analytics.LearningOutcomeTracker
import com.example.banglatranslator.data.AiTutorLocalStore
import com.example.banglatranslator.data.FlashcardSrsRepository
import com.example.banglatranslator.data.VocabularyRepository
import com.example.banglatranslator.data.communication.CommunicationAcademyRepository
import com.example.banglatranslator.data.communication.CommunicationRepository
import com.example.banglatranslator.data.intelligence.DeterministicPlanRules
import com.example.banglatranslator.data.intelligence.LearnerIntelligenceEngine
import com.example.banglatranslator.data.intelligence.SevenStepJourneyEvaluator
import com.example.banglatranslator.data.intelligence.SevenStepJourneyStage
import com.example.banglatranslator.model.communication.CommunicationCategory
import com.example.banglatranslator.model.communication.CommunicationScenario
import com.example.banglatranslator.model.intelligence.LearningEvent
import com.example.banglatranslator.model.intelligence.RecommendedTarget
import com.example.banglatranslator.onboarding.LearnerOnboardingStore
import com.example.banglatranslator.ui.PracticePrefill
import com.example.banglatranslator.ui.components.communication.CommunicationScenarioCard
import com.example.banglatranslator.ui.components.communication.JourneyGradientHeader
import com.example.banglatranslator.ui.components.communication.RoleplayMissionBrief
import com.example.banglatranslator.ui.components.communication.RoleplaySetupConfig
import com.example.banglatranslator.ui.components.communication.RoleplaySetupSheet
import com.example.banglatranslator.ui.components.intelligence.CoachAssistHandoffCard
import com.example.banglatranslator.ui.components.intelligence.DailyCommunicationMissionCard
import com.example.banglatranslator.ui.components.intelligence.LearnerOnboardingSheet
import com.example.banglatranslator.ui.components.intelligence.RecommendedNextCard
import com.example.banglatranslator.ui.components.intelligence.SevenStepJourneyCard
import com.example.banglatranslator.ui.components.intelligence.TodaysLearningPlanCard
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.BhashaSpacing
import com.example.banglatranslator.ui.theme.EvidenceGuided
import com.example.banglatranslator.ui.theme.EvidenceGuidedBg
import com.example.banglatranslator.ui.theme.EvidenceIndependent
import com.example.banglatranslator.ui.theme.EvidenceIndependentBg
import com.example.banglatranslator.ui.theme.StreakFlameActive
import com.example.banglatranslator.ui.theme.StreakFlameSoft

/**
 * Unified Practice Studio (Hybrid: Modern Premium AI + Gamified Learning):
 * 0 = Roleplay (Real-life Conversation Simulator)
 * 1 = Listen (Active Listening Lab + News Headlines)
 * 2 = Questions (Question Builder)
 * 3 = Loops (Structured English Grammar Loop via TutorSessionScreen)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeHubScreen(
    onOpenGuide: () -> Unit = {},
    onOpenCoach: () -> Unit = {},
    onOpenVocab: () -> Unit = {},
    onOpenTranslate: () -> Unit = {},
    onOpenTutor: () -> Unit = {},
    practicePrefill: PracticePrefill? = null,
    onPracticePrefillConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        CommunicationRepository.init(context)
        CommunicationAcademyRepository.init(context)
        LearnerIntelligenceEngine.init(context)
        VocabularyRepository.init(context)
        FlashcardSrsRepository.init(context)
        LearnerOnboardingStore.init(context)
        runCatching { AiTutorLocalStore.init(context.applicationContext) }
    }

    var selectedSubTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf(CommunicationCategory.ALL) }
    var activeScenario by remember { mutableStateOf<CommunicationScenario?>(null) }
    var pendingSetupScenario by remember { mutableStateOf<CommunicationScenario?>(null) }
    var lastRoleplayConfig by remember { mutableStateOf(RoleplaySetupConfig()) }
    var showGrammarLoop by remember { mutableStateOf(false) }
    var showOnboardingSheet by remember { mutableStateOf(false) }
    var coachAssistRefreshKey by remember { mutableIntStateOf(0) }
    var activePracticePhrase by remember { mutableStateOf<String?>(null) }
    var activeSourcePhrase by remember { mutableStateOf<String?>(null) }

    val progressMap by CommunicationRepository.progressMap.collectAsState()
    val summary by CommunicationRepository.summary.collectAsState()
    val loopSnapshot by CommunicationAcademyRepository.loopSnapshot.collectAsState()
    val savedVocab by VocabularyRepository.savedEntries.collectAsState()
    val srsProgress by FlashcardSrsRepository.progressMap.collectAsState()
    val completedMissionIds by LearnerIntelligenceEngine.completedMissionStepIds.collectAsState()
    val intelligenceEvents by LearnerIntelligenceEngine.recentEvents.collectAsState()
    val lastTranslationMeta by LearnerIntelligenceEngine.lastTranslationMeta.collectAsState()
    val onboardingPrefs by LearnerOnboardingStore.preferences.collectAsState()
    val recommendationFeedbackRecords by LearningOutcomeTracker.feedbackRecords.collectAsState()

    val dueVocabCount = remember(savedVocab, srsProgress) {
        val nowMs = System.currentTimeMillis()
        val dueSaved = savedVocab.count { entry ->
            val p = srsProgress[entry.id]
            p == null || p.nextReviewEpochMs <= nowMs
        }
        val dueReviewed = srsProgress.values.count { it.nextReviewEpochMs <= nowMs }
        maxOf(dueSaved, dueReviewed)
    }

    val recommendedAction = remember(summary, loopSnapshot, dueVocabCount, progressMap, intelligenceEvents) {
        LearnerIntelligenceEngine.buildRecommendedActions(
            commSummary = summary,
            loopSnapshot = loopSnapshot,
            dueVocabCount = dueVocabCount,
            progressMap = progressMap
        ).firstOrNull()
    }

    val dailyMission = remember(summary, dueVocabCount, progressMap, completedMissionIds) {
        LearnerIntelligenceEngine.buildDailyMission(
            commSummary = summary,
            dueVocabCount = dueVocabCount,
            progressMap = progressMap
        )
    }

    val recurringErrors = remember(intelligenceEvents, summary.totalCompletedSessions) {
        runCatching { AiTutorLocalStore.loadRecurringErrors() }.getOrDefault(emptyList())
    }

    val todaysPlan = remember(
        dueVocabCount,
        recurringErrors,
        progressMap,
        summary.totalCompletedSessions,
        onboardingPrefs.learningGoal,
        onboardingPrefs.dailyMinutes
    ) {
        DeterministicPlanRules.buildTodaysPlan(
            dueVocabCount = dueVocabCount,
            recurringErrors = recurringErrors,
            progressMap = progressMap,
            totalCompletedSessions = summary.totalCompletedSessions,
            goal = onboardingPrefs.learningGoal,
            dailyMinutes = onboardingPrefs.dailyMinutes
        )
    }

    val sevenStepSnapshot = remember(
        lastTranslationMeta,
        intelligenceEvents,
        savedVocab.size,
        summary,
        recurringErrors
    ) {
        val hasTranslation = lastTranslationMeta != null ||
            intelligenceEvents.any { it is LearningEvent.TranslationCompleted }
        val hasListening = intelligenceEvents.any { it is LearningEvent.ListeningCompleted }
        SevenStepJourneyEvaluator.evaluate(
            hasTranslation = hasTranslation,
            hasUnderstoodExplanation = hasTranslation && recurringErrors.isNotEmpty() || loopSnapshot.weeklyCompletedLoops > 0,
            hasListeningActivity = hasListening,
            hasSavedVocab = savedVocab.isNotEmpty(),
            hasRoleplayAttempt = summary.totalCompletedSessions > 0,
            hasFeedbackEvidence = summary.totalGuidedTurns > 0 || summary.totalIndependentTurns > 0 || recurringErrors.isNotEmpty(),
            hasIndependentDemonstration = summary.totalIndependentTurns > 0
        )
    }

    val coachAssistSuggestion = remember(progressMap, coachAssistRefreshKey) {
        LearnerIntelligenceEngine.evaluateCoachAssist(progressMap = progressMap)
    }

    fun launchTarget(target: RecommendedTarget, scenarioId: String?, openSetupForPhrase: Boolean = false) {
        when (target) {
            RecommendedTarget.ROLEPLAY -> {
                val targetScenario = scenarioId?.let { CommunicationRepository.scenarioById(it) }
                    ?: CommunicationRepository.scenarios.firstOrNull()
                if (targetScenario != null) {
                    if (openSetupForPhrase) {
                        pendingSetupScenario = targetScenario
                    } else {
                        activeScenario = targetScenario
                    }
                }
            }
            RecommendedTarget.LISTEN -> selectedSubTab = 1
            RecommendedTarget.QUESTIONS -> selectedSubTab = 2
            RecommendedTarget.LOOPS -> selectedSubTab = 3
            RecommendedTarget.VOCAB -> onOpenVocab()
            RecommendedTarget.COACH -> onOpenCoach()
        }
    }

    LaunchedEffect(practicePrefill?.id) {
        val prefill = practicePrefill ?: return@LaunchedEffect
        CommunicationRepository.init(context)
        val hasPhrase = !prefill.phraseToPractice.isNullOrBlank()
        if (hasPhrase) {
            activePracticePhrase = prefill.phraseToPractice?.trim()
            activeSourcePhrase = prefill.sourcePhrase?.trim()?.takeIf { it.isNotBlank() }
        }
        launchTarget(
            target = prefill.target,
            scenarioId = prefill.scenarioId,
            openSetupForPhrase = hasPhrase && prefill.target == RecommendedTarget.ROLEPLAY
        )
        onPracticePrefillConsumed()
    }

    activeScenario?.let { scenario ->
        ConversationSimulatorScreen(
            scenario = scenario,
            onBack = { activeScenario = null },
            onPracticeAnother = { activeScenario = null },
            targetPhrase = activePracticePhrase,
            modifier = modifier
        )
        return
    }

    if (showGrammarLoop) {
        TutorSessionScreen(
            onBack = { showGrammarLoop = false },
            modifier = modifier
        )
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        JourneyGradientHeader(
            title = "Practice Studio",
            subtitle = "Understand • Listen • Question • Reflect",
            badgeText = null,
            onActionClick = onOpenGuide,
            actionIcon = Icons.Default.School,
            actionDescription = "Open Spoken & Grammar Guide"
        )

        PrimaryTabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            val tabs = listOf(
                "Roleplay" to Icons.Default.Forum,
                "Listen" to Icons.Default.Headphones,
                "Questions" to Icons.Default.HelpOutline,
                "Loops" to Icons.Default.FactCheck
            )
            tabs.forEachIndexed { index, (label, icon) ->
                Tab(
                    selected = selectedSubTab == index,
                    onClick = { selectedSubTab = index },
                    text = {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (selectedSubTab == index) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("practice_tab_${label.lowercase()}")
                )
            }
        }

        activePracticePhrase?.let { phrase ->
            Surface(
                shape = BhashaShapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = BhashaSpacing.lg, vertical = 8.dp)
                    .testTag("practice_carried_phrase_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Phrase to practice",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "\"$phrase\"",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        activeSourcePhrase?.let { source ->
                            Text(
                                text = source,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            activePracticePhrase = null
                            activeSourcePhrase = null
                        },
                        modifier = Modifier.testTag("practice_dismiss_phrase_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss phrase to practice",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        when (selectedSubTab) {
            0 -> {
                val filteredScenarios = remember(selectedCategory) {
                    CommunicationRepository.scenariosForCategory(selectedCategory)
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(BhashaSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Non-blocking learner setup chip
                    item(key = "personalize_plan_chip") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            FilterChip(
                                selected = onboardingPrefs.completed,
                                onClick = { showOnboardingSheet = true },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (onboardingPrefs.completed) {
                                            "Goal: ${onboardingPrefs.learningGoal.label} · ${onboardingPrefs.dailyMinutes}m"
                                        } else {
                                            "Personalize my plan"
                                        },
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("practice_personalize_plan_chip")
                            )
                        }
                    }

                    item(key = "todays_learning_plan_card") {
                        TodaysLearningPlanCard(
                            tasks = todaysPlan,
                            goalLabel = onboardingPrefs.learningGoal.label,
                            dailyMinutes = onboardingPrefs.dailyMinutes,
                            onTaskClick = { task ->
                                launchTarget(task.target, task.scenarioId, openSetupForPhrase = task.target == RecommendedTarget.ROLEPLAY)
                            }
                        )
                    }

                    item(key = "seven_step_journey_card") {
                        SevenStepJourneyCard(
                            snapshot = sevenStepSnapshot,
                            onStepClick = { stage ->
                                when (stage) {
                                    SevenStepJourneyStage.TRANSLATE, SevenStepJourneyStage.UNDERSTAND -> onOpenTranslate()
                                    SevenStepJourneyStage.LISTEN -> selectedSubTab = 1
                                    SevenStepJourneyStage.SAVE -> onOpenVocab()
                                    SevenStepJourneyStage.ROLEPLAY, SevenStepJourneyStage.DEMONSTRATE -> launchTarget(RecommendedTarget.ROLEPLAY, null)
                                    SevenStepJourneyStage.FEEDBACK -> onOpenTutor()
                                }
                            }
                        )
                    }

                    // Hybrid AI + Gamified Weekly Learning Loop Hero Card
                    item {
                        val goal = loopSnapshot.weeklyGoalLoops.coerceAtLeast(1)
                        val progress = (loopSnapshot.weeklyCompletedLoops.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
                        val goalHit = loopSnapshot.weeklyCompletedLoops >= goal

                        Card(
                            shape = BhashaShapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (goalHit) StreakFlameActive.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("practice_summary_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = StreakFlameSoft
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Bolt,
                                                contentDescription = null,
                                                tint = StreakFlameActive,
                                                modifier = Modifier
                                                    .padding(4.dp)
                                                    .size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "Weekly Learning Loops",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "${loopSnapshot.weeklyCompletedLoops} / $goal",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (goalHit) StreakFlameActive else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.testTag("weekly_loops_counter")
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (goalHit) StreakFlameActive else MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = BhashaShapes.medium,
                                        color = EvidenceIndependentBg,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "${summary.totalIndependentTurns}",
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = EvidenceIndependent
                                            )
                                            Text(
                                                text = "Independent",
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
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "${summary.totalGuidedTurns}",
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = EvidenceGuided
                                            )
                                            Text(
                                                text = "Guided",
                                                fontSize = 11.sp,
                                                color = EvidenceGuided
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = BhashaShapes.medium,
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "${loopSnapshot.totalCompletedLoops}",
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "All Loops",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "Complete a Roleplay, Listening paraphrase, or Question drill to finish a loop. Guided turns never count as independent evidence.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    lastTranslationMeta?.let { meta ->
                        item(key = "last_translation_context") {
                            Surface(
                                shape = BhashaShapes.medium,
                                color = EvidenceIndependentBg.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("practice_translation_context_banner")
                            ) {
                                Text(
                                    text = "Synced from your latest ${meta.tone} translation (${meta.languagePair.replace("_", " → ").uppercase()}). Recommendations below adapt automatically.",
                                    fontSize = 11.sp,
                                    color = EvidenceIndependent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    recommendedAction?.let { action ->
                        item(key = "recommended_next") {
                            val recommendationKey = "${action.target.name}_${action.scenarioId ?: "default"}"
                            val latestFeedback = remember(recommendationFeedbackRecords, recommendationKey) {
                                recommendationFeedbackRecords.lastOrNull { it.recommendationKey == recommendationKey }?.option
                            }
                            RecommendedNextCard(
                                action = action,
                                onLaunch = { launchTarget(it.target, it.scenarioId) },
                                selectedFeedback = latestFeedback,
                                onFeedbackSelected = { option ->
                                    LearningOutcomeTracker.recordRecommendationFeedback(recommendationKey, option)
                                }
                            )
                        }
                    }

                    item(key = "daily_mission") {
                        DailyCommunicationMissionCard(
                            mission = dailyMission,
                            onToggleStep = { stepId ->
                                LearnerIntelligenceEngine.toggleMissionStep(stepId)
                            },
                            onLaunchStep = { step ->
                                launchTarget(step.target, step.scenarioId)
                            }
                        )
                    }

                    coachAssistSuggestion?.let { suggestion ->
                        item(key = "coach_assist_handoff") {
                            CoachAssistHandoffCard(
                                suggestion = suggestion,
                                onConsentOpenCoach = onOpenCoach,
                                onDismiss = {
                                    LearnerIntelligenceEngine.dismissCoachAssistForToday()
                                    coachAssistRefreshKey += 1
                                }
                            )
                        }
                    }

                    // Category Filters
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CommunicationCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = { selectedCategory = category },
                                    label = { Text(category.label, fontSize = 12.sp) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("practice_filter_${category.name.lowercase()}")
                                )
                            }
                        }
                    }

                    items(filteredScenarios, key = { it.id }) { scenario ->
                        val record = progressMap[scenario.id] ?: CommunicationRepository.progressFor(scenario.id)
                        CommunicationScenarioCard(
                            scenario = scenario,
                            progress = record,
                            onStartClick = { pendingSetupScenario = scenario }
                        )
                    }
                }
            }

            1 -> {
                ActiveListeningLabContent(modifier = Modifier.fillMaxSize())
            }

            2 -> {
                QuestionBuilderContent(modifier = Modifier.fillMaxSize())
            }

            3 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(BhashaSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
                                text = "English Grammar Loop",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Structured 4-step mastery loop: Explain → Guided Practice → Independent Practice → Local Evidence. Never invents CEFR grades or percentages.",
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(2.dp))
                            Button(
                                onClick = { showGrammarLoop = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("open_grammar_loop_from_hub_btn"),
                                shape = BhashaShapes.medium
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open Grammar Loop", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOnboardingSheet) {
        LearnerOnboardingSheet(
            initialPreferences = onboardingPrefs,
            onSave = { updated ->
                LearnerOnboardingStore.save(updated)
                LearningOutcomeTracker.recordFunnelStage(LearningFunnelStage.ONBOARDING)
                showOnboardingSheet = false
            },
            onSkip = {
                LearnerOnboardingStore.skip()
                showOnboardingSheet = false
            }
        )
    }

    pendingSetupScenario?.let { scenario ->
        val missionBrief = remember(scenario) {
            val aiRole = when (scenario.category) {
                CommunicationCategory.WORKPLACE -> "Colleague or Manager"
                CommunicationCategory.INTERVIEW -> "Interviewer"
                CommunicationCategory.EMPATHY -> "Friend or Colleague"
                CommunicationCategory.DAILY -> "Service Partner"
                CommunicationCategory.ALL -> "Conversation Partner"
            }
            val learnerRole = when (scenario.category) {
                CommunicationCategory.INTERVIEW -> "Candidate"
                CommunicationCategory.WORKPLACE -> "Team Member"
                else -> "Speaker"
            }
            RoleplayMissionBrief(
                scenario = scenario.subtitle,
                learnerRole = learnerRole,
                aiRole = aiRole,
                objective = scenario.skillFocus,
                levelLabel = scenario.frameworkLevelLabel,
                successCriteria = listOf(
                    "Respond clearly with ${scenario.tone.label.lowercase()} tone",
                    "Complete the task across turns",
                    "Try at least one turn without hints"
                )
            )
        }
        RoleplaySetupSheet(
            scenarioTitle = scenario.title,
            initialConfig = lastRoleplayConfig,
            targetPhrase = activePracticePhrase,
            missionBrief = missionBrief,
            onStart = { config ->
                lastRoleplayConfig = config
                pendingSetupScenario = null
                activeScenario = scenario
            },
            onDismiss = { pendingSetupScenario = null }
        )
    }
}
