package com.example.banglatranslator.ui.components.translator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.ui.theme.BhashaShapes

enum class TranslationContextPreset(
    val label: String,
    val guidance: String
) {
    AUTO("Auto", "Detect context automatically"),
    EVERYDAY("Everyday", "Natural daily conversation"),
    ACADEMIC("Academic", "University & classroom style"),
    WORKPLACE("Workplace", "Clear professional team tone"),
    CUSTOMER_SERVICE("Service", "Polite customer communication"),
    TRAVEL("Travel", "Practical directions & transit"),
    JOB_INTERVIEW("Interview", "Confident, concise phrasing"),
    FORMAL_WRITING("Formal", "Emails, reports & letters"),
    SOCIAL_MEDIA("Social", "Short conversational style")
}

data class AmbiguityNotice(
    val headline: String,
    val detail: String,
    val alternatives: List<String> = emptyList()
)

/**
 * Deterministic ambiguity detector flagging cases where Bangla and the target
 * language encode different information (e.g., gender-neutral pronouns or
 * politeness levels) so the UI never silently invents missing context.
 */
object TranslationAmbiguityDetector {

    private val banglaGenderNeutralPronouns = Regex("""(^|[\s,।?!])(সে|তিনি|তার|তাকে|তাঁর|তাঁকে|ও|ওর|ওকে)(?=[\s,।?!]|$)""")
    private val banglaHonorificPronouns = Regex("""(^|[\s,।?!])(আপনি|তুমি|তুই|আপনার|তোমার|তোর)(?=[\s,।?!]|$)""")

    fun detect(
        sourceText: String,
        translatedText: String,
        isBanglaToTarget: Boolean
    ): AmbiguityNotice? {
        if (!isBanglaToTarget || sourceText.isBlank()) return null

        val trimmedSource = sourceText.trim()
        val hasGenderNeutralPronoun = banglaGenderNeutralPronouns.containsMatchIn(trimmedSource)
        if (hasGenderNeutralPronoun) {
            val alts = buildList {
                if (translatedText.contains(Regex("""\bhe\b""", RegexOption.IGNORE_CASE))) {
                    add(translatedText.replace(Regex("""\bHe\b"""), "She").replace(Regex("""\bhe\b"""), "she"))
                } else if (translatedText.contains(Regex("""\bshe\b""", RegexOption.IGNORE_CASE))) {
                    add(translatedText.replace(Regex("""\bShe\b"""), "He").replace(Regex("""\bshe\b"""), "he"))
                } else {
                    add("He / She / They depending on who you mean")
                }
            }
            return AmbiguityNotice(
                headline = "Possible gender ambiguity",
                detail = "Bangla pronouns like \"সে\" or \"তিনি\" do not specify gender. Confirm who you mean before sending in formal writing.",
                alternatives = alts
            )
        }

        if (banglaHonorificPronouns.containsMatchIn(trimmedSource)) {
            return AmbiguityNotice(
                headline = "Politeness level shifts in translation",
                detail = "English uses \"you\" for আপনি, তুমি, and তুই. Check tone choices below to keep the right level of respect."
            )
        }

        return null
    }
}

/**
 * Compact optional context selector defaulting to Auto so learners are never
 * forced to pick a context on every translation.
 */
@Composable
fun TranslatorContextSelectorStrip(
    selected: TranslationContextPreset,
    onSelect: (TranslationContextPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("translator_context_strip"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TranslationContextPreset.entries.forEach { preset ->
            FilterChip(
                selected = selected == preset,
                onClick = { onSelect(preset) },
                label = { Text(preset.label, fontSize = 11.sp) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("translation_context_${preset.name.lowercase()}")
            )
        }
    }
}

/**
 * Honest ambiguity notice explaining alternative readings when source context
 * leaves gender or honorific intent unspecified.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslationAmbiguityCard(
    notice: AmbiguityNotice,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = BhashaShapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("translation_ambiguity_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Translation ambiguity note",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = notice.headline,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Text(
                text = notice.detail,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            if (notice.alternatives.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    notice.alternatives.forEach { alt ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = "Alt: $alt",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
