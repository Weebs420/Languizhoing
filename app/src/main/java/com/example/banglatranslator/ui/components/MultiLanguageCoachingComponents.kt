package com.example.banglatranslator.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.CoachingLanguageTrack
import com.example.banglatranslator.data.MultiLanguageCoachingRepository
import com.example.banglatranslator.model.TactileCueProfile
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

/**
 * Shared language-track switcher card used across both Coach sub-tabs (Plans & 1:1 Mentors).
 */
@Composable
fun CoachingLanguageTrackBar(
    selectedLanguageId: String,
    onSelectLanguage: (String) -> Unit,
    onOpenFutureLanguages: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tactile = rememberTactileFeedbackController()
    val tracks = MultiLanguageCoachingRepository.languageTracks
    val activeTrack = MultiLanguageCoachingRepository.getTrack(selectedLanguageId)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("coaching_language_track_bar"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.25.dp, TealPrimary.copy(alpha = 0.45f))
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "COACHING LANGUAGE TRACK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = TealPrimary
                        )
                        Text(
                            text = "${activeTrack.flag} ${activeTrack.name} · ${activeTrack.frameworkBadge} Track",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (activeTrack.priceMultiplier > 1.0) Color(0xFFFFF8E1) else TealPrimary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = activeTrack.multiplierLabel(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (activeTrack.priceMultiplier > 1.0) Color(0xFF92400E) else TealDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tracks.forEach { track ->
                    val isSelected = track.id == selectedLanguageId
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (isSelected) BorderStroke(1.dp, TealDark) else null,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                onSelectLanguage(track.id)
                            }
                            .testTag("coach_lang_chip_${track.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${track.flag} ${track.name}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${track.frameworkBadge} · Diff ${track.difficultyScore}/10",
                                fontSize = 10.sp,
                                color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Future languages request chip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                            onOpenFutureLanguages()
                        }
                        .testTag("coach_lang_more_soon_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircleOutline,
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = "More Soon",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealDark
                            )
                            Text(
                                text = "Request a lang",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Text(
                text = "Difficulty ${activeTrack.difficultyScore}/10 (#${activeTrack.difficultyRank} of 7) · ${activeTrack.demandLevel} demand · Goal: ${activeTrack.objectiveGoal}. ${activeTrack.mainChallenge}.",
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Interactive Difficulty & Demand Pricing Ranking Card (Rank 1 easiest -> Rank 7 hardest).
 * Tapping any row switches the active coaching language and updates every category price immediately.
 */
@Composable
fun LanguageDifficultyRankingCard(
    selectedLanguageId: String,
    onSelectLanguage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tactile = rememberTactileFeedbackController()
    var isExpanded by remember { mutableStateOf(false) }
    val rankedTracks = remember { MultiLanguageCoachingRepository.tracksByDifficultyRank() }
    val activeTrack = MultiLanguageCoachingRepository.getTrack(selectedLanguageId)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("language_difficulty_ranking_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                        isExpanded = !isExpanded
                    }
                    .testTag("toggle_difficulty_ranking_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "WHY CATEGORY PRICES ADJUST",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = TealPrimary
                        )
                        Text(
                            text = "Difficulty & Demand Ranking (1–7)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${activeTrack.flag} ${activeTrack.name}: ${activeTrack.difficultyScore}/10 · ${activeTrack.demandLevel} demand · ${activeTrack.multiplierLabel()}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse difficulty ranking" else "Expand difficulty ranking",
                    tint = TealPrimary
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Approximate comparative ranking for native Bangla speakers who already know some English (1 = easiest, 7 = hardest). Tap any row to apply its pricing.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    rankedTracks.forEach { track ->
                        val isSelected = track.id == selectedLanguageId
                        val diffColor = when {
                            track.difficultyScore >= 8 -> Color(0xFFC62828)
                            track.difficultyScore >= 6 -> Color(0xFFD97706)
                            else -> TealPrimary
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) TealPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = if (isSelected) BorderStroke(1.25.dp, TealPrimary) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                    onSelectLanguage(track.id)
                                }
                                .testTag("difficulty_row_${track.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${track.difficultyRank} ${track.flag} ${track.name}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (track.priceMultiplier > 1.0) Color(0xFFFFF8E1) else Color(0xFFE8F5E9)
                                    ) {
                                        Text(
                                            text = track.multiplierLabel(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (track.priceMultiplier > 1.0) Color(0xFF92400E) else Color(0xFF2E7D32),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { track.difficultyScore / 10f },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = diffColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Text(
                                        text = "${track.difficultyScore}/10 · ${track.demandLevel}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = diffColor
                                    )
                                }

                                Text(
                                    text = "${track.mainChallenge} · Best for: ${track.objectiveGoal}",
                                    fontSize = 10.5.sp,
                                    lineHeight = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Text(
                        text = "Note: Core translation and Free tier always remain ৳0 / $0 regardless of language difficulty.",
                        fontSize = 10.5.sp,
                        fontStyle = FontStyle.Italic,
                        color = TealDark
                    )
                }
            }
        }
    }
}

/**
 * Compact per-tier highlight strip rendered inside EVERY subscription category card
 * showing what that tier unlocks for the currently selected coaching language.
 */
@Composable
fun TierLanguageTrackStrip(
    tierId: String,
    languageTrack: CoachingLanguageTrack,
    modifier: Modifier = Modifier
) {
    val highlights = remember(tierId, languageTrack.id) {
        MultiLanguageCoachingRepository.tierHighlightsFor(tierId, languageTrack.id)
    }
    if (highlights.isEmpty()) return

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = TealPrimary.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tier_lang_strip_${tierId}_${languageTrack.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${languageTrack.flag} ${languageTrack.name} (${languageTrack.frameworkBadge})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealDark
                )
                Text(
                    text = if (tierId == "free") {
                        "Always Free"
                    } else {
                        "Diff ${languageTrack.difficultyScore}/10 · ${languageTrack.multiplierLabel()}"
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (tierId == "free") Color(0xFF2E7D32) else Color(0xFF92400E)
                )
            }
            highlights.forEach { item ->
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SubdirectoryArrowRight,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(13.dp)
                    )
                    Text(
                        text = item,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

/**
 * Interactive Starter Practice Drill card inside 1:1 Mentors & Progress for the active language.
 */
@Composable
fun LanguageStarterPracticeCard(
    track: CoachingLanguageTrack,
    practicedPhraseIds: Set<String>,
    onTogglePracticed: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tactile = rememberTactileFeedbackController()
    var expandedPhraseId by remember(track.id) { mutableStateOf<String?>(track.starterPhrases.firstOrNull()?.id) }
    val doneCount = track.starterPhrases.count { practicedPhraseIds.contains(it.id) }
    val totalCount = track.starterPhrases.size.coerceAtLeast(1)
    val progress = doneCount.toFloat() / totalCount.toFloat()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("language_starter_practice_card_${track.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = TealPrimary.copy(alpha = 0.14f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = track.flag, fontSize = 16.sp)
                        }
                    }
                    Column {
                        Text(
                            text = "${track.name.uppercase()} STARTER DRILLS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = TealPrimary
                        )
                        Text(
                            text = "Practice Core ${track.name} Expressions",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Text(
                    text = "$doneCount/$totalCount",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (doneCount == totalCount) Color(0xFF2E7D32) else TealDark
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (doneCount == totalCount) Color(0xFF2E7D32) else TealPrimary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            track.starterPhrases.forEach { phrase ->
                val isDone = practicedPhraseIds.contains(phrase.id)
                val isExpanded = expandedPhraseId == phrase.id

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDone) Color(0xFFE8F5E9).copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (isDone) Color(0xFF2E7D32).copy(alpha = 0.35f) else Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                            expandedPhraseId = if (isExpanded) null else phrase.id
                        }
                        .testTag("starter_phrase_${phrase.id}")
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = phrase.category.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = TealPrimary
                                )
                                Text(
                                    text = phrase.nativeText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = {
                                    tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                                    onTogglePracticed(phrase.id)
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_practiced_${phrase.id}")
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = if (isDone) "Mark not practiced" else "Mark practiced",
                                    tint = if (isDone) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = phrase.pronunciation,
                                    fontSize = 12.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = TealDark
                                )
                                Text(
                                    text = phrase.meaning,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tip: ${phrase.tip}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
 * Modal sheet letting users view planned future languages and request/vote for new coaching tracks.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RequestFutureLanguageSheet(
    requestedLanguages: Set<String>,
    onToggleSuggested: (String) -> Unit,
    onAddCustomLanguage: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val tactile = rememberTactileFeedbackController()
    var customInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("request_future_language_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "EXTENSIBLE LANGUAGE ROADMAP",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "More Languages Coming Soon",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_future_lang_sheet_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close future languages sheet")
                }
            }

            Text(
                text = "Tap any upcoming language to vote for it, or add another language you want in the Coach section. Preferences are saved on this device.",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MultiLanguageCoachingRepository.upcomingLanguageSuggestions.forEach { lang ->
                    val voted = requestedLanguages.contains(lang)
                    FilterChip(
                        selected = voted,
                        onClick = {
                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                            onToggleSuggested(lang)
                        },
                        leadingIcon = if (voted) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        label = { Text(lang, fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            OutlinedTextField(
                value = customInput,
                onValueChange = {
                    customInput = it
                    errorMsg = null
                },
                label = { Text("Request another language") },
                placeholder = { Text("e.g., Dutch, Swedish, Thai") },
                singleLine = true,
                isError = errorMsg != null,
                supportingText = errorMsg?.let { msg -> { Text(msg) } },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_future_language_input")
            )

            Button(
                onClick = {
                    if (onAddCustomLanguage(customInput)) {
                        tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                        Toast.makeText(context, "Added \"${customInput.trim()}\" to your requests", Toast.LENGTH_SHORT).show()
                        customInput = ""
                    } else {
                        errorMsg = "Please enter at least 2 characters."
                        tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("submit_future_language_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Language Request", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            if (requestedLanguages.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F5E9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Your Saved Requests (${requestedLanguages.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            text = requestedLanguages.joinToString(" · "),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
