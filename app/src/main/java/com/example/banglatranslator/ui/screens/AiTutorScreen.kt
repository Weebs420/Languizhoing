package com.example.banglatranslator.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.banglatranslator.data.AiTutorLocalStore
import com.example.banglatranslator.data.intelligence.TutorPedagogyEngine
import com.example.banglatranslator.data.intelligence.TutorRecoveryAction
import com.example.banglatranslator.model.SponsorActionTarget
import com.example.banglatranslator.model.TutorPersona
import com.example.banglatranslator.ui.AiTutorViewModel
import com.example.banglatranslator.ui.TutorPracticePrefill
import com.example.banglatranslator.ui.components.intelligence.BhashaOfflineFallbackBanner
import com.example.banglatranslator.ui.components.intelligence.TutorPedagogyControlBar
import com.example.banglatranslator.ui.components.intelligence.TutorRecoveryStrip
import com.example.banglatranslator.ui.components.intelligence.TutorSmartWelcomeCard
import com.example.banglatranslator.ui.components.LearnerProfileSyncPanel
import com.example.banglatranslator.ui.components.OperatingStateBadgeCard
import com.example.banglatranslator.ui.components.PersonaEditorSheet
import com.example.banglatranslator.ui.components.PersonasManagerPanel
import com.example.banglatranslator.ui.components.QuickMomentStateBar
import com.example.banglatranslator.ui.components.RecurringErrorsPanel
import com.example.banglatranslator.ui.components.SituationPickerSheet
import com.example.banglatranslator.ui.components.SponsorBannerCard
import com.example.banglatranslator.ui.components.SponsorBreakOverlayCard
import com.example.banglatranslator.ui.components.TutorMessageBubble
import com.example.banglatranslator.ui.theme.BhashaElevation
import com.example.banglatranslator.ui.theme.BhashaSpacing
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorScreen(
    onOpenHumanCoach: (Int) -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier,
    practicePrefill: TutorPracticePrefill? = null,
    onPracticePrefillConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: AiTutorViewModel = viewModel(
        factory = viewModelFactory {
            initializer { AiTutorViewModel(context.applicationContext) }
        }
    )
    val uiState by viewModel.uiState.collectAsState()

    var selectedSubTab by remember { mutableStateOf(0) } // 0=Chat, 1=Personas, 2=Errors, 3=Profile
    var showSituationSheet by remember { mutableStateOf(false) }
    var editingPersona by remember { mutableStateOf<TutorPersona?>(null) }
    var showPersonaEditor by remember { mutableStateOf(false) }
    var showGrammarLoop by remember { mutableStateOf(false) }
    var composerText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    if (showGrammarLoop) {
        TutorSessionScreen(
            onBack = { showGrammarLoop = false },
            modifier = modifier
        )
        return
    }

    LaunchedEffect(Unit) {
        viewModel.refreshProgressSnapshot()
    }

    LaunchedEffect(practicePrefill?.id) {
        val practice = practicePrefill ?: return@LaunchedEffect
        viewModel.preparePracticeFromTranslation(
            sourceText = practice.sourceText,
            translatedText = practice.translatedText,
            targetLanguage = practice.targetLanguage,
            tone = practice.tone
        )
        selectedSubTab = 0
        showGrammarLoop = false
        onPracticePrefillConsumed()
    }

    LaunchedEffect(uiState.composerPrefill) {
        val prefill = uiState.composerPrefill
        if (!prefill.isNullOrBlank()) {
            composerText = prefill
            selectedSubTab = 0
            viewModel.consumeComposerPrefill()
        }
    }

    LaunchedEffect(uiState.messages.size, uiState.isSending, selectedSubTab) {
        if (selectedSubTab == 0 && uiState.messages.isNotEmpty()) {
            val targetIndex = if (uiState.isSending) uiState.messages.size else uiState.messages.size - 1
            listState.animateScrollToItem(targetIndex.coerceAtLeast(0))
        }
    }

    val handleSponsorAction: (SponsorActionTarget) -> Unit = { target ->
        when (target) {
            SponsorActionTarget.HUMAN_COACH -> onOpenHumanCoach(1)
            SponsorActionTarget.PLANS -> onOpenHumanCoach(0)
            SponsorActionTarget.DISMISS_ONLY -> viewModel.dismissSponsorBreak()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Distinct Free AI Tutor Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(TealDark, TealPrimary)))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "AI Language Tutor",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.White.copy(alpha = 0.22f)
                        ) {
                            Text(
                                "FREE · ADS",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        "Separate from paid Human Coaches • 16 languages",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showGrammarLoop = true },
                        modifier = Modifier.testTag("ai_tutor_open_grammar_loop_btn")
                    ) {
                        Icon(
                            Icons.Default.FactCheck,
                            contentDescription = "Open English Grammar Loop",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onOpenGuide,
                        modifier = Modifier.testTag("ai_tutor_open_guide_btn")
                    ) {
                        Icon(
                            Icons.Default.School,
                            contentDescription = "Open Grammar Guide",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = { onOpenHumanCoach(1) },
                        modifier = Modifier.testTag("ai_tutor_open_human_coach_btn")
                    ) {
                        Icon(
                            Icons.Default.Groups,
                            contentDescription = "Switch to Human Coach",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Sub-Tab Row
        PrimaryTabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = TealPrimary
        ) {
            val tabs = listOf(
                Triple("Chat", Icons.Default.Chat, uiState.messages.size),
                Triple("Personas", Icons.Default.Psychology, uiState.allPersonas.size),
                Triple("Errors", Icons.Default.ErrorOutline, uiState.recurringErrors.size),
                Triple("Profile", Icons.Default.ManageAccounts, 0)
            )
            tabs.forEachIndexed { index, (label, icon, badgeCount) ->
                Tab(
                    selected = selectedSubTab == index,
                    onClick = { selectedSubTab = index },
                    text = {
                        Text(
                            text = if (index == 2 && badgeCount > 0) "$label ($badgeCount)" else label,
                            fontSize = 12.sp,
                            fontWeight = if (selectedSubTab == index) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("ai_tutor_tab_${label.lowercase()}")
                )
            }
        }

        AnimatedVisibility(visible = uiState.statusNotice != null) {
            uiState.statusNotice?.let { notice ->
                val isFallbackNotice = remember(notice) {
                    val lower = notice.lowercase()
                    lower.contains("offline") || lower.contains("fallback") || lower.contains("local")
                }
                if (isFallbackNotice) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BhashaOfflineFallbackBanner(
                            message = notice,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.dismissStatusNotice() },
                            modifier = Modifier.testTag("ai_tutor_dismiss_fallback_notice_btn")
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Dismiss offline notice",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                notice,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.dismissStatusNotice() }) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss notice", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        when (selectedSubTab) {
            0 -> {
                // Compact session context strip + Sponsor banner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = BhashaSpacing.md,
                            vertical = if (uiState.messages.isNotEmpty()) BhashaSpacing.xs else BhashaSpacing.sm
                        ),
                    verticalArrangement = Arrangement.spacedBy(
                        if (uiState.messages.isNotEmpty()) BhashaSpacing.xs else BhashaSpacing.sm
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(BhashaSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(
                            onClick = { showSituationSheet = true },
                            label = { Text("${uiState.language.label} • ${uiState.skill.label}") },
                            leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("session_setup_chip")
                        )
                        AssistChip(
                            onClick = { selectedSubTab = 1 },
                            label = { Text(uiState.activePersona.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        AssistChip(
                            onClick = { showSituationSheet = true },
                            label = { Text(uiState.situation.context.label) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        if (uiState.messages.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.clearChatHistory() },
                                modifier = Modifier.testTag("clear_tutor_chat_btn")
                            ) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear conversation")
                            }
                        }
                    }

                    OperatingStateBadgeCard(
                        state = uiState.operatingState,
                        situation = uiState.situation,
                        onSelectStressPreference = { viewModel.updateStressPreference(it) },
                        onSelectCopingStrategy = { viewModel.updateCopingStrategy(it) },
                        onSelectObservableAvoidance = { viewModel.updateObservableAvoidance(it) }
                    )

                    QuickMomentStateBar(
                        selected = uiState.situation.learnerMomentState,
                        onSelect = { viewModel.updateMomentState(it) }
                    )

                    TutorPedagogyControlBar(
                        selectedMode = uiState.teachingMode,
                        selectedIntensity = uiState.correctionIntensity,
                        onSelectMode = { viewModel.updateTeachingMode(it) },
                        onSelectIntensity = { viewModel.updateCorrectionIntensity(it) }
                    )

                    SponsorBannerCard(
                        ad = uiState.currentBannerAd,
                        repliesUntilBreak = uiState.repliesUntilSponsorBreak,
                        onActionClick = handleSponsorAction
                    )
                }

                // Sponsored break overlay card (shown every 6 replies)
                AnimatedVisibility(visible = uiState.pendingSponsorBreak != null) {
                    uiState.pendingSponsorBreak?.let { breakAd ->
                        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            SponsorBreakOverlayCard(
                                ad = breakAd,
                                onActionClick = handleSponsorAction,
                                onDismiss = { viewModel.dismissSponsorBreak() }
                            )
                        }
                    }
                }

                // Chat feed
                if (uiState.messages.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = BhashaSpacing.lg, vertical = BhashaSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.height(BhashaSpacing.sm))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.SmartToy,
                                    contentDescription = null,
                                    tint = TealPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Text(
                            "Start free ${uiState.language.label} practice",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Coaching as ${uiState.activePersona.name} • ${uiState.situation.context.label}. Try a starter prompt below:",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TutorSmartWelcomeCard(
                            onSelectPrompt = { prompt -> viewModel.sendMessage(prompt) },
                            onOpenErrors = { selectedSubTab = 2 }
                        )
                        AiTutorLocalStore.starterPrompts(uiState.language, uiState.skill).forEach { prompt ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 520.dp)
                                    .clickable { viewModel.sendMessage(prompt) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Bolt, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                                    Text(prompt, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = BhashaSpacing.md, vertical = BhashaSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.messages, key = { "${it.timestamp}_${it.role.name}" }) { msg ->
                            val personaLabel = uiState.allPersonas.firstOrNull { it.id == msg.personaId }?.name
                                ?: uiState.activePersona.name
                            val rawCorrections = uiState.messageCorrections[msg.timestamp].orEmpty()
                            val corrections = remember(rawCorrections, uiState.correctionIntensity) {
                                TutorPedagogyEngine.filterCorrectionsForIntensity(
                                    corrections = rawCorrections,
                                    intensity = uiState.correctionIntensity
                                )
                            }
                            val blocks = uiState.messageBlocks[msg.timestamp].orEmpty()
                            TutorMessageBubble(
                                message = msg,
                                personaLabel = personaLabel,
                                corrections = corrections,
                                blocks = blocks,
                                onPracticeError = { corr ->
                                    composerText = "Give me a quick drill to fix \"${corr.pattern}\" in ${msg.language.label}."
                                },
                                feedback = uiState.messageFeedback[msg.timestamp],
                                onRateFeedback = { rating ->
                                    viewModel.rateMessage(msg.timestamp, msg.personaId, rating)
                                }
                            )
                        }
                        if (uiState.isSending) {
                            item {
                                Row(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text(
                                        "${uiState.activePersona.name} is replying...",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.messages.isNotEmpty() && !uiState.isSending) {
                    TutorRecoveryStrip(
                        onAction = { action ->
                            if (action == TutorRecoveryAction.START_AGAIN) {
                                viewModel.clearChatHistory()
                            } else {
                                viewModel.sendMessage(action.promptTemplate)
                            }
                        },
                        modifier = Modifier.padding(horizontal = BhashaSpacing.md, vertical = 2.dp)
                    )
                }

                // Composer
                Surface(
                    tonalElevation = BhashaElevation.medium,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = BhashaSpacing.md, vertical = BhashaSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BhashaSpacing.sm)
                    ) {
                        OutlinedTextField(
                            value = composerText,
                            onValueChange = { composerText = it },
                            placeholder = {
                                Text("Practice ${uiState.language.label} ${uiState.skill.label.lowercase()}...")
                            },
                            maxLines = 4,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (composerText.isNotBlank() && !uiState.isSending) {
                                        val text = composerText
                                        composerText = ""
                                        viewModel.sendMessage(text)
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_tutor_message_input")
                        )
                        FilledIconButton(
                            onClick = {
                                val text = composerText
                                composerText = ""
                                viewModel.sendMessage(text)
                            },
                            enabled = composerText.isNotBlank() && !uiState.isSending,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = TealPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("ai_tutor_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
                        }
                    }
                }
            }

            1 -> PersonasManagerPanel(
                uiState = uiState,
                onSelectPersona = {
                    viewModel.selectPersona(it)
                    selectedSubTab = 0
                },
                onCreatePersona = {
                    editingPersona = null
                    showPersonaEditor = true
                },
                onEditPersona = {
                    editingPersona = it
                    showPersonaEditor = true
                },
                onDeletePersona = { viewModel.deleteCustomPersona(it) },
                onClearPersonaExperience = { viewModel.clearTeachingExperience(it) },
                onClearAllExperience = { viewModel.clearAllTeachingExperience() }
            )

            2 -> RecurringErrorsPanel(
                errors = uiState.recurringErrors,
                onPracticeError = { err -> viewModel.practiceRecurringError(err) },
                onResolveError = { err -> viewModel.resolveRecurringError(err) },
                onClearAllErrors = { viewModel.clearAllRecurringErrors() }
            )

            3 -> LearnerProfileSyncPanel(
                understanding = uiState.learnerUnderstanding,
                knowledgeProfile = uiState.learnerKnowledgeProfile,
                activePersonaExperience = uiState.activePersonaExperience,
                currentUserEmail = uiState.currentUserEmail,
                syncStatus = uiState.syncStatus,
                onSaveProfile = { viewModel.saveLearnerProfile(it) },
                onSyncNow = { viewModel.syncWithCloud() },
                onAuthError = { viewModel.onAuthError(it) }
            )
        }
    }

    if (showSituationSheet) {
        SituationPickerSheet(
            language = uiState.language,
            skill = uiState.skill,
            situation = uiState.situation,
            onApply = { lang, sk, sit -> viewModel.updateSessionConfig(lang, sk, sit) },
            onDismiss = { showSituationSheet = false }
        )
    }

    if (showPersonaEditor) {
        PersonaEditorSheet(
            initial = editingPersona,
            onSave = { viewModel.saveCustomPersona(it) },
            onDismiss = { showPersonaEditor = false }
        )
    }
}
