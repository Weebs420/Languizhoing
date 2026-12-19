package com.example.banglatranslator.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.GeminiTranslationService
import com.example.banglatranslator.data.ProductPortfolioRepository
import com.example.banglatranslator.data.ServiceCharacteristicsRepository
import com.example.banglatranslator.model.DocumentParagraphTranslation
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentStudioBottomSheet(
    initialSourceLanguage: TargetLanguage,
    initialTargetLanguage: TargetLanguage,
    initialTone: Tone,
    onSpeakText: (String, TargetLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    var docText by remember {
        mutableStateOf(ProductPortfolioRepository.documentSampleTemplates.first().content)
    }
    var sourceLang by remember { mutableStateOf(initialSourceLanguage) }
    var targetLang by remember {
        mutableStateOf(if (initialTargetLanguage == TargetLanguage.AUTO_DETECT) TargetLanguage.ENGLISH_US else initialTargetLanguage)
    }
    var tone by remember { mutableStateOf(initialTone) }
    var isTranslating by remember { mutableStateOf(false) }
    var completedParagraphs by remember { mutableIntStateOf(0) }
    var totalParagraphs by remember { mutableIntStateOf(0) }
    var docElapsedMs by remember { mutableLongStateOf(0L) }
    var translatedParagraphs by remember { mutableStateOf<List<DocumentParagraphTranslation>>(emptyList()) }

    LaunchedEffect(isTranslating) {
        if (isTranslating) {
            docElapsedMs = 0L
            while (true) {
                kotlinx.coroutines.delay(100L)
                docElapsedMs += 100L
            }
        }
    }

    val quickTargetOptions = remember {
        listOf(
            TargetLanguage.ENGLISH_US,
            TargetLanguage.BANGLA,
            TargetLanguage.ENGLISH_UK,
            TargetLanguage.ARABIC,
            TargetLanguage.SPANISH,
            TargetLanguage.HINDI,
            TargetLanguage.FRENCH,
            TargetLanguage.GERMAN
        )
    }

    fun splitParagraphs(raw: String): List<String> {
        val byBlankLine = raw.trim().split(Regex("\\n\\s*\\n+"))
            .map { it.trim() }
            .filter { it.isNotBlank() }
        if (byBlankLine.size > 1) return byBlankLine
        val byNewline = raw.trim().split("\n")
            .map { it.trim() }
            .filter { it.isNotBlank() }
        return if (byNewline.isNotEmpty()) byNewline else emptyList()
    }

    fun translateDocument() {
        val paragraphs = splitParagraphs(docText)
        if (paragraphs.isEmpty() || isTranslating) return
        coroutineScope.launch {
            isTranslating = true
            completedParagraphs = 0
            totalParagraphs = paragraphs.size
            translatedParagraphs = emptyList()
            val outputs = mutableListOf<DocumentParagraphTranslation>()
            paragraphs.forEachIndexed { idx, para ->
                val res = GeminiTranslationService.translate(
                    banglaText = para,
                    targetLanguage = targetLang,
                    tone = tone,
                    isBanglaToTarget = sourceLang == TargetLanguage.BANGLA,
                    sourceLanguage = sourceLang,
                    isClassicBanglaLayout = false
                )
                val reliability = ServiceCharacteristicsRepository.evaluateTranslationReliability(res)
                outputs.add(
                    DocumentParagraphTranslation(
                        index = idx + 1,
                        sourceParagraph = para,
                        translatedText = res.translation,
                        engineVersion = reliability.engineVersion,
                        isGeminiPowered = res.isGeminiPowered,
                        reliabilityScore = reliability.reliabilityScore
                    )
                )
                completedParagraphs = idx + 1
                translatedParagraphs = outputs.toList()
            }
            isTranslating = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("document_studio_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(TealDark, TealPrimary)))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "LONG-FORM DOCUMENT STUDIO",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Multi-Paragraph Translation",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Paste emails, notices, or essays. Each paragraph keeps consistent tone and layout.",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_doc_studio_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close document studio",
                            tint = Color.White
                        )
                    }
                }
            }

            // Sample Document Templates
            Text(
                text = "QUICK TEMPLATES",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TealPrimary,
                letterSpacing = 0.7.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProductPortfolioRepository.documentSampleTemplates.forEach { tmpl ->
                    FilterChip(
                        selected = docText.trim() == tmpl.content.trim(),
                        onClick = {
                            docText = tmpl.content
                            sourceLang = TargetLanguage.AUTO_DETECT
                            targetLang = tmpl.targetLanguage
                            tone = tmpl.tone
                            translatedParagraphs = emptyList()
                        },
                        label = { Text(tmpl.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("doc_tmpl_${tmpl.id}")
                    )
                }
            }

            // Target Language & Tone Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                quickTargetOptions.forEach { lang ->
                    val selected = targetLang == lang
                    FilterChip(
                        selected = selected,
                        onClick = { targetLang = lang },
                        label = { Text("${lang.flagEmoji} ${lang.displayName.substringBefore(" ")}", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TealPrimary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Tone.values().forEach { toneOption ->
                    val selected = tone == toneOption
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { tone = toneOption }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = toneOption.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = docText,
                onValueChange = { if (it.length <= 6000) docText = it },
                label = { Text("Multi-paragraph source text (separate paragraphs with a blank line)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 136.dp)
                    .testTag("doc_studio_input"),
                shape = RoundedCornerShape(12.dp)
            )

            Button(
                onClick = { translateDocument() },
                enabled = docText.isNotBlank() && !isTranslating,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("doc_studio_translate_btn")
            ) {
                if (isTranslating) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val activeSection = (completedParagraphs + 1).coerceAtMost(totalParagraphs.coerceAtLeast(1))
                    Text(
                        text = "Translating section $activeSection of ${totalParagraphs.coerceAtLeast(1)}…",
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Translate ${splitParagraphs(docText).size.coerceAtLeast(1)} Paragraphs → ${targetLang.displayName}",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isTranslating && totalParagraphs > 0) {
                val fraction = (completedParagraphs.toFloat() / totalParagraphs.toFloat()).coerceIn(0.05f, 1f)
                val pct = ((completedParagraphs.toFloat() / totalParagraphs.toFloat()) * 100).toInt()
                val remainingCount = (totalParagraphs - completedParagraphs).coerceAtLeast(0)
                val etaLabel = when {
                    remainingCount == 0 -> "Finishing up…"
                    completedParagraphs == 0 -> "~${((totalParagraphs * 15) + 9) / 10}s est."
                    else -> {
                        val avgMsPerPara = (docElapsedMs / completedParagraphs).coerceAtLeast(400L)
                        val etaSec = ((avgMsPerPara * remainingCount) + 999L) / 1000L
                        "~${etaSec.coerceAtLeast(1L)}s left"
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doc_studio_progress_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Completed $completedParagraphs of $totalParagraphs sections ($pct%)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealDark
                            )
                            Text(
                                text = etaLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TealPrimary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = TealPrimary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            if (translatedParagraphs.isNotEmpty()) {
                val fullCombined = translatedParagraphs.joinToString("\n\n") { it.translatedText }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TRANSLATED SECTIONS (${translatedParagraphs.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary
                    )
                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(fullCombined))
                            Toast.makeText(context, "Full translated document copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy full document", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Full Document", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                translatedParagraphs.forEach { item ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Paragraph ${item.index}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealPrimary
                                )
                                Text(
                                    text = "${item.reliabilityScore}% · ${item.engineVersion}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = item.sourceParagraph,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            Text(
                                text = item.translatedText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onSpeakText(item.translatedText, targetLang) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Listen", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(item.translatedText))
                                        Toast.makeText(context, "Paragraph ${item.index} copied", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy paragraph", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
