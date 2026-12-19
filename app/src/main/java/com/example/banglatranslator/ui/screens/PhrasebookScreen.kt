package com.example.banglatranslator.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.CausalStoryRepository
import com.example.banglatranslator.data.ContextualInterviewRepository
import com.example.banglatranslator.data.FeedbackRepository
import com.example.banglatranslator.data.PhrasebookRepository
import com.example.banglatranslator.model.ContextualObservationSurface
import com.example.banglatranslator.model.TactileCueProfile
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.ui.components.CheckInsPausedStatusPill
import com.example.banglatranslator.ui.components.ContextualCheckInCard
import com.example.banglatranslator.ui.components.DeferredWorkflowSummaryCard
import com.example.banglatranslator.ui.components.PhraseMomentExpander
import com.example.banglatranslator.ui.components.PhrasebookToneStoryBanner
import com.example.banglatranslator.ui.components.rememberTactileFeedbackController
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

@Composable
fun PhrasebookScreen(
    modifier: Modifier = Modifier,
    onOpenInTranslator: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val tactile = rememberTactileFeedbackController()

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedStoryTone by remember { mutableStateOf<Tone?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var copiedId by remember { mutableStateOf<Int?>(null) }
    val contextualState by ContextualInterviewRepository.state.collectAsState()

    LaunchedEffect(Unit) {
        FeedbackRepository.init(context)
        ContextualInterviewRepository.init(context)
    }

    val categories = listOf(
        null to "All",
        "uncensored" to "Uncensored / Street",
        "slang" to "Slang",
        "genz" to "Gen Z",
        "idiom" to "Idiom",
        "banglish" to "Banglish",
        "regional" to "Regional",
        "filler" to "Fillers",
        "interjection" to "Interjections"
    )

    val filteredList = remember(selectedCategory, searchQuery) {
        PhrasebookRepository.filter(selectedCategory, searchQuery)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(TealDark, TealPrimary)
                    ),
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Phrasebook",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Bangla idioms, slang, and Gen Z phrases — native translations",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )

                // Search Bar inside header
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("phrasebook_search"),
                    placeholder = {
                        Text(
                            "Search Bangla or English…",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.White.copy(alpha = 0.8f)
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.18f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.15f),
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }
        }

        // Category Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.forEach { (catId, label) ->
                val isSelected = selectedCategory == catId
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                        selectedCategory = catId
                        selectedStoryTone = null
                    },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TealPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("category_filter_$label")
                )
            }
        }

        val phrasebookCheckInPrompt = contextualState.activePrompt?.takeIf {
            it.surface == ContextualObservationSurface.PHRASEBOOK && !contextualState.isBusyPaused
        }
        AnimatedVisibility(
            visible = phrasebookCheckInPrompt != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            phrasebookCheckInPrompt?.let { prompt ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    ContextualCheckInCard(
                        prompt = prompt,
                        onSelectOption = { option, selectedApp, openEndedNote ->
                            tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                            ContextualInterviewRepository.submitQuickAnswer(
                                option = option,
                                selectedExternalApp = selectedApp,
                                openEndedNote = openEndedNote,
                                sourceContext = prompt.contextSnippet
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
        }

        val phrasebookWrapUp = contextualState.wrapUpSummary?.takeIf { !contextualState.isBusyPaused }
        AnimatedVisibility(
            visible = phrasebookWrapUp != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            phrasebookWrapUp?.let { summary ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    DeferredWorkflowSummaryCard(
                        summary = summary,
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
        }

        AnimatedVisibility(
            visible = contextualState.isBusyPaused,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                CheckInsPausedStatusPill(
                    onResumeClick = {
                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                        ContextualInterviewRepository.resumeCheckIns()
                        Toast.makeText(context, "Optional quick check-ins resumed", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        // Entries List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            if (searchQuery.isBlank()) {
                item(key = "tone_story_banner") {
                    val activeStory = remember(selectedCategory, selectedStoryTone) {
                        CausalStoryRepository.storyForCategory(selectedCategory, selectedStoryTone)
                    }
                    PhrasebookToneStoryBanner(
                        vignette = activeStory,
                        selectedTone = selectedStoryTone,
                        onSelectToneStory = { nextTone ->
                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                            selectedCategory = null
                            selectedStoryTone = nextTone
                        },
                        onTryInTranslator = { phrase ->
                            tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                            onOpenInTranslator(phrase)
                        }
                    )
                }
            }
            if (filteredList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No phrases match your search.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredList, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val textToCopy = "${item.bangla} — ${item.english}"
                                clipboardManager.setText(AnnotatedString(textToCopy))
                                copiedId = item.id
                                ContextualInterviewRepository.recordPhrasebookRealUse(item.bangla, item.category)
                                Toast.makeText(context, "Copied phrase", Toast.LENGTH_SHORT).show()
                            }
                            .testTag("phrase_card_${item.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = item.bangla,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.padding(start = 8.dp)
                                ) {
                                    Text(
                                        text = item.category.uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = item.english,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = TealPrimary
                            )

                            item.example?.let { ex ->
                                Text(
                                    text = "\"$ex\"",
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            item.note?.let { note ->
                                Text(
                                    text = "💡 $note",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }

                            val momentInsight = remember(item.id) {
                                CausalStoryRepository.buildPhraseMoment(item)
                            }
                            PhraseMomentExpander(
                                phraseId = item.id,
                                insight = momentInsight,
                                onToggleExpand = {
                                    tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                }
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenInTranslator(item.bangla) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .heightIn(min = 48.dp)
                                        .testTag("phrase_translate_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Translate,
                                        contentDescription = "Try in Translator",
                                        modifier = Modifier.size(16.dp),
                                        tint = TealPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Try in Translator",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TealPrimary
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                                        val textToCopy = "${item.bangla} — ${item.english}"
                                        clipboardManager.setText(AnnotatedString(textToCopy))
                                        copiedId = item.id
                                        ContextualInterviewRepository.recordPhrasebookRealUse(item.bangla, item.category)
                                        Toast.makeText(context, "Copied phrase", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .heightIn(min = 48.dp)
                                        .testTag("phrase_copy_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = if (copiedId == item.id) Icons.Default.Check else Icons.Default.ContentCopy,
                                        contentDescription = "Copy phrase",
                                        modifier = Modifier.size(15.dp),
                                        tint = if (copiedId == item.id) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (copiedId == item.id) "Copied" else "Copy",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (copiedId == item.id) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                        val shareBody = "${item.bangla} — ${item.english}"
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, shareBody)
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share phrase via"))
                                        ContextualInterviewRepository.recordPhrasebookRealUse(
                                            phraseBangla = item.bangla,
                                            category = item.category,
                                            isShare = true
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .heightIn(min = 48.dp)
                                        .testTag("phrase_share_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share phrase",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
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
