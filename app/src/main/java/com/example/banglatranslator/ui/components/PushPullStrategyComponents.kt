package com.example.banglatranslator.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.BulkQuoteCalculation
import com.example.banglatranslator.data.PromoOfferState
import com.example.banglatranslator.data.PullChannelStats
import com.example.banglatranslator.data.PushPullStrategyRepository
import com.example.banglatranslator.data.ResellerApplication
import com.example.banglatranslator.model.CurrencyRegion
import com.example.banglatranslator.model.TactileCueProfile
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

private val PushAccent = Color(0xFFD97706)
private val PushBgTint = Color(0xFFFFF8E1)

private fun copyPushPullText(context: Context, label: String, text: String, toast: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, toast, Toast.LENGTH_SHORT).show()
}

// =========================================================================
// PUSH 1: Partner Bulk Discount & Margin Calculator (Pricing Screen)
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartnerBulkCalculatorCard(
    selectedRegion: CurrencyRegion,
    selectedRole: String,
    selectedTierId: String,
    seatCount: Int,
    onSelectRole: (String) -> Unit,
    onSelectTierId: (String) -> Unit,
    onChangeSeats: (Int) -> Unit,
    selectedLanguageId: String = "english",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tactile = rememberTactileFeedbackController()
    var isExpanded by remember { mutableStateOf(false) }

    val quote: BulkQuoteCalculation = remember(selectedRole, selectedTierId, seatCount, selectedRegion, selectedLanguageId) {
        PushPullStrategyRepository.calculateQuote(
            partnerRole = selectedRole,
            tierId = selectedTierId,
            seats = seatCount,
            region = selectedRegion,
            languageId = selectedLanguageId
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("push_partner_calculator_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.25.dp, PushAccent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header / Expand toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                        isExpanded = !isExpanded
                    }
                    .testTag("toggle_push_calculator_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = PushBgTint,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = null,
                                tint = PushAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "PUSH · TEACHERS & RESELLERS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = PushAccent
                        )
                        Text(
                            text = "Partner Bulk Discount Calculator",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Up to 40% wholesale off · $seatCount seats = ${quote.discountPercent}% off",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse bulk calculator" else "Expand bulk calculator",
                    tint = PushAccent
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Partner Type
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Partner Channel", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PushPullStrategyRepository.partnerRoles.forEach { role ->
                                FilterChip(
                                    selected = selectedRole == role,
                                    onClick = {
                                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                        onSelectRole(role)
                                    },
                                    label = { Text(role, fontSize = 11.sp) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    // Plan Tier
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Coaching Tier (Monthly Base)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PushPullStrategyRepository.bulkTierOptions.forEach { tier ->
                                FilterChip(
                                    selected = selectedTierId == tier.tierId,
                                    onClick = {
                                        tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                        onSelectTierId(tier.tierId)
                                    },
                                    label = { Text(tier.tierName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("bulk_tier_${tier.tierId}")
                                )
                            }
                        }
                    }

                    // Seat Steppers + Presets
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Learner Seats", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedIconButton(
                                onClick = {
                                    tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                    onChangeSeats(seatCount - 5)
                                },
                                enabled = seatCount > 5,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .testTag("bulk_seats_minus_btn")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease seats by 5")
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PushBgTint,
                                border = BorderStroke(1.dp, PushAccent.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$seatCount seats  ·  ${quote.discountPercent}% bulk off",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF92400E)
                                    )
                                }
                            }

                            OutlinedIconButton(
                                onClick = {
                                    tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                    onChangeSeats(seatCount + 5)
                                },
                                enabled = seatCount < 250,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .testTag("bulk_seats_plus_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase seats by 5")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PushPullStrategyRepository.seatPresets.forEach { preset ->
                                val isSelected = seatCount == preset
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) PushAccent else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                            onChangeSeats(preset)
                                        }
                                        .testTag("bulk_preset_$preset")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$preset",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Live Financial Breakdown
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PushBgTint.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, PushAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuoteMetricRow("Standard Retail Total", "${quote.retailTotalText()}/mo", false)
                            QuoteMetricRow(
                                "Partner Margin / Savings (${quote.discountPercent}%)",
                                "−${quote.discountAmountText()}/mo",
                                highlight = true,
                                highlightColor = Color(0xFF2E7D32)
                            )
                            HorizontalDivider(color = PushAccent.copy(alpha = 0.25f))
                            QuoteMetricRow(
                                "Wholesale Total (${quote.costPerSeatText()}/seat)",
                                "${quote.partnerTotalText()}/mo",
                                highlight = true,
                                highlightColor = Color(0xFF92400E)
                            )
                            QuoteMetricRow(
                                "Bonus Free Educator Seats",
                                "${quote.freeEducatorSeats} seat${if (quote.freeEducatorSeats == 1) "" else "s"}",
                                false
                            )
                        }
                    }

                    Text(
                        text = "Bulk tiers: 5–14 (15%) · 15–29 (25%) · 30–49 (35%) · 50+ (40%). Prices match your selected region above.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = {
                            tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                            copyPushPullText(
                                context = context,
                                label = "Bhasha AI Partner Quote",
                                text = quote.formattedQuoteMessage(),
                                toast = "Wholesale quote copied to clipboard"
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PushAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("copy_bulk_quote_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Copy Partner Quote", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuoteMetricRow(
    label: String,
    value: String,
    highlight: Boolean,
    highlightColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = if (highlight) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = if (highlight) 14.sp else 12.sp,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
            color = highlightColor
        )
    }
}

// =========================================================================
// PUSH 2: Reseller Incentive Application Card + Sheet (Coaching Screen)
// =========================================================================

@Composable
fun ResellerIncentiveCard(
    application: ResellerApplication?,
    onOpenSheet: () -> Unit,
    onCancelApplication: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tactile = rememberTactileFeedbackController()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("reseller_incentive_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.25.dp,
            if (application != null) Color(0xFF2E7D32).copy(alpha = 0.5f) else PushAccent.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (application != null) Color(0xFFE8F5E9) else PushBgTint,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (application != null) Icons.Default.Verified else Icons.Default.School,
                            contentDescription = null,
                            tint = if (application != null) Color(0xFF2E7D32) else PushAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (application != null) "RESELLER APPLICATION SAVED" else "PUSH · PARTNER INCENTIVES",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = if (application != null) Color(0xFF2E7D32) else PushAccent
                    )
                    Text(
                        text = if (application != null) application.organizationName else "Teacher & Campus Reseller Program",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (application == null) {
                Text(
                    text = "Run a coaching batch or campus club? Apply for wholesale discounts, per-seat commissions, or free educator seats. Saved locally on this device.",
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                        onOpenSheet()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PushAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_reseller_application_button")
                ) {
                    Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Apply for Partner Incentives", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        QuoteMetricRow("Role", application.partnerRole, false)
                        QuoteMetricRow("Est. Seats", "${application.estimatedSeats} learners", false)
                        QuoteMetricRow("Incentive", application.incentiveType, false)
                        QuoteMetricRow("Contact", application.contactInfo, false)
                        if (application.note.isNotBlank()) {
                            QuoteMetricRow("Note", application.note, false)
                        }
                    }
                }
                Text(
                    text = "${application.savedAtLabel} on this device · No external submission sent yet.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                            onOpenSheet()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TealPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("edit_reseller_application_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                            onCancelApplication()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cancel_reseller_application_button")
                    ) {
                        Icon(
                            Icons.Default.Cancel,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Cancel",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ResellerApplicationBottomSheet(
    existing: ResellerApplication?,
    onSave: (role: String, org: String, seats: Int, incentive: String, contact: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val tactile = rememberTactileFeedbackController()
    var role by remember(existing) { mutableStateOf(existing?.partnerRole ?: PushPullStrategyRepository.partnerRoles.first()) }
    var orgName by remember(existing) { mutableStateOf(existing?.organizationName ?: "") }
    var seatsText by remember(existing) { mutableStateOf((existing?.estimatedSeats ?: 25).toString()) }
    var incentive by remember(existing) { mutableStateOf(existing?.incentiveType ?: PushPullStrategyRepository.incentiveOptions.first()) }
    var contact by remember(existing) { mutableStateOf(existing?.contactInfo ?: "") }
    var note by remember(existing) { mutableStateOf(existing?.note ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("reseller_application_sheet")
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
                        text = "PUSH · PARTNER PROGRAM",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PushAccent,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = if (existing != null) "Update Reseller Request" else "Apply for Partner Incentives",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_reseller_sheet_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close reseller application sheet")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Partner Role", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PushPullStrategyRepository.partnerRoles.forEach { option ->
                        FilterChip(
                            selected = role == option,
                            onClick = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                role = option
                            },
                            label = { Text(option, fontSize = 12.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = orgName,
                onValueChange = {
                    orgName = it
                    errorMsg = null
                },
                label = { Text("Organization, Coaching Center, or Campus") },
                placeholder = { Text("e.g., Dhanmondi Spoken Hub") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reseller_org_input")
            )

            OutlinedTextField(
                value = seatsText,
                onValueChange = { input ->
                    seatsText = input.filter { it.isDigit() }.take(4)
                    errorMsg = null
                },
                label = { Text("Estimated Learner Seats (min 5)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reseller_seats_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Preferred Incentive", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PushPullStrategyRepository.incentiveOptions.forEach { opt ->
                        FilterChip(
                            selected = incentive == opt,
                            onClick = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                incentive = opt
                            },
                            label = { Text(opt, fontSize = 12.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = contact,
                onValueChange = {
                    contact = it
                    errorMsg = null
                },
                label = { Text("Email or WhatsApp number") },
                placeholder = { Text("partner@example.com or +8801...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reseller_contact_input")
            )

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 200) note = it },
                label = { Text("Optional note") },
                placeholder = { Text("Batch schedule, campus club size, etc.") },
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reseller_note_input")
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
                text = "Saved locally on this device so you can edit or cancel anytime (no external application is transmitted yet).",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = {
                    val seats = seatsText.toIntOrNull() ?: 0
                    when {
                        orgName.trim().length < 2 -> {
                            errorMsg = "Please enter your school, coaching center, or campus name."
                            tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                        }
                        seats < 5 -> {
                            errorMsg = "Please enter at least 5 estimated learner seats."
                            tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                        }
                        contact.trim().length < 5 -> {
                            errorMsg = "Please enter a valid email or WhatsApp contact."
                            tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                        }
                        else -> {
                            tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                            onSave(role, orgName, seats, incentive, contact, note)
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PushAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("save_reseller_application_button")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (existing != null) "Update Saved Application" else "Save Application",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// =========================================================================
// PULL: Consumer Demand Pull Hub & Promo Tracker (Share Sheet)
// =========================================================================

@Composable
fun ConsumerDemandPullHubCard(
    totalShares: Int,
    promoOffer: PromoOfferState,
    channelStats: PullChannelStats,
    onClaimPromo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tactile = rememberTactileFeedbackController()
    val milestone = remember(totalShares, promoOffer.isClaimed) {
        PushPullStrategyRepository.computeDemandMilestone(totalShares, promoOffer.isClaimed)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = TealPrimary.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.3f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("consumer_pull_demand_hub")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PULL · CONSUMER DEMAND HUB",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary,
                        letterSpacing = 0.7.sp
                    )
                    Text(
                        text = "Tier: ${milestone.tierName} · $totalShares Share${if (totalShares == 1) "" else "s"}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark
                    )
                }

                if (!promoOffer.isClaimed) {
                    OutlinedButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                            onClaimPromo()
                            Toast.makeText(context, "${promoOffer.code} claimed & saved on device!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, TealPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("pull_hub_claim_promo_button")
                    ) {
                        Text(
                            text = "Claim ${promoOffer.code}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealDark
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFE8F5E9)
                    ) {
                        Text(
                            text = "✓ ${promoOffer.code}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { milestone.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = TealPrimary,
                    trackColor = TealPrimary.copy(alpha = 0.18f)
                )
                Text(
                    text = milestone.nextGoalHint,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PullMiniStatChip(
                    label = "Examples",
                    count = channelStats.exampleShares,
                    modifier = Modifier.weight(1f)
                )
                PullMiniStatChip(
                    label = "Live",
                    count = channelStats.liveShares,
                    modifier = Modifier.weight(1f)
                )
                PullMiniStatChip(
                    label = "Campaigns",
                    count = channelStats.campaignShares,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PullMiniStatChip(
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$count",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TealDark
            )
        }
    }
}
