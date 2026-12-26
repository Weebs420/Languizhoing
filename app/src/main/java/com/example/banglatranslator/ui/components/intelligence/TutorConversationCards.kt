package com.example.banglatranslator.ui.components.intelligence

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.intelligence.TutorRecoveryAction
import com.example.banglatranslator.ui.theme.BhashaShapes
import com.example.banglatranslator.ui.theme.EvidenceIndependent
import com.example.banglatranslator.ui.theme.EvidenceIndependentBg

/**
 * Purposeful welcome card shown when an AI Tutor chat session is empty.
 * Routes directly to real workflows instead of a generic greeting.
 */
@Composable
fun TutorSmartWelcomeCard(
    onSelectPrompt: (String) -> Unit,
    onOpenErrors: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = BhashaShapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tutor_smart_welcome_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EvidenceIndependentBg
                ) {
                    Text(
                        text = "READY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = EvidenceIndependent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "Hi! What would you like to improve today?",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WelcomeShortcutTile(
                    icon = Icons.Default.Translate,
                    title = "Understand a sentence",
                    subtitle = "Natural phrasing & tone",
                    tag = "welcome_understand_btn",
                    onClick = { onSelectPrompt("Translate and explain why: \"I want to discuss this matter with you.\"") },
                    modifier = Modifier.weight(1f)
                )
                WelcomeShortcutTile(
                    icon = Icons.Default.Forum,
                    title = "Practice a conversation",
                    subtitle = "Everyday & work chats",
                    tag = "welcome_practice_btn",
                    onClick = { onSelectPrompt("Start a short workplace conversation practice with me.") },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WelcomeShortcutTile(
                    icon = Icons.Default.AutoFixHigh,
                    title = "Fix my mistakes",
                    subtitle = "Grammar & word choice",
                    tag = "welcome_errors_btn",
                    onClick = onOpenErrors,
                    modifier = Modifier.weight(1f)
                )
                WelcomeShortcutTile(
                    icon = Icons.Default.Headphones,
                    title = "Improve listening",
                    subtitle = "Comprehension practice",
                    tag = "welcome_listening_btn",
                    onClick = { onSelectPrompt("Give me a short listening comprehension dialogue and one question.") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WelcomeShortcutTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = modifier
            .heightIn(min = 68.dp)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Recoverable quick-reply chips displayed after tutor turns so learners can simplify,
 * request another example, view a Bangla note, continue practicing, or restart cleanly.
 */
@Composable
fun TutorRecoveryStrip(
    onAction: (TutorRecoveryAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TutorRecoveryAction.entries.forEach { action ->
            AssistChip(
                onClick = { onAction(action) },
                label = { Text(action.label, fontSize = 11.sp, maxLines = 1) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tutor_recovery_${action.id}")
            )
        }
    }
}
