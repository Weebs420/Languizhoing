package com.example.banglatranslator.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GTranslate
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.intelligence.RecommendedTarget
import com.example.banglatranslator.ui.screens.AiTutorScreen
import com.example.banglatranslator.ui.screens.CoachingScreen
import com.example.banglatranslator.ui.screens.GrammarGuideScreen
import com.example.banglatranslator.ui.screens.PhrasebookScreen
import com.example.banglatranslator.ui.screens.PracticeHubScreen
import com.example.banglatranslator.ui.screens.TranslatorScreen
import com.example.banglatranslator.ui.screens.VocabularyScreen
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

enum class AppTab(
    val title: String,
    val icon: ImageVector,
    val showInBottomBar: Boolean = true
) {
    TRANSLATE("Translate", Icons.Default.GTranslate),
    PRACTICE("Practice", Icons.Default.Forum),
    VOCABULARY("Vocab", Icons.Default.MenuBook),
    AI_TUTOR("Tutor", Icons.Default.SmartToy),
    COACHING("Coach", Icons.Default.WorkspacePremium),
    PHRASEBOOK("Phrases", Icons.Default.AutoStories, showInBottomBar = false),
    GUIDE("Guide", Icons.Default.School, showInBottomBar = false)
}

data class TranslatorPrefill(
    val text: String,
    val sourceLanguage: TargetLanguage = TargetLanguage.BANGLA,
    val targetLanguage: TargetLanguage = TargetLanguage.ENGLISH_US,
    val isBanglaToTarget: Boolean = sourceLanguage == TargetLanguage.BANGLA,
    val id: Long = System.currentTimeMillis()
)

data class TutorPracticePrefill(
    val sourceText: String,
    val translatedText: String,
    val targetLanguage: TargetLanguage,
    val tone: Tone,
    val id: Long = System.currentTimeMillis()
)

data class PracticePrefill(
    val target: RecommendedTarget,
    val scenarioId: String? = null,
    val sourceTone: Tone? = null,
    val phraseToPractice: String? = null,
    val sourcePhrase: String? = null,
    val id: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    var currentTab by remember { mutableStateOf(AppTab.TRANSLATE) }
    val backStack = remember { mutableStateListOf<AppTab>() }
    var coachingInitialSubTab by remember { mutableIntStateOf(0) }
    var vocabSegmentIndex by remember { mutableIntStateOf(0) } // 0 = Words & Cards, 1 = Phrasebook
    var translatorPrefill by remember { mutableStateOf<TranslatorPrefill?>(null) }
    var tutorPracticePrefill by remember { mutableStateOf<TutorPracticePrefill?>(null) }
    var practicePrefill by remember { mutableStateOf<PracticePrefill?>(null) }
    var openVocabInFlashcards by remember { mutableStateOf(false) }

    fun navigateTo(destination: AppTab) {
        if (destination == AppTab.PHRASEBOOK) {
            vocabSegmentIndex = 1
            if (currentTab != AppTab.VOCABULARY) {
                backStack.add(currentTab)
                currentTab = AppTab.VOCABULARY
            }
            return
        }
        if (destination != currentTab) {
            backStack.add(currentTab)
            currentTab = destination
        }
    }

    fun popBack(): Boolean {
        if (backStack.isNotEmpty()) {
            currentTab = backStack.removeAt(backStack.lastIndex)
            return true
        }
        if (currentTab != AppTab.TRANSLATE) {
            currentTab = AppTab.TRANSLATE
            return true
        }
        return false
    }

    BackHandler(enabled = backStack.isNotEmpty() || currentTab != AppTab.TRANSLATE) {
        popBack()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = NavigationBarDefaults.Elevation
            ) {
                AppTab.entries.filter { it.showInBottomBar }.forEach { tab ->
                    val isSelected = currentTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { navigateTo(tab) },
                        alwaysShowLabel = true,
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TealPrimary,
                            selectedTextColor = TealDark,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        val screenModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (currentTab) {
            AppTab.TRANSLATE -> TranslatorScreen(
                modifier = screenModifier,
                prefill = translatorPrefill,
                onPrefillConsumed = { translatorPrefill = null },
                onNavigateToTab = { tab -> navigateTo(tab) },
                onOpenVocabFlashcards = {
                    vocabSegmentIndex = 0
                    openVocabInFlashcards = true
                    navigateTo(AppTab.VOCABULARY)
                },
                onPracticeInTutor = { practice ->
                    tutorPracticePrefill = practice
                    navigateTo(AppTab.AI_TUTOR)
                },
                onOpenPractice = { target ->
                    practicePrefill = target
                    navigateTo(AppTab.PRACTICE)
                }
            )
            AppTab.PRACTICE -> PracticeHubScreen(
                modifier = screenModifier,
                practicePrefill = practicePrefill,
                onPracticePrefillConsumed = { practicePrefill = null },
                onOpenGuide = { navigateTo(AppTab.GUIDE) },
                onOpenCoach = {
                    coachingInitialSubTab = 0
                    navigateTo(AppTab.COACHING)
                },
                onOpenVocab = {
                    vocabSegmentIndex = 0
                    navigateTo(AppTab.VOCABULARY)
                },
                onOpenTranslate = { navigateTo(AppTab.TRANSLATE) },
                onOpenTutor = { navigateTo(AppTab.AI_TUTOR) }
            )
            AppTab.VOCABULARY, AppTab.PHRASEBOOK -> Column(modifier = screenModifier) {
                PrimaryTabRow(
                    selectedTabIndex = vocabSegmentIndex,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Tab(
                        selected = vocabSegmentIndex == 0,
                        onClick = { vocabSegmentIndex = 0 },
                        text = { Text("Words & Cards", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.testTag("vocab_segment_words")
                    )
                    Tab(
                        selected = vocabSegmentIndex == 1,
                        onClick = { vocabSegmentIndex = 1 },
                        text = { Text("Phrasebook", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.testTag("vocab_segment_phrases")
                    )
                }
                if (vocabSegmentIndex == 0) {
                    VocabularyScreen(
                        modifier = Modifier.weight(1f),
                        initialFlashcardMode = openVocabInFlashcards,
                        onFlashcardModeConsumed = { openVocabInFlashcards = false },
                        onOpenInTranslator = { englishWord ->
                            translatorPrefill = TranslatorPrefill(
                                text = englishWord,
                                sourceLanguage = TargetLanguage.ENGLISH_US,
                                targetLanguage = TargetLanguage.BANGLA,
                                isBanglaToTarget = false
                            )
                            navigateTo(AppTab.TRANSLATE)
                        },
                        onUseInRoleplay = { expression ->
                            practicePrefill = PracticePrefill(
                                target = RecommendedTarget.ROLEPLAY,
                                phraseToPractice = expression
                            )
                            navigateTo(AppTab.PRACTICE)
                        }
                    )
                } else {
                    PhrasebookScreen(
                        modifier = Modifier.weight(1f),
                        onOpenInTranslator = { phraseText ->
                            translatorPrefill = TranslatorPrefill(
                                text = phraseText,
                                sourceLanguage = TargetLanguage.BANGLA,
                                targetLanguage = TargetLanguage.ENGLISH_US,
                                isBanglaToTarget = true
                            )
                            navigateTo(AppTab.TRANSLATE)
                        }
                    )
                }
            }
            AppTab.AI_TUTOR -> AiTutorScreen(
                modifier = screenModifier,
                practicePrefill = tutorPracticePrefill,
                onPracticePrefillConsumed = { tutorPracticePrefill = null },
                onOpenHumanCoach = { subTab ->
                    coachingInitialSubTab = subTab
                    navigateTo(AppTab.COACHING)
                },
                onOpenGuide = { navigateTo(AppTab.GUIDE) }
            )
            AppTab.COACHING -> CoachingScreen(
                modifier = screenModifier,
                initialSubTab = coachingInitialSubTab,
                onOpenAiTutor = { navigateTo(AppTab.AI_TUTOR) },
                onOpenGuide = { navigateTo(AppTab.GUIDE) }
            )
            AppTab.GUIDE -> Column(modifier = screenModifier) {
                TopAppBar(
                    title = { Text("Grammar & Spoken Guide", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { popBack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
                GrammarGuideScreen(
                    modifier = Modifier.weight(1f),
                    onPracticeTopic = { navigateTo(AppTab.PRACTICE) }
                )
            }
        }
    }
}
