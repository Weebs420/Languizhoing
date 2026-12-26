package com.example.banglatranslator.ui.components.communication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.ui.theme.BhashaShapes

enum class RoleplayLevelHint(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class RoleplayInputPreference(val label: String) {
    TEXT("Text"),
    VOICE_ASSISTED("Voice-assisted")
}

data class RoleplaySetupConfig(
    val levelHint: RoleplayLevelHint = RoleplayLevelHint.INTERMEDIATE,
    val targetTurns: Int = 5,
    val inputPreference: RoleplayInputPreference = RoleplayInputPreference.TEXT
)

data class RoleplayMissionBrief(
    val scenario: String,
    val learnerRole: String,
    val aiRole: String,
    val objective: String,
    val levelLabel: String,
    val successCriteria: List<String>
)

/**
 * Lightweight pre-session setup sheet letting learners customize difficulty hint,
 * session length, and input mode before launching a conversation simulation.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RoleplaySetupSheet(
    scenarioTitle: String,
    initialConfig: RoleplaySetupConfig = RoleplaySetupConfig(),
    onStart: (RoleplaySetupConfig) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    targetPhrase: String? = null,
    missionBrief: RoleplayMissionBrief? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var levelHint by remember(initialConfig) { mutableStateOf(initialConfig.levelHint) }
    var targetTurns by remember(initialConfig) { mutableIntStateOf(initialConfig.targetTurns) }
    var inputPref by remember(initialConfig) { mutableStateOf(initialConfig.inputPreference) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier.testTag("roleplay_setup_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Roleplay Setup",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = scenarioTitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("roleplay_setup_close_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close roleplay setup")
                }
            }

            missionBrief?.let { brief ->
                Surface(
                    shape = BhashaShapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("roleplay_mission_brief")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Mission brief · ${brief.levelLabel}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("Scenario: ${brief.scenario}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Your role: ${brief.learnerRole}  •  AI role: ${brief.aiRole}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Objective: ${brief.objective}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        if (brief.successCriteria.isNotEmpty()) {
                            Text(
                                text = "Success criteria: " + brief.successCriteria.joinToString(" · "),
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (!targetPhrase.isNullOrBlank()) {
                Surface(
                    shape = BhashaShapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("roleplay_setup_target_phrase")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Phrase to weave in",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "\"$targetPhrase\"",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Text("Level hint", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RoleplayLevelHint.entries.forEach { level ->
                    FilterChip(
                        selected = levelHint == level,
                        onClick = { levelHint = level },
                        label = { Text(level.label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("roleplay_level_${level.name.lowercase()}")
                    )
                }
            }

            Text("Target turns", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(3, 5, 8).forEach { turns ->
                    FilterChip(
                        selected = targetTurns == turns,
                        onClick = { targetTurns = turns },
                        label = { Text("$turns turns") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("roleplay_turns_$turns")
                    )
                }
            }

            Text("Input mode", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RoleplayInputPreference.entries.forEach { pref ->
                    FilterChip(
                        selected = inputPref == pref,
                        onClick = { inputPref = pref },
                        label = { Text(pref.label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("roleplay_input_${pref.name.lowercase()}")
                    )
                }
            }

            Button(
                onClick = {
                    onStart(
                        RoleplaySetupConfig(
                            levelHint = levelHint,
                            targetTurns = targetTurns,
                            inputPreference = inputPref
                        )
                    )
                },
                shape = BhashaShapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("roleplay_setup_start_btn")
            ) {
                Text("Start roleplay", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
