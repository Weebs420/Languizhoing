package com.example.banglatranslator.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.ControlDynamicsRepository
import com.example.banglatranslator.data.FlashcardSrsRepository
import com.example.banglatranslator.data.ProcessingLevelRepository
import com.example.banglatranslator.data.ProductLifecycleRepository
import com.example.banglatranslator.data.VocabularyRepository
import com.example.banglatranslator.model.FlashcardRating
import com.example.banglatranslator.model.TactileCueProfile
import com.example.banglatranslator.model.VocabularyEntry
import com.example.banglatranslator.ui.components.DailyStreakMilestoneCard
import com.example.banglatranslator.ui.components.FlashcardSchedulingNoteCard
import com.example.banglatranslator.ui.components.ReflectiveLearningRecapCard
import com.example.banglatranslator.ui.components.StudyPacingNudgeCard
import com.example.banglatranslator.ui.components.rememberTactileFeedbackController
import com.example.banglatranslator.ui.components.vocab.ContextualBundleCard
import com.example.banglatranslator.ui.components.vocab.ContextualVocabBundle
import com.example.banglatranslator.ui.theme.*

private enum class VocabViewMode {
    LIST,
    FLASHCARDS,
    BUNDLES
}

@Composable
fun VocabularyScreen(
    modifier: Modifier = Modifier,
    initialFlashcardMode: Boolean = false,
    onFlashcardModeConsumed: () -> Unit = {},
    onOpenInTranslator: (String) -> Unit = {},
    onUseInRoleplay: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val tactile = rememberTactileFeedbackController()

    var selectedCefr by remember { mutableStateOf<String?>(null) }
    var selectedList by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var copiedId by remember { mutableStateOf<Int?>(null) }
    var viewMode by remember {
        mutableStateOf(if (initialFlashcardMode) VocabViewMode.FLASHCARDS else VocabViewMode.LIST)
    }
    var reviewAllOverride by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        VocabularyRepository.init(context)
        FlashcardSrsRepository.init(context)
        ProductLifecycleRepository.init(context)
        ProcessingLevelRepository.init(context)
    }

    LaunchedEffect(initialFlashcardMode) {
        if (initialFlashcardMode) {
            viewMode = VocabViewMode.FLASHCARDS
            onFlashcardModeConsumed()
        }
    }

    val savedVocabEntries by VocabularyRepository.savedEntries.collectAsState()
    val srsProgress by FlashcardSrsRepository.progressMap.collectAsState()
    val totalReviews by FlashcardSrsRepository.totalReviews.collectAsState()
    val retentionSnapshot by ProductLifecycleRepository.retentionSnapshot.collectAsState()
    val goalMatchConfirmations by ProcessingLevelRepository.goalMatchConfirmations.collectAsState()
    val learningRecap = remember(retentionSnapshot, srsProgress, totalReviews, goalMatchConfirmations) {
        ProcessingLevelRepository.buildRecapSnapshot(
            retention = retentionSnapshot,
            srsProgress = srsProgress,
            totalFlashcardReviews = totalReviews,
            goalMatchConfirmations = goalMatchConfirmations
        )
    }

    val cefrFilters = listOf(null to "All", "A1" to "A1", "A2" to "A2", "B1" to "B1", "B2" to "B2", "C1" to "C1")
    val listFilters = listOf(
        null to "Both",
        "saved" to if (savedVocabEntries.isNotEmpty()) "Saved (${savedVocabEntries.size})" else "Saved",
        "3000" to "Oxford 3000",
        "5000" to "Oxford 5000"
    )

    val filteredList = remember(selectedCefr, selectedList, searchQuery, savedVocabEntries) {
        VocabularyRepository.filter(selectedCefr, selectedList, searchQuery)
    }

    val dueCards = remember(filteredList, srsProgress) {
        FlashcardSrsRepository.getDueCards(filteredList)
    }

    fun getCefrColor(level: String): Color {
        return when (level.uppercase()) {
            "A1" -> CefrA1
            "A2" -> CefrA2
            "B1" -> CefrB1
            "B2" -> CefrB2
            "C1" -> CefrC1
            else -> TealPrimary
        }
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
                    text = "Vocabulary",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Oxford 3000 & 5000 · ${filteredList.size} words matched · ${dueCards.size} due",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )

                // Browse vs Flashcard Review vs Contextual Bundles Switcher (>=48dp touch targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val listActive = viewMode == VocabViewMode.LIST
                    val cardsActive = viewMode == VocabViewMode.FLASHCARDS
                    val bundlesActive = viewMode == VocabViewMode.BUNDLES

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (listActive) Color.White else Color.White.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewMode = VocabViewMode.LIST }
                            .testTag("vocab_mode_list")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "Browse word list",
                                tint = if (listActive) TealDark else Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Words",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (listActive) TealDark else Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (cardsActive) Color.White else Color.White.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1.15f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                viewMode = VocabViewMode.FLASHCARDS
                                reviewAllOverride = false
                            }
                            .testTag("vocab_mode_flashcards")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Style,
                                contentDescription = "Spaced-repetition flashcards",
                                tint = if (cardsActive) TealDark else Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Cards (${dueCards.size})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (cardsActive) TealDark else Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (bundlesActive) Color.White else Color.White.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewMode = VocabViewMode.BUNDLES }
                            .testTag("vocab_mode_bundles")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Forum,
                                contentDescription = "Contextual phrase bundles",
                                tint = if (bundlesActive) TealDark else Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Bundles",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (bundlesActive) TealDark else Color.White
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("vocabulary_search"),
                    placeholder = {
                        Text(
                            "Search English or Bangla word…",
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
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("vocabulary_search_clear_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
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

        // CEFR Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            cefrFilters.forEach { (level, label) ->
                val isSelected = selectedCefr == level
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCefr = level },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (level != null) getCefrColor(level) else TealPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("cefr_filter_$label")
                )
            }
        }

        // Oxford List Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listFilters.forEach { (listId, label) ->
                val isSelected = selectedList == listId
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedList = listId },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TealDark,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("list_filter_$label")
                )
            }
        }

        when (viewMode) {
            VocabViewMode.FLASHCARDS -> {
            FlashcardReviewContent(
                filteredList = filteredList,
                dueCards = dueCards,
                reviewAllOverride = reviewAllOverride,
                totalReviews = totalReviews,
                masteredCount = srsProgress.values.count { it.repetitions >= 2 },
                getCefrColor = ::getCefrColor,
                onEnableReviewAll = { reviewAllOverride = true },
                onResetProgress = {
                    FlashcardSrsRepository.resetProgress()
                    reviewAllOverride = false
                },
                onOpenInTranslator = onOpenInTranslator,
                onExitFlashcards = { viewMode = VocabViewMode.LIST },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            }
            VocabViewMode.BUNDLES -> {
                val bundleEntries = remember(filteredList) {
                    filteredList.take(30).map(::buildContextualBundle)
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                        .testTag("vocab_bundles_list"),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 80.dp)
                ) {
                    item(key = "vocab_bundles_intro") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Contextual phrase bundles help you move words into real conversation. Practicing in Roleplay does not alter your flashcard review schedule.",
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    if (bundleEntries.isEmpty()) {
                        item(key = "vocab_bundles_empty") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp)
                                    .testTag("vocab_bundles_empty_state"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No matching bundles. Adjust your search or filters.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(bundleEntries, key = { "${it.expression}_${it.registerLabel}" }) { bundle ->
                            ContextualBundleCard(
                                bundle = bundle,
                                onUseInRoleplay = { selected ->
                                    tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                    onUseInRoleplay(selected.expression)
                                }
                            )
                        }
                    }
                }
            }
            VocabViewMode.LIST -> {
        // Word List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            if (filteredList.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 12.dp)
                            .testTag("vocabulary_empty_state"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "No matching words found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "Translate it directly or reset your CEFR and list filters."
                            } else {
                                "Reset filters to browse the full word list."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (searchQuery.isNotBlank()) {
                                Button(
                                    onClick = {
                                        tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                        onOpenInTranslator(searchQuery.trim())
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("vocabulary_empty_translate_btn")
                                ) {
                                    Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Translate It", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                    searchQuery = ""
                                    selectedCefr = null
                                    selectedList = null
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("vocabulary_empty_reset_btn")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reset Filters", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            } else {
                if (searchQuery.isBlank()) {
                    item(key = "vocab_daily_streak_card") {
                        DailyStreakMilestoneCard(
                            snapshot = retentionSnapshot,
                            onPrimaryAction = {
                                tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                viewMode = VocabViewMode.FLASHCARDS
                                reviewAllOverride = false
                            },
                            primaryActionLabel = "Review ${dueCards.size} Due Flashcard(s)"
                        )
                    }
                    item(key = "vocab_reflective_recap_card") {
                        ReflectiveLearningRecapCard(
                            recap = learningRecap,
                            onActionClick = {
                                tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                viewMode = VocabViewMode.FLASHCARDS
                                reviewAllOverride = dueCards.isEmpty()
                            }
                        )
                    }
                }
                val cefrOrder = listOf("A1", "A2", "B1", "B2", "C1")
                val cefrLabels = mapOf(
                    "A1" to "Beginner",
                    "A2" to "Elementary",
                    "B1" to "Intermediate",
                    "B2" to "Upper-Intermediate",
                    "C1" to "Advanced"
                )
                val groupedByCefr = filteredList
                    .groupBy { it.cefr.uppercase() }
                    .entries
                    .sortedBy { (lvl, _) ->
                        val idx = cefrOrder.indexOf(lvl)
                        if (idx == -1) Int.MAX_VALUE else idx
                    }
                groupedByCefr.forEach { (level, entries) ->
                    item(key = "cefr_header_$level") {
                        val levelColor = getCefrColor(level)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 2.dp)
                                .testTag("cefr_group_header_$level"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = levelColor
                                ) {
                                    Text(
                                        text = level,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = cefrLabels[level] ?: "Additional",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${entries.size} ${if (entries.size == 1) "word" else "words"}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    items(entries, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val copyText = "${item.word} — ${item.banglaMeaning}"
                                clipboardManager.setText(AnnotatedString(copyText))
                                tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                                copiedId = item.id
                                Toast.makeText(context, "Copied word", Toast.LENGTH_SHORT).show()
                            }
                            .testTag("vocab_card_${item.id}"),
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
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = item.word,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = item.pos,
                                        fontSize = 12.sp,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = getCefrColor(item.cefr)
                                ) {
                                    Text(
                                        text = item.cefr.uppercase(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = item.banglaMeaning,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = TealPrimary
                            )

                            item.exampleUs?.let { ex ->
                                Text(
                                    text = "“$ex”",
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Oxford badge row
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (item.inOxford3000) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "OXFORD 3000",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                } else if (item.inOxford5000) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "OXFORD 5000",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            // Ergonomic Action Row (>=48dp targets & 10dp spacing)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                item.audioUs?.let { audioUrl ->
                                    OutlinedButton(
                                        onClick = {
                                            try {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(audioUrl))
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Audio link", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "US Pronunciation",
                                            modifier = Modifier.size(16.dp),
                                            tint = TealPrimary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "US",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TealPrimary
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = { onOpenInTranslator(item.word) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("vocab_translate_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Translate,
                                        contentDescription = "Translate word",
                                        modifier = Modifier.size(15.dp),
                                        tint = TealPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Translate",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TealPrimary
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val copyText = "${item.word} — ${item.banglaMeaning}"
                                        clipboardManager.setText(AnnotatedString(copyText))
                                        copiedId = item.id
                                        Toast.makeText(context, "Copied word", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (copiedId == item.id) Icons.Default.Check else Icons.Default.ContentCopy,
                                        contentDescription = "Copy",
                                        modifier = Modifier.size(15.dp),
                                        tint = if (copiedId == item.id) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (copiedId == item.id) "Copied" else "Copy",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (copiedId == item.id) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant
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
    }
}

internal fun buildContextualBundle(entry: VocabularyEntry): ContextualVocabBundle {
    val cleanPos = entry.pos.trim().lowercase()
    val collocations = when {
        cleanPos.contains("verb") -> listOf("try to ${entry.word}", "${entry.word} carefully", "decided to ${entry.word}")
        cleanPos.contains("adj") -> listOf("really ${entry.word}", "a ${entry.word} option", "seems ${entry.word}")
        cleanPos.contains("noun") -> listOf("a useful ${entry.word}", "about this ${entry.word}", "every ${entry.word}")
        cleanPos.contains("adv") -> listOf("spoke ${entry.word}", "worked ${entry.word}")
        else -> listOf("use \"${entry.word}\"", "everyday phrase")
    }
    val level = entry.cefr.uppercase().ifBlank { "CORE" }
    val posLabel = entry.pos.trim().replaceFirstChar { it.uppercase() }.ifBlank { "Word" }
    return ContextualVocabBundle(
        expression = entry.word,
        banglaMeaning = entry.banglaMeaning,
        registerLabel = "$level · $posLabel",
        collocations = collocations,
        exampleSentence = entry.exampleUs.orEmpty()
    )
}

@Composable
private fun FlashcardReviewContent(
    filteredList: List<VocabularyEntry>,
    dueCards: List<VocabularyEntry>,
    reviewAllOverride: Boolean,
    totalReviews: Int,
    masteredCount: Int,
    getCefrColor: (String) -> Color,
    onEnableReviewAll: () -> Unit,
    onResetProgress: () -> Unit,
    onOpenInTranslator: (String) -> Unit,
    onExitFlashcards: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tactile = rememberTactileFeedbackController()
    val vocabPrefs = remember(context) {
        context.applicationContext.getSharedPreferences("vocab_ux_prefs", Context.MODE_PRIVATE)
    }
    var roundSize by remember {
        mutableIntStateOf(vocabPrefs.getInt("flashcard_round_size", 7))
    }
    val roundSizeOptions = listOf(5 to "5", 7 to "7", 12 to "12", 0 to "All")
    val activeDeck = if (reviewAllOverride) filteredList else dueCards
    val currentCard = activeDeck.firstOrNull()
    var isFlipped by remember(currentCard?.id) { mutableStateOf(false) }
    var sessionReviewCount by remember { mutableIntStateOf(0) }
    var roundTargetCount by remember {
        mutableIntStateOf(if (roundSize > 0) roundSize else Int.MAX_VALUE)
    }
    var lastRatedAtMs by remember { mutableLongStateOf(0L) }
    val isUncapped = roundSize <= 0
    val isRoundCheckpoint = !isUncapped && sessionReviewCount >= roundTargetCount && currentCard != null
    val roundStart = if (isUncapped) 0 else (roundTargetCount - roundSize).coerceAtLeast(0)
    val roundCompletedInCurrent = if (isUncapped) {
        sessionReviewCount
    } else {
        (sessionReviewCount - roundStart).coerceIn(0, roundSize)
    }
    val pacingSnapshot = remember(sessionReviewCount, roundSize) {
        ControlDynamicsRepository.evaluateStudyPacing(sessionReviewCount, roundSize)
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Flexible Round-Size Selector (5, 7, 12, or Uncapped)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("flashcard_round_size_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "ROUND:",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            roundSizeOptions.forEach { (sizeVal, label) ->
                val selected = roundSize == sizeVal
                FilterChip(
                    selected = selected,
                    onClick = {
                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                        roundSize = sizeVal
                        vocabPrefs.edit().putInt("flashcard_round_size", sizeVal).apply()
                        roundTargetCount = if (sizeVal > 0) {
                            sessionReviewCount + sizeVal
                        } else {
                            Int.MAX_VALUE
                        }
                    },
                    label = {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TealPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("flashcard_round_size_${if (sizeVal == 0) "all" else sizeVal}")
                )
            }
        }

        // Progress Telemetry Strip
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUncapped) {
                            "Reviewed: $sessionReviewCount (Open) · Mastered: $masteredCount"
                        } else {
                            "Round: $roundCompletedInCurrent/$roundSize · Mastered: $masteredCount"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark
                    )
                    Text(
                        text = if (reviewAllOverride) "Free Study (${activeDeck.size})" else "Due Now: ${dueCards.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TealPrimary
                    )
                }
                if (!isUncapped) {
                    LinearProgressIndicator(
                        progress = { (roundCompletedInCurrent.toFloat() / roundSize.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = TealPrimary,
                        trackColor = TealPrimary.copy(alpha = 0.16f)
                    )
                }
            }
        }

        FlashcardSchedulingNoteCard(
            onToggleTick = { tactile.trigger(TactileCueProfile.LIGHT_SELECTION) }
        )

        StudyPacingNudgeCard(pacing = pacingSnapshot)

        if (isRoundCheckpoint) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, TealPrimary.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flashcard_round_complete_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = "Round of $roundSize complete!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "You reviewed $sessionReviewCount cards this session. Taking a quick breather helps words stick — or jump into the next short round.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                roundTargetCount += roundSize
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("flashcard_next_round_btn")
                        ) {
                            Text("Next $roundSize Cards", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                onExitFlashcards()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("flashcard_pause_btn")
                        ) {
                            Text("Done for Now", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        } else if (currentCard == null) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, TealPrimary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flashcard_empty_state")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = if (filteredList.isEmpty()) "No words match current filter" else "All due flashcards caught up!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (filteredList.isEmpty()) {
                            "Clear search or switch CEFR filters above to review cards."
                        } else {
                            "SM-2 spaced repetition has scheduled all matching cards for future intervals."
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    if (filteredList.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onEnableReviewAll,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("flashcard_review_all_btn")
                            ) {
                                Text("Study All (${filteredList.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = onResetProgress,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("flashcard_reset_btn")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset Deck", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        } else {
            // Interactive Flip Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isFlipped) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(1.5.dp, TealPrimary.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { isFlipped = !isFlipped }
                    .testTag("flashcard_flip_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = getCefrColor(currentCard.cefr)
                        ) {
                            Text(
                                text = currentCard.cefr.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Text(
                            text = if (isFlipped) "ANSWER" else "TAP TO FLIP",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealPrimary,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = currentCard.word,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = currentCard.pos,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (isFlipped) {
                        HorizontalDivider(color = TealPrimary.copy(alpha = 0.25f))
                        Text(
                            text = currentCard.banglaMeaning,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealDark,
                            textAlign = TextAlign.Center
                        )
                        currentCard.exampleUs?.let { ex ->
                            Text(
                                text = "“$ex”",
                                fontSize = 13.sp,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Flip,
                                contentDescription = null,
                                tint = TealPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Recall Bangla meaning, then flip card",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        currentCard.audioUs?.let { audioUrl ->
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(audioUrl)))
                                    }.onFailure {
                                        Toast.makeText(context, "Audio unavailable", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "US Audio", modifier = Modifier.size(16.dp), tint = TealPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pronounce", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                            }
                        }
                        OutlinedButton(
                            onClick = { onOpenInTranslator(currentCard.word) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Translate, contentDescription = "Open in Translator", modifier = Modifier.size(16.dp), tint = TealPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Translate", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                        }
                    }
                }
            }

            if (!isFlipped) {
                Button(
                    onClick = { isFlipped = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("flashcard_reveal_btn")
                ) {
                    Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reveal Meaning", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            } else {
                Text(
                    text = "HOW WELL DID YOU RECALL THIS WORD?",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.6.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FlashcardRating.entries.forEach { rating ->
                        val nextLabel = FlashcardSrsRepository.previewNextIntervalLabel(currentCard.id, rating)
                        val container = when (rating) {
                            FlashcardRating.AGAIN -> MaterialTheme.colorScheme.errorContainer
                            FlashcardRating.HARD -> MaterialTheme.colorScheme.surfaceVariant
                            FlashcardRating.GOOD -> MaterialTheme.colorScheme.primaryContainer
                            FlashcardRating.EASY -> TealPrimary
                        }
                        val content = when (rating) {
                            FlashcardRating.AGAIN -> MaterialTheme.colorScheme.onErrorContainer
                            FlashcardRating.HARD -> MaterialTheme.colorScheme.onSurface
                            FlashcardRating.GOOD -> TealDark
                            FlashcardRating.EASY -> Color.White
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = container,
                            border = BorderStroke(1.dp, content.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val now = System.currentTimeMillis()
                                    // Prevent accidental rapid double-taps from rating the next card unintentionally
                                    if (now - lastRatedAtMs < 500L) return@clickable
                                    lastRatedAtMs = now
                                    val profile = when (rating) {
                                        FlashcardRating.AGAIN -> TactileCueProfile.GENTLE_CORRECTION
                                        FlashcardRating.EASY -> TactileCueProfile.OUTCOME_SUCCESS
                                        else -> TactileCueProfile.EXECUTION_CONFIRM
                                    }
                                    tactile.trigger(profile)
                                    sessionReviewCount++
                                    FlashcardSrsRepository.recordReview(currentCard.id, rating)
                                    isFlipped = false
                                }
                                .testTag("flashcard_rate_${rating.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = rating.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = content
                                )
                                Text(
                                    text = nextLabel,
                                    fontSize = 10.sp,
                                    color = content.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

