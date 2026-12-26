package com.example.banglatranslator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.banglatranslator.model.AgentTeachingExperience
import com.example.banglatranslator.model.BigFiveDomain
import com.example.banglatranslator.model.BigFiveProfile
import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.EvidenceSource
import com.example.banglatranslator.model.LearnerKnowledgeProfile
import com.example.banglatranslator.model.LearnerProfile
import com.example.banglatranslator.model.LearnerUnderstanding
import com.example.banglatranslator.model.RecurringError
import com.example.banglatranslator.data.FlashcardSrsRepository
import com.example.banglatranslator.data.VocabularyRepository
import com.example.banglatranslator.data.communication.CommunicationAcademyRepository
import com.example.banglatranslator.data.communication.CommunicationRepository
import com.example.banglatranslator.data.intelligence.ErrorDiagnosisCategory
import com.example.banglatranslator.data.intelligence.ErrorPatternAnalyzer
import com.example.banglatranslator.data.intelligence.LearnerIntelligenceEngine
import com.example.banglatranslator.model.TutorPersona
import com.example.banglatranslator.ui.AiTutorUiState
import com.example.banglatranslator.ui.TutorSyncStatus
import com.example.banglatranslator.analytics.LearnerMetadataExporter
import com.example.banglatranslator.analytics.LearningOutcomeTracker
import com.example.banglatranslator.data.intelligence.OfflineLearningEventQueue
import com.example.banglatranslator.data.privacy.CloudAccountDeletionHelper
import com.example.banglatranslator.onboarding.LearnerOnboardingStore
import com.example.banglatranslator.ui.components.intelligence.ErrorDiagnosisCategoryBar
import com.example.banglatranslator.ui.components.intelligence.MemoryBoundariesCard
import com.example.banglatranslator.ui.components.intelligence.PersonalLearningPlanCard
import com.example.banglatranslator.ui.components.intelligence.PrivacyAndTransparencyCard
import com.example.banglatranslator.ui.components.intelligence.PrivacyCenterSheet
import com.example.banglatranslator.ui.components.intelligence.SkillEvidenceTimelineCard
import com.example.banglatranslator.ui.components.intelligence.UnifiedIntelligenceSummaryCard
import com.example.banglatranslator.ui.theme.CefrA1
import com.example.banglatranslator.ui.theme.CefrB1
import com.example.banglatranslator.ui.theme.CefrB2
import com.example.banglatranslator.ui.theme.CefrC1
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary
import kotlin.math.roundToInt

@Composable
fun PersonasManagerPanel(
    uiState: AiTutorUiState,
    onSelectPersona: (String) -> Unit,
    onCreatePersona: () -> Unit,
    onEditPersona: (TutorPersona) -> Unit,
    onDeletePersona: (String) -> Unit,
    onClearPersonaExperience: (String) -> Unit,
    onClearAllExperience: () -> Unit
) {
    val hasAnyExperience = uiState.teachingExperience.values.any {
        it.sessions > 0 || it.usefulFeedback > 0 || it.lessUsefulFeedback > 0
    }
    var pendingClearAll by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("AI Tutor Personas", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Consistent teaching behaviors stay separate from situational adaptation and teaching history. Assessment measures language outcomes—not personality labels.",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onCreatePersona,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("create_persona_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("New")
            }
        }

        if (hasAnyExperience) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { pendingClearAll = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("clear_all_experience_btn")
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Clear all teaching history", fontSize = 12.sp)
                }
            }
        }

        if (pendingClearAll) {
            AlertDialog(
                onDismissRequest = { pendingClearAll = false },
                title = { Text("Clear all teaching history?") },
                text = { Text("This resets saved session counts and reply ratings for all coaches. Your personas, chat history, and recurring language patterns remain intact.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pendingClearAll = false
                            onClearAllExperience()
                        }
                    ) { Text("Clear history") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingClearAll = false }) { Text("Cancel") }
                }
            )
        }

        uiState.allPersonas.forEach { persona ->
            val isSelected = persona.id == uiState.activePersonaId
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    if (isSelected) 2.dp else 1.dp,
                    if (isSelected) TealPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectPersona(persona.id) }
                    .testTag("persona_card_${persona.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(persona.name, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (persona.isCustom) CefrB2.copy(alpha = 0.14f) else TealPrimary.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = if (persona.isCustom) "CUSTOM" else "BUILT-IN",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (persona.isCustom) CefrB2 else TealDark,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                persona.roleDescription,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Active persona",
                                tint = TealPrimary
                            )
                        }
                    }

                    Text(
                        persona.teachingStyle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (persona.behavioralSpecification.isNotBlank()) {
                        Text(
                            text = "Behavior: ${persona.behavioralSpecification}",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("persona_behavioral_spec_${persona.id}")
                        )
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BigFiveDomain.entries.forEach { domain ->
                            val score = persona.bigFive.domainScore(domain)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "${domain.label.take(4)} $score",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    val exp = uiState.teachingExperience[persona.id]
                    val totalRatings = (exp?.usefulFeedback ?: 0) + (exp?.lessUsefulFeedback ?: 0)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CefrB2.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, CefrB2.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("persona_stats_${persona.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (exp != null && (exp.sessions > 0 || totalRatings > 0)) {
                                val rateText = if (totalRatings > 0) {
                                    "${(exp.usefulnessRate * 100).toInt()}% useful"
                                } else {
                                    "No ratings yet"
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${exp.sessions} session${if (exp.sessions == 1) "" else "s"} • $rateText",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CefrB2
                                    )
                                    Text(
                                        text = "${exp.usefulFeedback} up · ${exp.lessUsefulFeedback} down",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (exp.recentLanguage.isNotBlank() || exp.recentSkill.isNotBlank()) {
                                    Text(
                                        text = "Recent focus: ${listOf(exp.recentLanguage, exp.recentSkill).filter { it.isNotBlank() }.joinToString(" • ")}",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = { onClearPersonaExperience(persona.id) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("clear_persona_stats_${persona.id}")
                                    ) {
                                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Clear history", fontSize = 11.sp)
                                    }
                                }
                            } else {
                                Text(
                                    text = "No feedback yet — start a session and rate replies with thumbs up/down.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (persona.isCustom) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { onEditPersona(persona) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit persona", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Edit")
                            }
                            TextButton(
                                onClick = { onDeletePersona(persona.id) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete persona", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonaEditorSheet(
    initial: TutorPersona?,
    onSave: (TutorPersona) -> String?,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var role by remember { mutableStateOf(initial?.roleDescription ?: "") }
    var style by remember { mutableStateOf(initial?.teachingStyle ?: "") }
    var behavioralSpec by remember { mutableStateOf(initial?.behavioralSpecification ?: "") }
    var profile by remember {
        mutableStateOf(
            initial?.bigFive ?: BigFiveProfile(75, 75, 60, 75, 20)
        )
    }
    var expandedDomain by remember { mutableStateOf<BigFiveDomain?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null) "Create Custom Persona" else "Edit Custom Persona",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMessage = null },
                label = { Text("Persona Name") },
                placeholder = { Text("e.g., Dhaka Debate Coach") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = role,
                onValueChange = { role = it },
                label = { Text("Role Description") },
                placeholder = { Text("What scenario does this tutor specialize in?") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = style,
                onValueChange = { style = it },
                label = { Text("Teaching Style") },
                placeholder = { Text("How should it correct mistakes and encourage you?") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = behavioralSpec,
                onValueChange = { behavioralSpec = it },
                label = { Text("Behavioral Specification (Optional)") },
                placeholder = { Text("e.g., Wait before correcting, separate fluency from accuracy, avoid overwhelming lists") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("persona_behavioral_spec_input")
            )

            Text("Big Five Traits & Optional 30 Facets", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                profile.summary(includeFacets = false),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            BigFiveDomain.entries.forEach { domain ->
                val domainScore = profile.domainScore(domain)
                val isExpanded = expandedDomain == domain
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedDomain = if (isExpanded) null else domain },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${domain.label}: $domainScore/100",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (isExpanded) "Hide facets" else "6 facets",
                                fontSize = 11.sp,
                                color = TealPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Slider(
                            value = domainScore.toFloat(),
                            onValueChange = { newVal ->
                                profile = profile.withDomainScore(domain, newVal.roundToInt())
                            },
                            valueRange = 0f..100f
                        )
                        AnimatedVisibility(visible = isExpanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val currentFacets = profile.facetScores[domain]
                                    ?.takeIf { it.size == domain.facets.size }
                                    ?: List(domain.facets.size) { domainScore }
                                domain.facets.forEachIndexed { idx, facetName ->
                                    Column {
                                        Text(
                                            "$facetName: ${currentFacets[idx]}/100",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Slider(
                                            value = currentFacets[idx].toFloat(),
                                            onValueChange = { valFloat ->
                                                val updatedList = currentFacets.toMutableList()
                                                updatedList[idx] = valFloat.roundToInt().coerceIn(0, 100)
                                                val updatedMap = profile.facetScores.toMutableMap()
                                                updatedMap[domain] = updatedList
                                                profile = profile.copy(facetScores = updatedMap)
                                            },
                                            valueRange = 0f..100f
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            Button(
                onClick = {
                    val err = onSave(
                        TutorPersona(
                            id = initial?.id ?: "",
                            name = name,
                            roleDescription = role,
                            teachingStyle = style,
                            isCustom = true,
                            bigFive = profile,
                            behavioralSpecification = behavioralSpec
                        )
                    )
                    if (err != null) {
                        errorMessage = err
                    } else {
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("save_persona_button")
            ) {
                Text("Save Persona", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RecurringErrorsPanel(
    errors: List<RecurringError>,
    onPracticeError: (RecurringError) -> Unit,
    onResolveError: (RecurringError) -> Unit,
    onClearAllErrors: () -> Unit
) {
    var filterLanguage by remember { mutableStateOf<CoachLanguage?>(null) }
    var filterCategory by remember { mutableStateOf<ErrorDiagnosisCategory?>(null) }
    var pendingClearAll by remember { mutableStateOf(false) }
    val categoryCounts = remember(errors) { ErrorPatternAnalyzer.countByCategory(errors) }
    val filtered = remember(errors, filterLanguage, filterCategory) {
        errors.filter { err ->
            (filterLanguage == null || err.language == filterLanguage) &&
                (filterCategory == null || ErrorPatternAnalyzer.classifyCategory(err) == filterCategory)
        }.sortedByDescending { it.occurrences }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Recurring Error Tracker",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (errors.isNotEmpty()) {
                TextButton(
                    onClick = { pendingClearAll = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("clear_all_errors_btn")
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Clear all", fontSize = 12.sp)
                }
            }
        }
        Text(
            "Corrections from your AI Tutor sessions automatically group here so you can fix repeat slips faster.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (pendingClearAll) {
            AlertDialog(
                onDismissRequest = { pendingClearAll = false },
                title = { Text("Clear recurring patterns?") },
                text = { Text("This clears all tracked language patterns independently. Your personas, teaching experience, and chat history stay intact.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pendingClearAll = false
                            onClearAllErrors()
                        }
                    ) { Text("Clear patterns") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingClearAll = false }) { Text("Cancel") }
                }
            )
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterLanguage == null,
                onClick = { filterLanguage = null },
                label = { Text("All (${errors.size})") },
                modifier = Modifier.heightIn(min = 48.dp)
            )
            CoachLanguage.entries.forEach { lang ->
                val count = errors.count { it.language == lang }
                if (count > 0) {
                    FilterChip(
                        selected = filterLanguage == lang,
                        onClick = { filterLanguage = lang },
                        label = { Text("${lang.label} ($count)") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        ErrorDiagnosisCategoryBar(
            counts = categoryCounts,
            selectedCategory = filterCategory,
            onSelectCategory = { filterCategory = it }
        )

        if (filtered.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = CefrA1, modifier = Modifier.size(36.dp))
                    Text("No recurring errors tracked yet", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Send practice sentences in Chat — any repeated grammar, tone, or vocabulary slip will show up here.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            filtered.forEach { err ->
                val diagnosis = remember(err) { ErrorPatternAnalyzer.diagnose(err) }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                err.pattern,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (diagnosis.isRecurring) CefrC1.copy(alpha = 0.14f) else CefrB1.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    diagnosis.diagnosisLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (diagnosis.isRecurring) CefrC1 else CefrB1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            "${err.language.label} • ${diagnosis.category.label} • ${err.situation.context.label}",
                            fontSize = 11.sp,
                            color = CefrB1,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (err.latestExample.isNotBlank()) {
                            Text(
                                "Latest: \"${err.latestExample}\"",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(err.explanation, fontSize = 12.sp, lineHeight = 17.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onPracticeError(err) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Practice")
                            }
                            TextButton(
                                onClick = { onResolveError(err) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Resolved")
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun LearnerProfileSyncPanel(
    understanding: LearnerUnderstanding,
    knowledgeProfile: LearnerKnowledgeProfile,
    activePersonaExperience: AgentTeachingExperience,
    currentUserEmail: String?,
    syncStatus: TutorSyncStatus,
    onSaveProfile: (LearnerProfile) -> Unit,
    onSyncNow: () -> Unit,
    onAuthError: (String) -> Unit
) {
    val profile = understanding.selfReportedProfile
    val progress = understanding.observedPerformance
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var goal by remember(profile) { mutableStateOf(profile.goal) }
    var level by remember(profile) { mutableStateOf(profile.currentLevel) }
    var prefsText by remember(profile) { mutableStateOf(profile.learningPreferences) }
    var avoid by remember(profile) { mutableStateOf(profile.avoid) }
    var supportLang by remember(profile) { mutableStateOf(profile.supportLanguage) }
    var experience by remember(profile) { mutableStateOf(profile.individualExperience) }
    var selfBelief by remember(profile) { mutableStateOf(profile.selfBelief) }
    var speakingBehavior by remember(profile) { mutableStateOf(profile.speakingBehavior) }
    var motivation by remember(profile) { mutableStateOf(profile.motivation) }

    LaunchedEffect(Unit) {
        LearnerIntelligenceEngine.init(context)
        CommunicationRepository.init(context)
        CommunicationAcademyRepository.init(context)
        VocabularyRepository.init(context)
        FlashcardSrsRepository.init(context)
    }

    val commSummary by CommunicationRepository.summary.collectAsState()
    val commProgress by CommunicationRepository.progressMap.collectAsState()
    val loopSnap by CommunicationAcademyRepository.loopSnapshot.collectAsState()
    val savedVocab by VocabularyRepository.savedEntries.collectAsState()
    val srsMap by FlashcardSrsRepository.progressMap.collectAsState()
    val intelEvents by LearnerIntelligenceEngine.recentEvents.collectAsState()

    val dueCount = remember(savedVocab, srsMap) {
        val nowMs = System.currentTimeMillis()
        maxOf(
            savedVocab.count { entry ->
                val p = srsMap[entry.id]
                p == null || p.nextReviewEpochMs <= nowMs
            },
            srsMap.values.count { it.nextReviewEpochMs <= nowMs }
        )
    }
    val unifiedProfile = remember(commSummary, loopSnap, dueCount, commProgress, intelEvents) {
        LearnerIntelligenceEngine.buildUnifiedProfile(
            commSummary = commSummary,
            loopSnapshot = loopSnap,
            dueVocabCount = dueCount,
            progressMap = commProgress
        )
    }
    val toneCounts = remember(intelEvents) {
        LearnerIntelligenceEngine.summarizeTranslationTones(intelEvents)
    }
    val weeklyIndEvents = remember(intelEvents) {
        LearnerIntelligenceEngine.countRecentIndependentPracticeEvents(intelEvents)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        UnifiedIntelligenceSummaryCard(
            profile = unifiedProfile,
            toneCounts = toneCounts,
            weeklyIndependentEvents = weeklyIndEvents
        )

        PersonalLearningPlanCard(
            recurringErrorCount = understanding.observedRecurringErrors.count { it.occurrences >= 2 },
            guidedTurnCount = unifiedProfile.totalGuidedTurns
        )

        MemoryBoundariesCard()

        SkillEvidenceTimelineCard(profile = unifiedProfile)

        var showPrivacyCenter by remember { mutableStateOf(false) }
        val feedbackRecords by LearningOutcomeTracker.feedbackRecords.collectAsState()

        PrivacyAndTransparencyCard(
            cloudSyncSignedIn = currentUserEmail != null,
            onOpenPrivacyCenter = { showPrivacyCenter = true }
        )

        if (showPrivacyCenter) {
            PrivacyCenterSheet(
                cloudSyncSignedIn = currentUserEmail != null,
                pendingEventCount = OfflineLearningEventQueue.pendingCount(),
                feedbackRecordCount = feedbackRecords.size,
                onClearLocalMetadata = {
                    val pendingCleared = OfflineLearningEventQueue.clearPending()
                    val feedbackCleared = LearningOutcomeTracker.clearLocalMetadata()
                    pendingCleared + feedbackCleared
                },
                onResetOnboardingPreferences = {
                    LearnerOnboardingStore.init(context)
                    LearnerOnboardingStore.clearPreferences()
                },
                onDeleteCloudData = { CloudAccountDeletionHelper.deleteSignedInOwnerCloudData() },
                onExportMetadata = {
                    LearnerOnboardingStore.init(context)
                    LearnerMetadataExporter.buildSafeExportJson(
                        onboardingPrefs = LearnerOnboardingStore.preferences.value,
                        completedFunnelStages = LearningOutcomeTracker.completedFunnelStages.value,
                        pendingEvents = OfflineLearningEventQueue.snapshotPending(),
                        feedbackRecords = LearningOutcomeTracker.feedbackRecords.value,
                        weeklyIndependentDemonstrations = weeklyIndEvents
                    )
                },
                onDismiss = { showPrivacyCenter = false }
            )
        }

        // Optional Google Sign-In Cloud Sync card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
            border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CloudSync, contentDescription = null, tint = TealPrimary)
                    Column {
                        Text("Optional Cloud Sync", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (currentUserEmail != null) "Signed in as $currentUserEmail"
                            else "Saved locally now. Sign in with Google to back up across devices.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                when (syncStatus) {
                    TutorSyncStatus.Idle -> Unit
                    TutorSyncStatus.Syncing -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text("Syncing with Firestore...", fontSize = 12.sp)
                    }
                    is TutorSyncStatus.Synced -> Text(
                        syncStatus.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CefrA1
                    )
                    is TutorSyncStatus.Error -> Text(
                        syncStatus.message,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (currentUserEmail == null) {
                    GoogleSignInActionButton(
                        label = "Sign in with Google to Sync",
                        onAuthSuccess = onSyncNow,
                        onAuthError = onAuthError,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSyncNow,
                            enabled = syncStatus != TutorSyncStatus.Syncing,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("sync_now_button")
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sync Now")
                        }
                        OutlinedButton(
                            onClick = { signOutFromGoogle(credentialManager, scope) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Sign Out")
                        }
                    }
                }

                HorizontalDivider(color = TealPrimary.copy(alpha = 0.2f))
                Text(
                    text = "Gemini Consent & Boundaries: When live Gemini coaching is enabled, your chat messages, profile notes, and optional task-pressure, coping, and avoidance settings are sent to Gemini to personalize language practice. These signals guide coaching only and are never used to diagnose stress, health, anxiety, or personality disorders.",
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("gemini_consent_notice")
                )
            }
        }

        // Evidence-tagged Learner Knowledge Summary card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, CefrB2.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("learner_knowledge_summary_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.FactCheck, contentDescription = null, tint = CefrB2, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Learner Knowledge Summary", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Every coaching signal is labeled by its evidence source.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                KnowledgeEvidenceRow(
                    label = "Self-Belief",
                    value = knowledgeProfile.selfBelief.ifBlank { "Not shared yet" },
                    source = EvidenceSource.SELF_REPORTED
                )
                KnowledgeEvidenceRow(
                    label = "Speaking Behavior",
                    value = knowledgeProfile.speakingBehavior.ifBlank { "Not shared yet" },
                    source = EvidenceSource.SELF_REPORTED
                )
                KnowledgeEvidenceRow(
                    label = "Motivation",
                    value = knowledgeProfile.motivation.ifBlank { "Not shared yet" },
                    source = EvidenceSource.SELF_REPORTED
                )
                KnowledgeEvidenceRow(
                    label = "Learning Preference",
                    value = knowledgeProfile.learningPreference.ifBlank { "Not shared yet" },
                    source = EvidenceSource.SELF_REPORTED
                )
                KnowledgeEvidenceRow(
                    label = "Personal Experience",
                    value = understanding.learnerSharedExperience.ifBlank { "Not shared yet" },
                    source = EvidenceSource.SHARED_EXPERIENCE
                )
                KnowledgeEvidenceRow(
                    label = "Observed Pattern",
                    value = knowledgeProfile.observedPattern,
                    source = EvidenceSource.OBSERVED_BEHAVIOR
                )
                val activeTotalRatings = activePersonaExperience.usefulFeedback + activePersonaExperience.lessUsefulFeedback
                val effectivenessSummary = if (activePersonaExperience.sessions > 0 || activeTotalRatings > 0) {
                    val pct = if (activeTotalRatings > 0) "${(activePersonaExperience.usefulnessRate * 100).toInt()}% useful" else "no ratings yet"
                    "${activePersonaExperience.sessions} session(s) • $pct ($activeTotalRatings ratings)"
                } else {
                    "No feedback recorded for active persona yet"
                }
                KnowledgeEvidenceRow(
                    label = "Active Coach Effectiveness",
                    value = effectivenessSummary,
                    source = EvidenceSource.TEACHING_EFFECTIVENESS
                )
            }
        }

        // Observed Evidence card (separated from self-reported learner profile)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, CefrB1.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("observed_evidence_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Insights, contentDescription = null, tint = CefrB1, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Observed Evidence", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Observed task evidence — not a fixed learner trait.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip("Streak", "${progress.streakDays}d", Modifier.weight(1f))
                    MetricChip("Practice", "${progress.practiceActions}", Modifier.weight(1f))
                    MetricChip("Reviews", "${progress.flashcardReviews}", Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip("Mastered", "${progress.masteredWords}", Modifier.weight(1f))
                    MetricChip("Matches", "${progress.goalMatches}", Modifier.weight(1f))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                Text(
                    "Observed Recurring Patterns",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (understanding.observedRecurringErrors.isEmpty()) {
                    Text(
                        "No repeated language slips recorded yet. As you practice, task-specific patterns will appear here.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    understanding.observedRecurringErrors
                        .sortedByDescending { it.occurrences }
                        .take(4)
                        .forEach { err ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(err.pattern, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${err.language.label} • ${err.skill.label}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = CefrC1.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            "${err.occurrences}x",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CefrC1,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                }
            }
        }

        // Self-Reported Profile form (separated from observed evidence)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("self_reported_profile_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.PersonOutline, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Self-Reported Profile", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "What you told your tutor — edit anytime.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                OutlinedTextField(
                    value = goal,
                    onValueChange = { goal = it },
                    label = { Text("Learning Goal") },
                    placeholder = { Text("e.g., Study abroad in Japan / Job interviews") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = level,
                    onValueChange = { level = it },
                    label = { Text("Current Level") },
                    placeholder = { Text("e.g., Beginner, A2, JLPT N5") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = prefsText,
                    onValueChange = { prefsText = it },
                    label = { Text("Learning Preferences") },
                    placeholder = { Text("e.g., Short roleplays, phonetic hints") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = avoid,
                    onValueChange = { avoid = it },
                    label = { Text("Topics / Styles to Avoid") },
                    placeholder = { Text("e.g., Heavy grammar jargon") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = supportLang,
                    onValueChange = { supportLang = it },
                    label = { Text("Support Language") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = selfBelief,
                    onValueChange = { selfBelief = it.take(400) },
                    label = { Text("Self-Belief") },
                    placeholder = { Text("e.g., I understand reading well but freeze when speaking fast") },
                    minLines = 2,
                    maxLines = 3,
                    supportingText = { Text("${selfBelief.length}/400") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("learner_self_belief_input")
                )
                OutlinedTextField(
                    value = speakingBehavior,
                    onValueChange = { speakingBehavior = it.take(400) },
                    label = { Text("Speaking Behavior") },
                    placeholder = { Text("e.g., Pause often to translate from Bangla before answering") },
                    minLines = 2,
                    maxLines = 3,
                    supportingText = { Text("${speakingBehavior.length}/400") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("learner_speaking_behavior_input")
                )
                OutlinedTextField(
                    value = motivation,
                    onValueChange = { motivation = it.take(400) },
                    label = { Text("Motivation") },
                    placeholder = { Text("e.g., Scholarship interview confidence and daily travel ease") },
                    minLines = 2,
                    maxLines = 3,
                    supportingText = { Text("${motivation.length}/400") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("learner_motivation_input")
                )
                OutlinedTextField(
                    value = experience,
                    onValueChange = { experience = it.take(800) },
                    label = { Text("Personal Experience") },
                    placeholder = { Text("e.g., What has helped or felt stressful in past classes, interviews, or travel") },
                    minLines = 2,
                    maxLines = 4,
                    supportingText = { Text("${experience.length}/800") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("learner_experience_input")
                )
                Button(
                    onClick = {
                        onSaveProfile(
                            LearnerProfile(
                                goal = goal,
                                currentLevel = level,
                                learningPreferences = prefsText,
                                avoid = avoid,
                                supportLanguage = supportLang,
                                individualExperience = experience,
                                selfBelief = selfBelief,
                                speakingBehavior = speakingBehavior,
                                motivation = motivation
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("save_learner_profile_btn")
                ) {
                    Text("Save Profile", fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun KnowledgeEvidenceRow(
    label: String,
    value: String,
    source: EvidenceSource
) {
    val sourceColor = when (source) {
        EvidenceSource.SELF_REPORTED -> CefrB1
        EvidenceSource.SHARED_EXPERIENCE -> TealPrimary
        EvidenceSource.OBSERVED_BEHAVIOR -> CefrC1
        EvidenceSource.TEACHING_EFFECTIVENESS -> CefrB2
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = sourceColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = source.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = sourceColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = value,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MetricChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TealDark)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
