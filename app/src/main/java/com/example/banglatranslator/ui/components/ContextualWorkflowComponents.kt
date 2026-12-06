package com.example.banglatranslator.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.ConsumerClassificationRepository
import com.example.banglatranslator.model.DailyShortcutEntry
import com.example.banglatranslator.model.DiscoveryTipTarget
import com.example.banglatranslator.model.ProactiveDiscoveryTip
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

/**
 * Convenience workflow strip: 1-tap everyday commute, dining, bargaining & work phrases (>=48dp touch targets).
 */
@Composable
fun EverydayQuickShortcutsRow(
    onSelectShortcut: (DailyShortcutEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "QUICK EVERYDAY (1-TAP)",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = TealPrimary,
            letterSpacing = 0.6.sp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ConsumerClassificationRepository.dailyConvenienceShortcuts.forEach { shortcut ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectShortcut(shortcut) }
                        .testTag("convenience_shortcut_${shortcut.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = shortcut.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TealDark
                        )
                    }
                }
            }
        }
    }
}

/**
 * Unsought proactive discovery banner: gently highlights helpful built-in tools
 * matched to the current translation moment, with persistent 1-tap dismissal.
 */
@Composable
fun ProactiveDiscoveryTipCard(
    tip: ProactiveDiscoveryTip,
    onActionClick: (DiscoveryTipTarget) -> Unit,
    onDismissTip: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (tip.target) {
        DiscoveryTipTarget.OFFLINE_PACKS -> Icons.Default.DownloadForOffline
        DiscoveryTipTarget.SPLIT_CONVERSATION -> Icons.Default.RecordVoiceOver
        DiscoveryTipTarget.VOCAB_FLASHCARDS -> Icons.Default.Style
        DiscoveryTipTarget.GRAMMAR_GUIDE -> Icons.Default.School
        DiscoveryTipTarget.URGENT_PHRASES -> Icons.Default.LocalHospital
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        ),
        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("unsought_discovery_tip")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "HELPFUL TOOL FOR THIS MOMENT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealPrimary,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = tip.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                IconButton(
                    onClick = { onDismissTip(tip.id) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("dismiss_discovery_tip_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss tip",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = tip.message,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(
                onClick = { onActionClick(tip.target) },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("discovery_tip_action_btn")
            ) {
                Text(
                    text = tip.actionLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealDark
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = TealDark,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
