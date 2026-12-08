package com.example.banglatranslator.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.ProductLevelsRepository
import com.example.banglatranslator.model.RoadmapActionTarget
import com.example.banglatranslator.model.RoadmapStage
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

private enum class RoadmapModalTab(val label: String) {
    HIGHLIGHTS("Highlights"),
    WISHLIST("Wishlist"),
    EARLY_LABS("Early Labs")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CapabilityRoadmapBottomSheet(
    onDismiss: () -> Unit,
    onTriggerCapability: (RoadmapActionTarget) -> Unit
) {
    val capabilities = ProductLevelsRepository.userFacingCapabilities
    var selectedTab by remember { mutableStateOf(RoadmapModalTab.HIGHLIGHTS) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("capability_roadmap_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                            text = "WHAT'S NEW & ROADMAP",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Capabilities & Next Horizon",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Try newly launched voice, split conversation, flashcards & offline packs—plus what comes next.",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_roadmap_sheet_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close roadmap",
                            tint = Color.White
                        )
                    }
                }
            }

            // Clean 3-Tab Switcher (Highlights | Wishlist | Early Labs)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RoadmapModalTab.values().forEach { tab ->
                    val isSelected = selectedTab == tab
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("roadmap_tab_${tab.name.lowercase()}")
                    )
                }
            }

            when (selectedTab) {
                RoadmapModalTab.HIGHLIGHTS -> {
                    capabilities.forEach { item ->
                val badgeColors = when (item.stage) {
                    RoadmapStage.JUST_LAUNCHED -> TealPrimary to Color.White
                    RoadmapStage.LIVE_NOW -> MaterialTheme.colorScheme.primaryContainer to TealDark
                    RoadmapStage.NEXT_UP -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
                }
                val icon = when (item.actionTarget) {
                    RoadmapActionTarget.VOICE_INPUT -> Icons.Default.Mic
                    RoadmapActionTarget.DUAL_MIC_CONVERSATION -> Icons.Default.RecordVoiceOver
                    RoadmapActionTarget.VOCAB_FLASHCARDS -> Icons.Default.Style
                    RoadmapActionTarget.OFFLINE_PACKS -> Icons.Default.DownloadForOffline
                    RoadmapActionTarget.TRANSLATOR_TONE -> Icons.Default.Tune
                    RoadmapActionTarget.SPOKEN_GUIDE -> Icons.Default.School
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (item.stage == RoadmapStage.JUST_LAUNCHED) TealPrimary.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("roadmap_item_${item.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(TealPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = TealPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = item.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = badgeColors.first
                                    ) {
                                        Text(
                                            text = item.stage.badge,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeColors.second,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = item.subtitle,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (item.stage != RoadmapStage.NEXT_UP) {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onTriggerCapability(item.actionTarget)
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("roadmap_action_${item.id}")
                            ) {
                                Text(
                                    text = item.actionLabel,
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
                }
                }
                RoadmapModalTab.WISHLIST -> {
                    IdeaWishlistTabContent()
                }
                RoadmapModalTab.EARLY_LABS -> {
                    EarlyAccessLabsTabContent()
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("bottom_close_roadmap_btn")
            ) {
                Text("Close", fontWeight = FontWeight.Bold)
            }
        }
    }
}
