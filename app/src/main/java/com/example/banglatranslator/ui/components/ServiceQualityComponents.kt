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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.ServiceCharacteristicsRepository
import com.example.banglatranslator.model.CoachProfile
import com.example.banglatranslator.model.CurrencyRegion
import com.example.banglatranslator.model.SessionPrepBookingRecord
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.TranslationConfidenceTier
import com.example.banglatranslator.model.TranslationReliabilityReport
import com.example.banglatranslator.ui.theme.TealAccent
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary
import java.util.Locale

// =============================================================================
// 1. TRANSLATION CONFIDENCE & SOURCE ENGINE CLARITY BADGE + DIAGNOSTIC DIALOG
// =============================================================================
@Composable
fun TranslationConfidenceBadge(
    report: TranslationReliabilityReport,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHighAi = report.tier == TranslationConfidenceTier.HIGH_CULTURAL_AI
    val isOfflineVerified = report.tier == TranslationConfidenceTier.VERIFIED_OFFLINE_PACK

    val bgColor = when {
        isHighAi -> Color(0xFFE8F5E9)
        isOfflineVerified -> Color(0xFFE0F2FE)
        else -> Color(0xFFFFF8E1)
    }
    val borderColor = when {
        isHighAi -> Color(0xFF4CAF50)
        isOfflineVerified -> Color(0xFF0284C7)
        else -> Color(0xFFFFB300)
    }
    val textColor = when {
        isHighAi -> Color(0xFF2E7D32)
        isOfflineVerified -> Color(0xFF0369A1)
        else -> Color(0xFFB45309)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .testTag("translation_confidence_badge")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(textColor)
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = "${report.reliabilityScore}% · ${report.badgeLabel}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    modifier = Modifier.testTag("confidence_score_text")
                )
                Text(
                    text = report.engineVersion,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor.copy(alpha = 0.85f),
                    modifier = Modifier.testTag("confidence_engine_version_text")
                )
            }
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Inspect translation reliability score and engine version",
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun TranslationReliabilityDialog(
    report: TranslationReliabilityReport,
    onRetryWithAi: () -> Unit,
    onOpenOfflinePacks: () -> Unit,
    onDismiss: () -> Unit
) {
    val isHighAi = report.tier == TranslationConfidenceTier.HIGH_CULTURAL_AI
    val accentColor = when (report.tier) {
        TranslationConfidenceTier.HIGH_CULTURAL_AI -> Color(0xFF2E7D32)
        TranslationConfidenceTier.VERIFIED_OFFLINE_PACK -> Color(0xFF0369A1)
        TranslationConfidenceTier.BASIC_OFFLINE_ESTIMATE -> Color(0xFFB45309)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (isHighAi) Icons.Default.Verified else Icons.Default.Speed,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = report.summaryTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Reliability Score & Exact Engine Version Banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Reliability Score: ${report.reliabilityScore}/100",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = report.engineVersion,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (report.reliabilityScore / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = accentColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }

                Text(
                    text = report.explanation,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = report.registerCoverageNote,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TealDark
                        )
                    }
                }
                if (report.canRetryWithAi) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenOfflinePacks()
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DownloadForOffline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Manage Offline Language Packs", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            if (report.canRetryWithAi) {
                Button(
                    onClick = {
                        onDismiss()
                        onRetryWithAi()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confidence_retry_ai_btn")
                ) {
                    Text("Re-run with AI", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = if (report.canRetryWithAi) {
            {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Close")
                }
            }
        } else null
    )
}

// =============================================================================
// 2. INTERACTIVE SAMPLE LESSON PREVIEW CARD & BOTTOM SHEET (TRY BEFORE BUYING)
// =============================================================================
@Composable
fun SampleLessonPreviewTriggerCard(
    onOpenPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val module = ServiceCharacteristicsRepository.sampleLessonModule
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sample_lesson_trigger_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        ),
        border = BorderStroke(1.5.dp, TealPrimary.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = TealPrimary,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "EXPERIENCE BEFORE YOU SUBSCRIBE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = "Try a Real 2-Minute Sample Lesson",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${module.title} · Audio + Quick Check",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onOpenPreview,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_sample_lesson_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start Free Interactive Preview", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SampleLessonPreviewSheet(
    onSelectRecommendedPlan: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val module = ServiceCharacteristicsRepository.sampleLessonModule
    var selectedQuizIndex by remember { mutableStateOf<Int?>(null) }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val speech = TextToSpeech(context) { }
        tts = speech
        onDispose {
            try {
                speech.stop()
                speech.shutdown()
            } catch (_: Exception) {
            }
        }
    }

    fun speakLine(content: String, lang: TargetLanguage) {
        tts?.let { engine ->
            engine.language = if (lang == TargetLanguage.BANGLA) Locale("bn", "BD") else Locale.US
            engine.speak(content, TextToSpeech.QUEUE_FLUSH, null, "sample_lesson_${System.currentTimeMillis()}")
            Toast.makeText(context, "Playing ${lang.displayName} sample…", Toast.LENGTH_SHORT).show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("sample_lesson_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(TealDark, TealPrimary)))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = module.durationLabel.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB2DFDB),
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = module.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = module.subtitle,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            module.lines.forEach { line ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = TealPrimary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = line.registerBadge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = line.speakerContext,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = line.banglaText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = line.phonetic,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            color = TealPrimary
                        )
                        Text(
                            text = "English: \"${line.englishText}\"",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = line.insightNote,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { speakLine(line.banglaText, TargetLanguage.BANGLA) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Hear Bangla", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = { speakLine(line.englishText, TargetLanguage.ENGLISH_US) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Hear English", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Interactive Quick Check
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = module.quizPrompt,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    module.quizOptions.forEachIndexed { index, optionText ->
                        val isSelected = selectedQuizIndex == index
                        val isCorrect = index == module.correctOptionIndex
                        val bg = when {
                            selectedQuizIndex == null -> MaterialTheme.colorScheme.surface
                            isSelected && isCorrect -> Color(0xFFE8F5E9)
                            isSelected && !isCorrect -> Color(0xFFFFEBEE)
                            isCorrect -> Color(0xFFE8F5E9)
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val borderCol = when {
                            selectedQuizIndex == null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            isCorrect -> Color(0xFF4CAF50)
                            isSelected -> Color(0xFFEF4444)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            border = BorderStroke(1.dp, borderCol),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedQuizIndex = index }
                                .testTag("sample_quiz_opt_$index")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = optionText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (selectedQuizIndex != null && isCorrect) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Correct option",
                                        tint = Color(0xFF2E7D32),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = selectedQuizIndex != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = TealPrimary.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = module.quizExplanation,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = TealDark,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onDismiss()
                    onSelectRecommendedPlan(module.recommendedTierId)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("sample_lesson_enroll_btn")
            ) {
                Text("Unlock Full Coaching Track (Coach Plan)", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// =============================================================================
// 3. COACH QUALITY STANDARDS & DIALECT CONSISTENCY RUBRIC
// =============================================================================
@Composable
fun CoachStandardsBannerCard(
    onOpenFullRubric: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("coach_standards_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = TealPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CONSISTENT QUALITY ACROSS EVERY MENTOR",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = "Platform-enforced CEFR & dialect standards for every session",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ServiceCharacteristicsRepository.coachStandardPillars.forEach { pillar ->
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(15.dp)
                    )
                    Column {
                        Text(
                            text = pillar.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = pillar.shortSummary,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenFullRubric,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_coach_standards_btn")
            ) {
                Text("Inspect Full Session & Dialect Rubric", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealDark)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoachStandardsSheet(
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("coach_standards_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Verified Coaching & Dialect Rubric",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Regardless of which mentor, time slot, or region you choose, every 1:1 session runs on the exact same quality structure.",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ServiceCharacteristicsRepository.coachStandardPillars.forEach { pillar ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = pillar.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealDark
                        )
                        Text(
                            text = pillar.verificationDetail,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

// =============================================================================
// 4. LIVE 1:1 SESSION PREP & CO-CREATION CHECKLIST SHEET
// =============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionPrepBookingSheet(
    coach: CoachProfile,
    selectedRegion: CurrencyRegion,
    onConfirmBooking: (SessionPrepBookingRecord) -> Unit,
    onDismiss: () -> Unit
) {
    val rate = if (selectedRegion == CurrencyRegion.BANGLADESH) "৳${coach.bdtHourly}" else "$${coach.usdHourly}"
    var selectedGoal by remember { mutableStateOf(ServiceCharacteristicsRepository.sessionGoalOptions.first()) }
    var selectedDialect by remember { mutableStateOf(ServiceCharacteristicsRepository.dialectTrackOptions.first()) }
    var checkedItems by remember {
        mutableStateOf(setOf(ServiceCharacteristicsRepository.readinessChecklistItems.first()))
    }
    var customNote by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("session_prep_booking_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PREP & BOOK 1:1 SESSION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary,
                        letterSpacing = 0.6.sp
                    )
                    Text(
                        text = coach.name,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${coach.title} · $rate / 50 min",
                        fontSize = 12.sp,
                        color = TealDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "Great live sessions are built together. Pick your focus and dialect track so ${coach.name.substringBefore(" ")} prepares tailored examples before you connect.",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Focus Goal Chips
            Text(
                text = "1. SESSION FOCUS GOAL",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TealDark
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ServiceCharacteristicsRepository.sessionGoalOptions.forEach { goal ->
                    val isSelected = selectedGoal == goal
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedGoal = goal }
                            .testTag("prep_goal_chip_${goal.take(10)}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = goal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Dialect Track Chips
            Text(
                text = "2. DIALECT & REGISTER TRACK",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TealDark
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ServiceCharacteristicsRepository.dialectTrackOptions.forEach { track ->
                    val isSelected = selectedDialect == track
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) TealDark else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedDialect = track }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = track,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Pre-session Readiness Checklist
            Text(
                text = "3. QUICK READINESS CHECKLIST",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TealDark
            )
            ServiceCharacteristicsRepository.readinessChecklistItems.forEach { item ->
                val checked = item in checkedItems
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (checked) TealPrimary.copy(alpha = 0.09f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, if (checked) TealPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            checkedItems = if (checked) checkedItems - item else checkedItems + item
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                            contentDescription = if (checked) "Checked" else "Unchecked",
                            tint = if (checked) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = item,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            OutlinedTextField(
                value = customNote,
                onValueChange = { customNote = it },
                label = { Text("Optional phrase or scenario for your mentor") },
                placeholder = { Text("e.g., Practice polite disagreement with my US tech lead") },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prep_custom_note_input")
            )

            Button(
                onClick = {
                    onConfirmBooking(
                        SessionPrepBookingRecord(
                            coachId = coach.id,
                            coachName = coach.name,
                            focusGoal = selectedGoal,
                            dialectTrack = selectedDialect,
                            checkedPrepItems = checkedItems.toList(),
                            customNote = customNote.trim()
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("confirm_prep_booking_btn")
            ) {
                Text("Save Prep & Confirm 1:1 Request", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
fun ActiveSessionPrepBannerCard(
    record: SessionPrepBookingRecord,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_session_prep_banner"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9).copy(alpha = 0.7f)),
        border = BorderStroke(1.dp, Color(0xFF4CAF50).copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EventAvailable,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "1:1 SESSION BRIEF READY · ${record.coachName.uppercase()}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32),
                    letterSpacing = 0.5.sp
                )
            }
            Text(
                text = "Focus: ${record.focusGoal} (${record.dialectTrack})",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (record.customNote.isNotBlank()) {
                Text(
                    text = "Your note: \"${record.customNote}\"",
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${record.checkedPrepItems.size} readiness step(s) confirmed",
                fontSize = 11.sp,
                color = Color(0xFF2E7D32)
            )
        }
    }
}
