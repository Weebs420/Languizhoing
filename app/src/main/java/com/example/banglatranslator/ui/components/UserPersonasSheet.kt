package com.example.banglatranslator.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.UserPersonaRepository
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.UserPersona
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserPersonasBottomSheet(
    personas: List<UserPersona>,
    onDismiss: () -> Unit,
    onCreatePersona: (UserPersona) -> Unit,
    onDeleteCustomPersona: (String) -> Unit,
    onTryPersonaScenario: (UserPersona) -> Unit
) {
    var selectedPersonaId by remember(personas) {
        mutableStateOf(
            personas.firstOrNull()?.id ?: ""
        )
    }
    var isCreating by remember { mutableStateOf(false) }

    val selectedPersona = remember(personas, selectedPersonaId) {
        personas.firstOrNull { it.id == selectedPersonaId } ?: personas.firstOrNull()
    }

    if (isCreating) {
        BackHandler { isCreating = false }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("user_personas_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
                            text = if (isCreating) "PERSONA BUILDER" else "USER PERSONAS (${personas.size})",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (isCreating) "Create New User Persona" else "Target Audience Profiles",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isCreating) {
                                "Define Info, Details, and Research Insights for a user group."
                            } else {
                                "Info, empathy Details & research Insights shaping this app."
                            },
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { isCreating = !isCreating }
                                .testTag("create_persona_toggle_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCreating) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.PersonAdd,
                                    contentDescription = if (isCreating) "Back to personas" else "Create user persona",
                                    tint = TealDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isCreating) "Back" else "Create",
                                    color = TealDark,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_user_personas_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close user personas",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            if (isCreating) {
                CreateUserPersonaForm(
                    onCancel = { isCreating = false },
                    onSave = { newPersona ->
                        onCreatePersona(newPersona)
                        selectedPersonaId = newPersona.id
                        isCreating = false
                    }
                )
            } else {
                // Horizontal Selector Strip for all Personas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    personas.forEach { persona ->
                        val isSelected = persona.id == selectedPersona?.id
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) TealPrimary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedPersonaId = persona.id }
                                .testTag("persona_chip_${persona.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(
                                        id = UserPersonaRepository.resolveAvatarRes(persona.avatarKey)
                                    ),
                                    contentDescription = "${persona.name} portrait",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) TealPrimary else Color.White,
                                            shape = CircleShape
                                        )
                                )
                                Column {
                                    Text(
                                        text = persona.name.substringBefore(" "),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) TealDark else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Age ${persona.age}",
                                        fontSize = 11.sp,
                                        color = if (isSelected) TealDark.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Active Persona Card
                if (selectedPersona != null) {
                    AnimatedContent(
                        targetState = selectedPersona,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "persona_detail_transition"
                    ) { persona ->
                        UserPersonaDetailContent(
                            persona = persona,
                            onTryScenario = {
                                onTryPersonaScenario(persona)
                                onDismiss()
                            },
                            onDeleteCustom = if (persona.isCustom) {
                                {
                                    onDeleteCustomPersona(persona.id)
                                    selectedPersonaId = personas.firstOrNull { it.id != persona.id }?.id ?: ""
                                }
                            } else null
                        )
                    }

                    // Bottom thumb-zone actions for easy one-handed sheet control
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { isCreating = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("bottom_create_persona_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Persona", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("bottom_close_personas_btn")
                        ) {
                            Text("Close", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserPersonaDetailContent(
    persona: UserPersona,
    onTryScenario: () -> Unit,
    onDeleteCustom: (() -> Unit)?
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ==========================================
        // 1. INFO SECTION
        // ==========================================
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("persona_section_info")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PersonaSectionBadge(
                        number = "1",
                        label = "INFO · IDENTITY & AUDIENCE GROUP",
                        icon = Icons.Default.Badge
                    )
                    if (onDeleteCustom != null) {
                        IconButton(
                            onClick = onDeleteCustom,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_custom_persona_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete custom persona",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(
                            id = UserPersonaRepository.resolveAvatarRes(persona.avatarKey)
                        ),
                        contentDescription = "Photo of ${persona.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(2.dp, TealPrimary.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${persona.name}, ${persona.age}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = persona.occupation,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TealPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = persona.location,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = persona.segmentLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Memorable Tagline
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "MEMORABLE TAGLINE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = TealPrimary
                        )
                        Text(
                            text = "“${persona.tagline}”",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 20.sp,
                            color = TealDark
                        )
                    }
                }
            }
        }

        // ==========================================
        // 2. DETAILS SECTION (Bio, Behavior, Frustrations, Goals, Tasks)
        // ==========================================
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("persona_section_details")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PersonaSectionBadge(
                    number = "2",
                    label = "DETAILS · EMPATHY & PRODUCT FOCUS",
                    icon = Icons.Default.Psychology
                )

                // Bio Narrative
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Bio & Context",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = persona.bio,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Behavioral Qualities
                if (persona.behavioralQualities.isNotEmpty()) {
                    PersonaBulletGroup(
                        title = "Behavioral Qualities",
                        items = persona.behavioralQualities,
                        icon = Icons.Default.Timeline,
                        accentColor = TealPrimary,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                }

                // Frustrations
                if (persona.frustrations.isNotEmpty()) {
                    PersonaBulletGroup(
                        title = "Frustrations & Pain Points",
                        items = persona.frustrations,
                        icon = Icons.Default.WarningAmber,
                        accentColor = Color(0xFFB45309),
                        containerColor = Color(0xFFFEF3C7).copy(alpha = 0.55f)
                    )
                }

                // Goals & Motivations
                if (persona.goalsAndMotivations.isNotEmpty()) {
                    PersonaBulletGroup(
                        title = "Goals & Motivations",
                        items = persona.goalsAndMotivations,
                        icon = Icons.Default.Flag,
                        accentColor = TealDark,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    )
                }

                // Key Tasks Using This Product
                if (persona.productTasks.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Key Tasks in This App",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        persona.productTasks.forEachIndexed { idx, task ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = TealPrimary,
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${idx + 1}",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = task,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Live Scenario Launcher CTA
                if (persona.samplePhrase.isNotBlank()) {
                    Button(
                        onClick = onTryScenario,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("try_persona_scenario_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Try ${persona.name.substringBefore(" ")}'s Scenario in Translator",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // ==========================================
        // 3. INSIGHTS SECTION (Attitude, Mindset & Research Quotes)
        // ==========================================
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            ),
            border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.3f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("persona_section_insights")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PersonaSectionBadge(
                    number = "3",
                    label = "INSIGHTS · ATTITUDE, MINDSET & RESEARCH QUOTES",
                    icon = Icons.Default.FormatQuote
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Attitude & Mindset",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = persona.attitudeMindset,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (persona.researchQuotes.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Direct Quotes from User Research",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealDark
                        )
                        persona.researchQuotes.forEach { quote ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .fillMaxHeight()
                                            .background(TealPrimary)
                                    )
                                    Text(
                                        text = quote,
                                        fontSize = 12.sp,
                                        fontStyle = FontStyle.Italic,
                                        lineHeight = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonaSectionBadge(
    number: String,
    label: String,
    icon: ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(TealPrimary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TealPrimary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            color = TealDark
        )
    }
}

@Composable
private fun PersonaBulletGroup(
    title: String,
    items: List<String>,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }
            items.forEach { item ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        fontSize = 13.sp
                    )
                    Text(
                        text = item,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateUserPersonaForm(
    onCancel: () -> Unit,
    onSave: (UserPersona) -> Unit
) {
    var selectedAvatarKey by remember { mutableStateOf("tariq") }
    var name by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("27") }
    var occupation by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Dhaka, Bangladesh") }
    var segmentLabel by remember { mutableStateOf("") }
    var tagline by remember { mutableStateOf("") }

    var bio by remember { mutableStateOf("") }
    var behaviorsText by remember { mutableStateOf("") }
    var frustrationsText by remember { mutableStateOf("") }
    var goalsText by remember { mutableStateOf("") }
    var tasksText by remember { mutableStateOf("") }

    var attitudeMindset by remember { mutableStateOf("") }
    var researchQuote by remember { mutableStateOf("") }
    var samplePhrase by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    fun splitLinesOrBullets(raw: String): List<String> =
        raw.lines()
            .map { it.trim().removePrefix("•").removePrefix("-").trim() }
            .filter { it.isNotEmpty() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("create_persona_form"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Template Fill Helper
        OutlinedButton(
            onClick = {
                selectedAvatarKey = "maya"
                name = "Nadia Rahman"
                ageText = "31"
                occupation = "Pediatric Clinic Nurse"
                location = "Toronto, Canada"
                segmentLabel = "Healthcare Communicators"
                tagline = "Patients relax the moment they hear instructions in their own dialect."
                bio = "Nadia sees newly arrived Bengali families at a busy community clinic and needs fast, compassionate explanations of dosage and care steps."
                behaviorsText = "Checks Formal (আপনি) translations before speaking\nUses Listen button to verify pronunciation"
                frustrationsText = "Medical terms translate too literally without warm everyday phrasing\nNeeds instant audio verification between appointments"
                goalsText = "Make elderly patients feel understood and calm\nAvoid mistranslating dosage instructions"
                tasksText = "Translate English care instructions to Formal Bangla\nPlay TTS audio for patients to hear clearly"
                attitudeMindset = "Empathetic, accuracy-driven, and protective of patient trust under time pressure."
                researchQuote = "\"One warm, natural sentence in Bangla builds more trust than a page of clinical English.\""
                samplePhrase = "Please take this medicine after dinner and drink plenty of warm water."
                validationError = null
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("fill_persona_template_btn")
        ) {
            Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Fill Example Persona Template", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        // 1. INFO FIELDS
        PersonaSectionBadge("1", "INFO (PHOTO, TAGLINE, NAME, AGE, OCCUPATION)", Icons.Default.Badge)

        Text(
            text = "Choose Portrait Photo",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UserPersonaRepository.avatarOptions.forEach { (key, label) ->
                val active = selectedAvatarKey == key
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedAvatarKey = key }
                        .padding(vertical = 8.dp)
                ) {
                    Image(
                        painter = painterResource(id = UserPersonaRepository.resolveAvatarRes(key)),
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (active) 3.dp else 1.dp,
                                color = if (active) TealPrimary else MaterialTheme.colorScheme.outlineVariant,
                                shape = CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label.substringBefore(" "),
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        color = if (active) TealDark else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; validationError = null },
                label = { Text("Name *") },
                singleLine = true,
                modifier = Modifier
                    .weight(2f)
                    .testTag("persona_input_name")
            )
            OutlinedTextField(
                value = ageText,
                onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(2) },
                label = { Text("Age") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1f)
                    .testTag("persona_input_age")
            )
        }

        OutlinedTextField(
            value = occupation,
            onValueChange = { occupation = it },
            label = { Text("Occupation *") },
            placeholder = { Text("e.g. Export Merchant, Grad Student") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = segmentLabel,
                onValueChange = { segmentLabel = it },
                label = { Text("Audience Group") },
                placeholder = { Text("e.g. Diaspora Speakers") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = tagline,
            onValueChange = { tagline = it; validationError = null },
            label = { Text("Memorable Tagline *") },
            placeholder = { Text("One-sentence quote capturing who they are") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("persona_input_tagline")
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        // 2. DETAILS FIELDS
        PersonaSectionBadge("2", "DETAILS (BIO, BEHAVIORS, FRUSTRATIONS, GOALS, TASKS)", Icons.Default.Psychology)

        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it; validationError = null },
            label = { Text("Bio Narrative *") },
            placeholder = { Text("Short background story & daily context...") },
            minLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("persona_input_bio")
        )

        OutlinedTextField(
            value = behaviorsText,
            onValueChange = { behaviorsText = it },
            label = { Text("Behavioral Qualities (1 per line)") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = frustrationsText,
            onValueChange = { frustrationsText = it },
            label = { Text("Frustrations (1 per line)") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = goalsText,
            onValueChange = { goalsText = it },
            label = { Text("Goals & Motivations (1 per line)") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = tasksText,
            onValueChange = { tasksText = it },
            label = { Text("Product Tasks (1 per line)") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        // 3. INSIGHTS FIELDS
        PersonaSectionBadge("3", "INSIGHTS (ATTITUDE & RESEARCH QUOTES)", Icons.Default.FormatQuote)

        OutlinedTextField(
            value = attitudeMindset,
            onValueChange = { attitudeMindset = it },
            label = { Text("Attitude & Mindset Framing") },
            placeholder = { Text("How this persona approaches translation tools...") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = researchQuote,
            onValueChange = { researchQuote = it },
            label = { Text("Direct Quote from User Research") },
            placeholder = { Text("\"Exact words from user interviews...\"") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = samplePhrase,
            onValueChange = { samplePhrase = it },
            label = { Text("Optional Test Phrase for Translator") },
            modifier = Modifier.fillMaxWidth()
        )

        if (validationError != null) {
            Text(
                text = validationError!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val trimmedTagline = tagline.trim()
                    val trimmedBio = bio.trim()
                    if (trimmedName.isEmpty() || trimmedTagline.isEmpty() || trimmedBio.isEmpty()) {
                        validationError = "Please enter at least Name, Memorable Tagline, and Bio."
                        return@Button
                    }
                    val formattedQuote = researchQuote.trim().let {
                        if (it.isEmpty()) "“$trimmedTagline”"
                        else if (it.startsWith("\"") || it.startsWith("“")) it
                        else "“$it”"
                    }
                    val created = UserPersona(
                        id = "custom_${System.currentTimeMillis()}",
                        isCustom = true,
                        name = trimmedName,
                        age = ageText.toIntOrNull()?.coerceIn(13, 99) ?: 28,
                        occupation = occupation.trim().ifEmpty { "Target Audience Member" },
                        location = location.trim().ifEmpty { "Global" },
                        tagline = trimmedTagline,
                        segmentLabel = segmentLabel.trim().ifEmpty { "Custom Audience Segment" },
                        avatarKey = selectedAvatarKey,
                        bio = trimmedBio,
                        behavioralQualities = splitLinesOrBullets(behaviorsText).ifEmpty {
                            listOf("Values fast, natural spoken translation with minimal friction.")
                        },
                        frustrations = splitLinesOrBullets(frustrationsText).ifEmpty {
                            listOf("Stiff literal phrasing that misses everyday cultural nuance.")
                        },
                        goalsAndMotivations = splitLinesOrBullets(goalsText).ifEmpty {
                            listOf("Communicate confidently in the right tone register.")
                        },
                        productTasks = splitLinesOrBullets(tasksText).ifEmpty {
                            listOf("Translate everyday messages and review tone & literal notes.")
                        },
                        attitudeMindset = attitudeMindset.trim().ifEmpty {
                            "Outcome-focused user who expects immediate clarity and respectful tone control."
                        },
                        researchQuotes = listOf(formattedQuote),
                        samplePhrase = samplePhrase.trim().ifEmpty { "Hello! Could you help me translate this naturally?" },
                        sampleSourceCode = TargetLanguage.AUTO_DETECT.code,
                        sampleTargetCode = TargetLanguage.BANGLA.code,
                        sampleTone = Tone.NEUTRAL
                    )
                    onSave(created)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier
                    .weight(1.5f)
                    .heightIn(min = 52.dp)
                    .testTag("save_persona_btn")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Persona", fontWeight = FontWeight.Bold)
            }
        }
    }
}
