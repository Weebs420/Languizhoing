package com.example.banglatranslator.ui.components

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.banglatranslator.data.NpdPipelineRepository
import com.example.banglatranslator.ui.theme.TealAccent
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary
import java.util.Locale

@Composable
fun IdeaWishlistTabContent(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val votedIds by NpdPipelineRepository.votedConceptIds.collectAsState()
    val customIdeas by NpdPipelineRepository.customUserIdeas.collectAsState()

    var ideaTitle by remember { mutableStateOf("") }
    var ideaDetail by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = TealPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Vote on upcoming ideas or share your own request so we prioritize what helps you most.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Upvotable Upcoming Feature Concepts
        NpdPipelineRepository.wishlistConcepts.forEach { item ->
            val isVoted = item.id in votedIds
            val displayCount = item.baseVotes + if (isVoted) 1 else 0

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (isVoted) TealPrimary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wishlist_card_${item.id}")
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
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = TealPrimary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = item.badge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isVoted) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (isVoted) TealPrimary else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { NpdPipelineRepository.toggleConceptVote(item.id) }
                                .testTag("wishlist_vote_btn_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isVoted) Icons.Default.ThumbUp else Icons.Default.ThumbUpOffAlt,
                                    contentDescription = if (isVoted) "Remove vote for ${item.title}" else "Vote for ${item.title}",
                                    tint = if (isVoted) Color.White else TealDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isVoted) "Voted · $displayCount" else "Vote · $displayCount",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isVoted) Color.White else TealDark
                                )
                            }
                        }
                    }

                    Text(
                        text = item.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = item.summary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Custom User Idea Composer
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
            border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_idea_composer_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Suggest a Feature",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealDark
                )

                OutlinedTextField(
                    value = ideaTitle,
                    onValueChange = { ideaTitle = it },
                    label = { Text("Feature title") },
                    placeholder = { Text("e.g., Sylheti voice flashcards for family visits") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_idea_title_input")
                )

                OutlinedTextField(
                    value = ideaDetail,
                    onValueChange = { ideaDetail = it },
                    label = { Text("How would you use it? (optional)") },
                    placeholder = { Text("Describe when or where this would help most...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_idea_note_input")
                )

                Button(
                    onClick = {
                        NpdPipelineRepository.submitCustomIdea(ideaTitle, ideaDetail)
                        ideaTitle = ""
                        ideaDetail = ""
                        Toast.makeText(context, "Idea saved to your wishlist!", Toast.LENGTH_SHORT).show()
                    },
                    enabled = ideaTitle.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("submit_custom_idea_btn")
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Feature Idea", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (customIdeas.isNotEmpty()) {
            Text(
                text = "YOUR SUBMITTED IDEAS (${customIdeas.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TealDark,
                letterSpacing = 0.6.sp
            )
            customIdeas.forEach { custom ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submitted_idea_${custom.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = TealPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = custom.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (custom.note.isNotBlank()) {
                            Text(
                                text = custom.note,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EarlyAccessLabsTabContent(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val betaEnabled by NpdPipelineRepository.betaLabsEnabled.collectAsState()
    val labsUseful by NpdPipelineRepository.labsConceptUseful.collectAsState()
    val phrases = NpdPipelineRepository.labsPrototypePhrases
    var selectedPhraseIdx by remember { mutableIntStateOf(0) }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val engine = TextToSpeech(context) { }
        tts = engine
        onDispose {
            try {
                engine.stop()
                engine.shutdown()
            } catch (_: Exception) {
            }
        }
    }

    fun playLabsAudio(text: String, speechRate: Float) {
        tts?.let { engine ->
            engine.language = Locale("bn", "BD")
            engine.setSpeechRate(speechRate)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "labs_${System.currentTimeMillis()}")
            val speedLabel = if (speechRate < 0.9f) "Slow 0.72x" else "Natural 1.0x"
            Toast.makeText(context, "Playing $speedLabel cadence…", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Opt-In Toggle Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (betaEnabled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(
                1.2.dp,
                if (betaEnabled) TealPrimary else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("beta_labs_opt_in_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (betaEnabled) TealPrimary else MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = null,
                        tint = if (betaEnabled) Color.White else TealDark,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Early Access Labs",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (betaEnabled) {
                            "Joined — try experimental features before full launch."
                        } else {
                            "Turn on to preview upcoming audio & learning tools early."
                        },
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = betaEnabled,
                    onCheckedChange = { NpdPipelineRepository.setBetaLabsEnabled(it) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("beta_labs_opt_in_switch")
                )
            }
        }

        AnimatedVisibility(visible = !betaEnabled) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Currently in Early Labs: Pronunciation & Cadence Preview",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark
                    )
                    Text(
                        text = "Switch Early Access Labs on above to hear slow 0.72x vs natural 1.0x spoken Bangla and share quick feedback.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        AnimatedVisibility(visible = betaEnabled) {
            val activePhrase = phrases[selectedPhraseIdx.coerceIn(0, phrases.lastIndex)]
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.4.dp, TealAccent.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("beta_labs_prototype_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFFFFBEB),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "LABS PREVIEW · PRONUNCIATION & CADENCE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        phrases.forEachIndexed { idx, phrase ->
                            val selected = selectedPhraseIdx == idx
                            FilterChip(
                                selected = selected,
                                onClick = { selectedPhraseIdx = idx },
                                label = { Text(phrase.registerLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                                    .testTag("labs_phrase_chip_${phrase.id}")
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = activePhrase.banglaText,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = activePhrase.phoneticText,
                                fontSize = 12.sp,
                                fontStyle = FontStyle.Italic,
                                color = TealPrimary
                            )
                            Text(
                                text = activePhrase.englishText,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            Text(
                                text = "Cadence tip: ${activePhrase.cadenceTip}",
                                fontSize = 11.sp,
                                color = TealDark
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { playLabsAudio(activePhrase.banglaText, 0.72f) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TealPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("labs_play_slow_btn")
                        ) {
                            Icon(Icons.Default.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Slow 0.72x", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { playLabsAudio(activePhrase.banglaText, 1.0f) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("labs_play_natural_btn")
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Natural 1.0x", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Text(
                        text = "Would you use slow syllable playback in daily practice?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = labsUseful == true,
                            onClick = {
                                NpdPipelineRepository.recordLabsFeedback(true)
                                Toast.makeText(context, "Thanks! Recorded as useful.", Toast.LENGTH_SHORT).show()
                            },
                            label = { Text("Yes, Useful", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            leadingIcon = {
                                Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("labs_useful_yes_chip")
                        )
                        FilterChip(
                            selected = labsUseful == false,
                            onClick = {
                                NpdPipelineRepository.recordLabsFeedback(false)
                                Toast.makeText(context, "Feedback saved for improvement.", Toast.LENGTH_SHORT).show()
                            },
                            label = { Text("Needs Polish", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            leadingIcon = {
                                Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("labs_useful_polish_chip")
                        )
                    }
                }
            }
        }
    }
}
