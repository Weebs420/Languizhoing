package com.example.banglatranslator.ui.components.translator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.ai.AiExecutionMeta
import com.example.banglatranslator.data.ai.AiProviderKind
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.ui.components.intelligence.BhashaErrorState
import com.example.banglatranslator.ui.components.intelligence.BhashaOfflineFallbackBanner

/**
 * Extracted source input header displaying active language, auto-detect pill,
 * and live word/character counts.
 */
@Composable
fun TranslatorInputHeader(
    sourceLanguage: TargetLanguage,
    detectedLabel: String?,
    text: String,
    themeDark: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("translator_input_header"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (sourceLanguage == TargetLanguage.AUTO_DETECT) {
                        "AUTO-DETECT INPUT"
                    } else {
                        "${sourceLanguage.displayName.uppercase()} INPUT"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (sourceLanguage == TargetLanguage.AUTO_DETECT && !detectedLabel.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = detectedLabel,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeDark,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            val wordCount = if (text.isBlank()) 0 else text.trim().split(Regex("\\s+")).size
            Text(
                text = "$wordCount ${if (wordCount == 1) "word" else "words"} · ${text.length}/4000",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = "2. Enter or paste phrase — idioms, street slang, Banglish & any global language are translated faithfully.",
            style = MaterialTheme.typography.bodySmall,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Shown strictly when a live translation request fell back to local processing
 * or returned an explicit error, keeping normal online flows clean.
 */
@Composable
fun TranslatorResultFallbackBanner(
    executionMeta: AiExecutionMeta?,
    errorMessage: String? = null,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (!errorMessage.isNullOrBlank()) {
            BhashaErrorState(
                message = errorMessage,
                onRetry = onRetry
            )
        }
        if (executionMeta?.provider == AiProviderKind.LOCAL_FALLBACK) {
            val detail = executionMeta.notice?.takeIf { it.isNotBlank() }
                ?: "Live translation was unavailable, so a local fallback was used. Saved vocabulary and dictionary features remain available."
            BhashaOfflineFallbackBanner(message = detail)
        }
    }
}
