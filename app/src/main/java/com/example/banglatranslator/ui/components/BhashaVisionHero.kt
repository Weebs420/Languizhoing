package com.example.banglatranslator.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GTranslate
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.R
import com.example.banglatranslator.data.ProductDecisionsRepository
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

/**
 * Six-pillar communication development journey for Bhasha AI.
 */
enum class BhashaVisionPillar(
    val id: String,
    val label: String,
    val description: String,
    val icon: ImageVector
) {
    TRANSLATE(
        id = "translate",
        label = "Translate",
        description = "Understand what a message means.",
        icon = Icons.Default.GTranslate
    ),
    UNDERSTAND(
        id = "understand",
        label = "Understand",
        description = "Learn context, grammar and tone.",
        icon = Icons.Default.AutoStories
    ),
    LISTEN(
        id = "listen",
        label = "Listen",
        description = "Recognize natural speech.",
        icon = Icons.Default.Headphones
    ),
    PRACTICE(
        id = "practice",
        label = "Practice",
        description = "Use language in realistic situations.",
        icon = Icons.Default.Forum
    ),
    SPEAK(
        id = "speak",
        label = "Speak",
        description = "Express your own thoughts.",
        icon = Icons.Default.RecordVoiceOver
    ),
    REMEMBER(
        id = "remember",
        label = "Remember",
        description = "Retain useful expressions and skills.",
        icon = Icons.Default.Bookmark
    )
}

/**
 * Full-bleed decorative backdrop displaying the user-provided Bhasha AI globe & speech-bubble
 * artwork behind a refined teal scrim to preserve WCAG AA contrast for header text and pills.
 */
@Composable
fun BhashaVisionArtworkBackdrop(
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.hero_bhasha_vision),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.52f,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            TealDark.copy(alpha = 0.86f),
                            TealPrimary.copy(alpha = 0.62f),
                            Color(0xFF064E54).copy(alpha = 0.58f)
                        )
                    )
                )
        )
    }
}

/**
 * Compact, interactive 6-pillar Bhasha AI vision strip showing how Translate flows into
 * Understand, Listen, Practice, Speak, and Remember.
 */
@Composable
fun BhashaVisionJourneyStrip(
    onPillarClick: (BhashaVisionPillar) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = BhashaShapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("bhasha_vision_journey_strip")
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = ProductDecisionsRepository.brandPromise,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap any stage to move from understanding to independent communication.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BhashaVisionPillar.entries.forEach { pillar ->
                    val isPrimary = pillar == BhashaVisionPillar.TRANSLATE
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isPrimary) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isPrimary) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                            }
                        ),
                        modifier = Modifier
                            .width(134.dp)
                            .heightIn(min = 76.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onPillarClick(pillar) }
                            .testTag("vision_pillar_${pillar.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = pillar.icon,
                                    contentDescription = pillar.label,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = pillar.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = pillar.description,
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
