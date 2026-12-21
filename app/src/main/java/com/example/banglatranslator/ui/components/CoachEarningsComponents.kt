package com.example.banglatranslator.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.CoachApplicationRecord
import com.example.banglatranslator.data.CoachEarningsConfig
import com.example.banglatranslator.data.CoachEarningsEstimate
import com.example.banglatranslator.data.CoachEarningsRepository
import com.example.banglatranslator.data.MultiLanguageCoachingRepository
import com.example.banglatranslator.model.CurrencyRegion
import com.example.banglatranslator.model.TactileCueProfile
import com.example.banglatranslator.ui.theme.TealAccent
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

private val StreamColorOneOnOne = Color(0xFF0F766E)
private val StreamColorGroup = Color(0xFFD97706)
private val StreamColorReviews = Color(0xFF1565C0)
private val StreamColorReferral = Color(0xFF2E7D32)

private fun copyEarningsText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Coach Earnings Estimate", text))
    Toast.makeText(context, "Earnings plan copied to clipboard", Toast.LENGTH_SHORT).show()
}

@Composable
fun CoachEarningOpportunityCard(
    languageId: String,
    region: CurrencyRegion,
    config: CoachEarningsConfig,
    existingApplication: CoachApplicationRecord?,
    onUpdateConfig: ((CoachEarningsConfig) -> CoachEarningsConfig) -> Unit,
    onOpenApplySheet: () -> Unit,
    onCancelApplication: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tactile = rememberTactileFeedbackController()
    var showEstimator by remember { mutableStateOf(true) }

    val track = remember(languageId) { MultiLanguageCoachingRepository.getTrack(languageId) }
    val estimate: CoachEarningsEstimate = remember(languageId, region, config) {
        CoachEarningsRepository.estimateMonthly(languageId, region, config)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("coach_earning_opportunity_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.25.dp, TealPrimary.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Gradient Earnings Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(TealDark, TealPrimary, TealAccent)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "COACH EARNING OPPORTUNITY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFD54F)
                        ) {
                            Text(
                                text = "85% Net Share",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Teach ${track.flag} ${track.name} & Earn Flexibly",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.2f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Estimated Net Monthly",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "${estimate.money(estimate.totalNetMonthly)} / mo",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Hourly base",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${estimate.money(estimate.effectiveHourlyRate)}/hr",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD54F)
                                )
                            }
                        }
                    }

                    // Stacked income-mix bar
                    if (estimate.totalNetMonthly > 0.0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            val w1 = estimate.netShareFraction(estimate.netOneOnOneMonthly)
                            val w2 = estimate.netShareFraction(estimate.netGroupMonthly)
                            val w3 = estimate.netShareFraction(estimate.netReviewsMonthly)
                            val w4 = estimate.netShareFraction(estimate.referralBonusMonthly)
                            if (w1 > 0f) Box(Modifier.fillMaxHeight().weight(w1).background(Color(0xFFA7F3D0)))
                            if (w2 > 0f) Box(Modifier.fillMaxHeight().weight(w2).background(Color(0xFFFFD54F)))
                            if (w3 > 0f) Box(Modifier.fillMaxHeight().weight(w3).background(Color(0xFF93C5FD)))
                            if (w4 > 0f) Box(Modifier.fillMaxHeight().weight(w4).background(Color(0xFF86EFAC)))
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 4 Earning Streams Breakdown
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "4 Ways Coaches Earn",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    EarningStreamRow(
                        dotColor = StreamColorOneOnOne,
                        title = "1:1 Private Sessions (${config.oneOnOneHoursPerWeek} hrs/wk)",
                        amount = "${estimate.money(estimate.netOneOnOneMonthly)}/mo"
                    )
                    EarningStreamRow(
                        dotColor = StreamColorGroup,
                        title = "Group Speaking Circles (${config.groupCirclesPerWeek}/wk)",
                        amount = "${estimate.money(estimate.netGroupMonthly)}/mo"
                    )
                    EarningStreamRow(
                        dotColor = StreamColorReviews,
                        title = "Async Feedback Reviews (${config.feedbackReviewsPerWeek}/wk)",
                        amount = "${estimate.money(estimate.netReviewsMonthly)}/mo"
                    )
                    EarningStreamRow(
                        dotColor = StreamColorReferral,
                        title = "Learner Referrals (${config.referredLearners} active)",
                        amount = "${estimate.money(estimate.referralBonusMonthly)}/mo"
                    )
                }

                // Toggle Estimator Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .clickable {
                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                            showEstimator = !showEstimator
                        }
                        .padding(horizontal = 12.dp)
                        .testTag("toggle_coach_estimator_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (showEstimator) "Hide Earnings Calculator" else "Adjust Hours, Rate & Streams",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark
                    )
                    Icon(
                        imageVector = if (showEstimator) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = TealDark
                    )
                }

                AnimatedVisibility(visible = showEstimator) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val stepAmount = if (region == CurrencyRegion.BANGLADESH) 50 else 2
                        EarningStepperRow(
                            label = "Hourly Rate",
                            valueText = "${estimate.money(estimate.effectiveHourlyRate)}/hr",
                            testTagPrefix = "coach_rate",
                            onMinus = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                val base = estimate.effectiveHourlyRate.toInt()
                                onUpdateConfig { cfg ->
                                    if (region == CurrencyRegion.BANGLADESH) cfg.copy(customHourlyBdt = base - stepAmount)
                                    else cfg.copy(customHourlyUsd = base - stepAmount)
                                }
                            },
                            onPlus = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                val base = estimate.effectiveHourlyRate.toInt()
                                onUpdateConfig { cfg ->
                                    if (region == CurrencyRegion.BANGLADESH) cfg.copy(customHourlyBdt = base + stepAmount)
                                    else cfg.copy(customHourlyUsd = base + stepAmount)
                                }
                            }
                        )
                        EarningStepperRow(
                            label = "1:1 Hours / Week",
                            valueText = "${config.oneOnOneHoursPerWeek} hrs",
                            testTagPrefix = "coach_hours",
                            onMinus = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                onUpdateConfig { it.copy(oneOnOneHoursPerWeek = it.oneOnOneHoursPerWeek - 1) }
                            },
                            onPlus = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                onUpdateConfig { it.copy(oneOnOneHoursPerWeek = it.oneOnOneHoursPerWeek + 1) }
                            }
                        )
                        EarningStepperRow(
                            label = "Group Circles / Week",
                            valueText = "${config.groupCirclesPerWeek} sessions",
                            testTagPrefix = "coach_groups",
                            onMinus = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                onUpdateConfig { it.copy(groupCirclesPerWeek = it.groupCirclesPerWeek - 1) }
                            },
                            onPlus = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                onUpdateConfig { it.copy(groupCirclesPerWeek = it.groupCirclesPerWeek + 1) }
                            }
                        )
                        EarningStepperRow(
                            label = "Feedback Reviews / Week",
                            valueText = "${config.feedbackReviewsPerWeek} reviews",
                            testTagPrefix = "coach_reviews",
                            onMinus = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                onUpdateConfig { it.copy(feedbackReviewsPerWeek = it.feedbackReviewsPerWeek - 2) }
                            },
                            onPlus = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                onUpdateConfig { it.copy(feedbackReviewsPerWeek = it.feedbackReviewsPerWeek + 2) }
                            }
                        )
                        EarningStepperRow(
                            label = "Referred Active Learners",
                            valueText = "${config.referredLearners} learners",
                            testTagPrefix = "coach_referrals",
                            onMinus = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                onUpdateConfig { it.copy(referredLearners = it.referredLearners - 2) }
                            },
                            onPlus = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                onUpdateConfig { it.copy(referredLearners = it.referredLearners + 2) }
                            }
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "15% Platform Service Fee",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "−${estimate.money(estimate.platformFeeMonthly)}/mo",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Saved Coach Application Summary OR CTA Buttons
                if (existingApplication != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE8F5E9),
                        border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "COACH APPLICATION SAVED ON DEVICE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32),
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = "${existingApplication.fullName} · ${existingApplication.languageName} (${existingApplication.availability})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Streams: ${existingApplication.selectedStreams.joinToString(", ")}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${existingApplication.savedAtLabel} · No external application submitted yet.",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                        onOpenApplySheet()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("edit_coach_application_button")
                                ) {
                                    Text("Edit", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                                        onCancelApplication()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("cancel_coach_application_button")
                                ) {
                                    Text(
                                        "Cancel",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                            copyEarningsText(context, estimate.toShareablePlan())
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TealPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("copy_coach_earnings_plan_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Plan", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                            onOpenApplySheet()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("apply_to_teach_button")
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (existingApplication != null) "Update" else "Apply to Teach",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "Earnings estimate assumes 4 weeks/month and varies by completed sessions, region, and learner demand.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EarningStreamRow(
    dotColor: Color,
    title: String,
    amount: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = title,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = amount,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TealDark
        )
    }
}

@Composable
private fun EarningStepperRow(
    label: String,
    valueText: String,
    testTagPrefix: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedIconButton(
                onClick = onMinus,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .testTag("${testTagPrefix}_minus_btn")
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease $label")
            }
            Text(
                text = valueText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TealDark,
                modifier = Modifier.widthIn(min = 76.dp)
            )
            OutlinedIconButton(
                onClick = onPlus,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .testTag("${testTagPrefix}_plus_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase $label")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CoachApplicationBottomSheet(
    existing: CoachApplicationRecord?,
    defaultLanguageName: String,
    defaultHourlyText: String,
    onSave: (
        fullName: String,
        languageName: String,
        streams: Set<String>,
        availability: String,
        expectedHourlyText: String,
        experience: String,
        contactInfo: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val tactile = rememberTactileFeedbackController()
    var fullName by remember(existing) { mutableStateOf(existing?.fullName ?: "") }
    var selectedLang by remember(existing, defaultLanguageName) {
        mutableStateOf(existing?.languageName ?: defaultLanguageName)
    }
    var selectedStreams by remember(existing) {
        mutableStateOf(existing?.selectedStreams ?: setOf(CoachEarningsRepository.streamLabels.first()))
    }
    var availability by remember(existing) {
        mutableStateOf(existing?.availability ?: CoachEarningsRepository.availabilityOptions.first())
    }
    var expectedHourly by remember(existing, defaultHourlyText) {
        mutableStateOf(existing?.expectedHourlyText?.ifBlank { defaultHourlyText } ?: defaultHourlyText)
    }
    var experience by remember(existing) { mutableStateOf(existing?.experienceSummary ?: "") }
    var contact by remember(existing) { mutableStateOf(existing?.contactInfo ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("coach_application_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BECOME A LANGUAGE COACH",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = if (existing != null) "Update Coach Application" else "Apply to Teach on Bhasha AI",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_coach_app_sheet_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close coach application sheet")
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    errorMsg = null
                },
                label = { Text("Full Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("coach_app_name_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Primary Teaching Language", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MultiLanguageCoachingRepository.languageTracks.forEach { track ->
                        FilterChip(
                            selected = selectedLang == track.name,
                            onClick = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                selectedLang = track.name
                            },
                            label = { Text("${track.flag} ${track.name}", fontSize = 12.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Earning Streams Interested In", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoachEarningsRepository.streamLabels.forEach { stream ->
                        val isSelected = selectedStreams.contains(stream)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                val next = selectedStreams.toMutableSet()
                                if (isSelected && next.size > 1) next.remove(stream) else next.add(stream)
                                selectedStreams = next
                            },
                            label = { Text(stream, fontSize = 11.5.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Weekly Availability", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoachEarningsRepository.availabilityOptions.forEach { option ->
                        FilterChip(
                            selected = availability == option,
                            onClick = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                availability = option
                            },
                            label = { Text(option, fontSize = 12.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = expectedHourly,
                onValueChange = { expectedHourly = it },
                label = { Text("Expected Hourly Rate") },
                placeholder = { Text("e.g., ৳550/hr or \$14/hr") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("coach_app_hourly_input")
            )

            OutlinedTextField(
                value = experience,
                onValueChange = { if (it.length <= 240) experience = it },
                label = { Text("Teaching Experience / Credentials") },
                placeholder = { Text("e.g., 3 years JLPT N3 tutoring, bilingual fluency") },
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("coach_app_experience_input")
            )

            OutlinedTextField(
                value = contact,
                onValueChange = {
                    contact = it
                    errorMsg = null
                },
                label = { Text("Email or WhatsApp Contact") },
                placeholder = { Text("coach@example.com or +8801...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("coach_app_contact_input")
            )

            errorMsg?.let { msg ->
                Text(
                    text = msg,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "Saved locally on this device so you can edit or cancel anytime (no external submission sent yet).",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = {
                    when {
                        fullName.trim().length < 2 -> {
                            errorMsg = "Please enter your full name."
                            tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                        }
                        contact.trim().length < 5 -> {
                            errorMsg = "Please enter a valid email or WhatsApp contact."
                            tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                        }
                        else -> {
                            tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                            onSave(fullName, selectedLang, selectedStreams, availability, expectedHourly, experience, contact)
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("save_coach_application_button")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (existing != null) "Update Saved Application" else "Save Coach Application",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
