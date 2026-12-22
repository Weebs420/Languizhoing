package com.example.banglatranslator.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.ui.screens.*
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

enum class AppTab(
    val title: String,
    val icon: ImageVector,
    val showInBottomBar: Boolean = true
) {
    TRANSLATE("Translate", Icons.Default.GTranslate),
    PHRASEBOOK("Phrases", Icons.Default.AutoStories),
    VOCABULARY("Vocab", Icons.Default.MenuBook),
    AI_TUTOR("AI Tutor", Icons.Default.SmartToy),
    COACHING("Coach", Icons.Default.WorkspacePremium),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    var currentTab by remember { mutableStateOf(AppTab.TRANSLATE) }
    var coachingInitialSubTab by remember { mutableStateOf(0) }
    var translatorPrefill by remember { mutableStateOf<TranslatorPrefill?>(null) }
    var tutorPracticePrefill by remember { mutableStateOf<TutorPracticePrefill?>(null) }
    var openVocabInFlashcards by remember { mutableStateOf(false) }

    // Intercept back button to return to Translate if on secondary tab
    if (currentTab != AppTab.TRANSLATE) {
        BackHandler {
            currentTab = AppTab.TRANSLATE
        }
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
                        onClick = { currentTab = tab },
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
                onNavigateToTab = { tab -> currentTab = tab },
                onOpenVocabFlashcards = {
                    openVocabInFlashcards = true
                    currentTab = AppTab.VOCABULARY
                },
                onPracticeInTutor = { practice ->
                    tutorPracticePrefill = practice
                    currentTab = AppTab.AI_TUTOR
                }
            )
            AppTab.PHRASEBOOK -> PhrasebookScreen(
                modifier = screenModifier,
                onOpenInTranslator = { phraseText ->
                    translatorPrefill = TranslatorPrefill(
                        text = phraseText,
                        sourceLanguage = TargetLanguage.BANGLA,
                        targetLanguage = TargetLanguage.ENGLISH_US,
                        isBanglaToTarget = true
                    )
                    currentTab = AppTab.TRANSLATE
                }
            )
            AppTab.VOCABULARY -> VocabularyScreen(
                modifier = screenModifier,
                initialFlashcardMode = openVocabInFlashcards,
                onFlashcardModeConsumed = { openVocabInFlashcards = false },
                onOpenInTranslator = { englishWord ->
                    translatorPrefill = TranslatorPrefill(
                        text = englishWord,
                        sourceLanguage = TargetLanguage.ENGLISH_US,
                        targetLanguage = TargetLanguage.BANGLA,
                        isBanglaToTarget = false
                    )
                    currentTab = AppTab.TRANSLATE
                }
            )
            AppTab.AI_TUTOR -> AiTutorScreen(
                modifier = screenModifier,
                practicePrefill = tutorPracticePrefill,
                onPracticePrefillConsumed = { tutorPracticePrefill = null },
                onOpenHumanCoach = { subTab ->
                    coachingInitialSubTab = subTab
                    currentTab = AppTab.COACHING
                },
                onOpenGuide = {
                    currentTab = AppTab.GUIDE
                }
            )
            AppTab.COACHING -> CoachingScreen(
                modifier = screenModifier,
                initialSubTab = coachingInitialSubTab,
                onOpenAiTutor = { currentTab = AppTab.AI_TUTOR },
                onOpenGuide = { currentTab = AppTab.GUIDE }
            )
            AppTab.GUIDE -> Column(modifier = screenModifier) {
                TopAppBar(
                    title = { Text("Grammar & Spoken Guide", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { currentTab = AppTab.TRANSLATE }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
                GrammarGuideScreen(modifier = Modifier.weight(1f))
            }
        }
    }
}
