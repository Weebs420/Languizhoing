package com.example.banglatranslator.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.util.Patterns
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.CampaignCreativePreview
import com.example.banglatranslator.data.ConciergeBookingRequest
import com.example.banglatranslator.data.EmailDigestState
import com.example.banglatranslator.data.PromoOfferState
import com.example.banglatranslator.data.PromotionalMixRepository
import com.example.banglatranslator.model.TactileCueProfile
import com.example.banglatranslator.ui.theme.TealAccent
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

private fun copyTextToClipboard(context: Context, label: String, text: String, toastMessage: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
}

private fun sharePlainText(context: Context, subject: String, text: String) {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    runCatching {
        context.startActivity(Intent.createChooser(sendIntent, subject))
    }
}

// =========================================================================
// 1. SALES PROMOTION — Limited-Time Launch Discount & BOGO Friend Pass
// =========================================================================

@Composable
fun LimitedTimePromoOfferCard(
    offerState: PromoOfferState,
    onClaimOffer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tactile = rememberTactileFeedbackController()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("promo_bogo_offer_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (offerState.isClaimed) Color(0xFF2E7D32).copy(alpha = 0.55f)
            else Color(0xFFF59E0B).copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = if (offerState.isClaimed) {
                            listOf(Color(0xFFE8F5E9), MaterialTheme.colorScheme.surface)
                        } else {
                            listOf(Color(0xFFFFF8E1), MaterialTheme.colorScheme.surface)
                        }
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (offerState.isClaimed) Color(0xFF2E7D32) else Color(0xFFD97706)
                ) {
                    Text(
                        text = if (offerState.isClaimed) "OFFER CLAIMED" else "LIMITED-TIME OFFER",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Icon(
                    imageVector = if (offerState.isClaimed) Icons.Default.Verified else Icons.Default.LocalOffer,
                    contentDescription = null,
                    tint = if (offerState.isClaimed) Color(0xFF2E7D32) else Color(0xFFD97706),
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = offerState.discountLabel,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Use code ${offerState.code} for coaching upgrades and unlock a shareable friend pass. No card is charged here — your claim saves on this device.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = !offerState.isClaimed) {
                Button(
                    onClick = {
                        tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                        onClaimOffer()
                        Toast.makeText(context, "Launch offer & friend pass saved on device!", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("claim_promo_offer_button")
                ) {
                    Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Claim ${offerState.code} + Friend Pass", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            AnimatedVisibility(visible = offerState.isClaimed) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Launch Code",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = offerState.code,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealDark
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "BOGO Friend Pass",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = offerState.bogoFriendCode ?: "BHASHA-BOGO-READY",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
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
                                copyTextToClipboard(
                                    context = context,
                                    label = "Bhasha AI BOGO Pass",
                                    text = offerState.bogoFriendCode ?: offerState.code,
                                    toastMessage = "Friend pass code copied"
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TealPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("copy_bogo_code_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Code", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                                sharePlainText(
                                    context = context,
                                    subject = "Bhasha AI Launch Pass",
                                    text = offerState.formattedShareMessage()
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("share_bogo_pass_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Pass", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            Text(
                text = offerState.expiryLabel,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// =========================================================================
// 2. PERSONAL SELLING — Direct 1-on-1 Concierge Trial Booking Card + Sheet
// =========================================================================

@Composable
fun ConciergeTrialBookingCard(
    booking: ConciergeBookingRequest?,
    onOpenSheet: () -> Unit,
    onCancelBooking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tactile = rememberTactileFeedbackController()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("concierge_trial_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.25.dp,
            if (booking != null) Color(0xFF2E7D32).copy(alpha = 0.5f) else TealPrimary.copy(alpha = 0.55f)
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
                    color = if (booking != null) Color(0xFFE8F5E9) else TealPrimary.copy(alpha = 0.14f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (booking != null) Icons.Default.EventAvailable else Icons.Default.SupportAgent,
                            contentDescription = null,
                            tint = if (booking != null) Color(0xFF2E7D32) else TealPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (booking != null) "CONCIERGE INTRO SAVED" else "FREE 1-ON-1 CONCIERGE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (booking != null) Color(0xFF2E7D32) else TealPrimary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = if (booking != null) "Your 15-Min Trial Request" else "Talk to a Learning Specialist",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (booking == null) {
                Text(
                    text = "Not sure which Bangla dialect or coaching tier fits your goal? Save a free 15-minute intro request with your preferred time and channel.",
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
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_concierge_booking_button")
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Book Free 15-Min Intro", fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
                        ConciergeDetailRow(label = "Goal", value = booking.goal)
                        ConciergeDetailRow(label = "Time Slot", value = booking.timeSlot)
                        ConciergeDetailRow(label = "Channel", value = booking.channel)
                        if (booking.note.isNotBlank()) {
                            ConciergeDetailRow(label = "Note", value = booking.note)
                        }
                    }
                }
                Text(
                    text = "${booking.createdAtLabel} on this device · No external booking sent yet.",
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
                            .testTag("edit_concierge_booking_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                            onCancelBooking()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cancel_concierge_booking_button")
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

@Composable
private fun ConciergeDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = 72.dp)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConciergeBookingBottomSheet(
    existingBooking: ConciergeBookingRequest?,
    onSave: (goal: String, timeSlot: String, channel: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val tactile = rememberTactileFeedbackController()
    var selectedGoal by remember(existingBooking) {
        mutableStateOf(existingBooking?.goal ?: PromotionalMixRepository.conciergeGoals.first())
    }
    var selectedSlot by remember(existingBooking) {
        mutableStateOf(existingBooking?.timeSlot ?: PromotionalMixRepository.conciergeTimeSlots.first())
    }
    var selectedChannel by remember(existingBooking) {
        mutableStateOf(existingBooking?.channel ?: PromotionalMixRepository.conciergeChannels.first())
    }
    var note by remember(existingBooking) {
        mutableStateOf(existingBooking?.note ?: "")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("concierge_booking_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "1-ON-1 CONCIERGE INTRO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = if (existingBooking != null) "Update Intro Request" else "Book Free 15-Min Intro",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_concierge_sheet_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close concierge booking sheet")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Learning Goal", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PromotionalMixRepository.conciergeGoals.forEach { goal ->
                        FilterChip(
                            selected = selectedGoal == goal,
                            onClick = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                selectedGoal = goal
                            },
                            label = { Text(goal, fontSize = 12.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Preferred Time Slot", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PromotionalMixRepository.conciergeTimeSlots.forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                selectedSlot = slot
                            },
                            label = { Text(slot, fontSize = 12.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Contact Channel", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PromotionalMixRepository.conciergeChannels.forEach { channel ->
                        val isSelected = selectedChannel == channel
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                    selectedChannel = channel
                                }
                                .testTag("concierge_channel_${channel.lowercase().replace(" ", "_")}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = channel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 200) note = it },
                label = { Text("Optional note (dialect, level, or question)") },
                placeholder = { Text("e.g., Want help with Sylhet family phrases") },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("concierge_note_input")
            )

            Text(
                text = "Your request is saved locally on this device so you can edit or cancel it anytime.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = {
                    tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                    onSave(selectedGoal, selectedSlot, selectedChannel, note)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("save_concierge_request_button")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (existingBooking != null) "Update Saved Request" else "Save Request",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// =========================================================================
// 3. ADVERTISING — Sponsor-Free Campaign Format Previews (Share Sheet)
// =========================================================================

@Composable
fun CampaignFormatPreviewSection(
    previews: List<CampaignCreativePreview>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = previews[selectedIndex.coerceIn(0, previews.lastIndex)]
    val tactile = rememberTactileFeedbackController()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            previews.forEachIndexed { idx, creative ->
                val isSelected = selectedIndex == idx
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                            onSelectIndex(idx)
                        }
                        .testTag("campaign_format_${creative.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = creative.formatLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        val bannerGradient = when (active.id) {
            "story_banner" -> Brush.verticalGradient(listOf(TealDark, TealPrimary, Color(0xFF0F766E)))
            "app_spotlight" -> Brush.linearGradient(listOf(Color(0xFF134E4A), TealDark, TealPrimary))
            else -> Brush.linearGradient(listOf(TealDark, TealPrimary, TealAccent))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(bannerGradient)
                .padding(18.dp)
                .testTag("campaign_creative_preview_card")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = active.badge,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Bhasha AI",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = active.headline,
                        color = Color.White,
                        fontSize = if (active.id == "story_banner") 20.sp else 18.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = active.tagline,
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = active.bilingualOriginal,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Text(
                            text = active.bilingualMeaning,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TealDark
                        )
                    }
                }

                Text(
                    text = active.footerNote,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

// =========================================================================
// 4. PUBLIC RELATIONS — Press Kit & Community Story Highlights
// =========================================================================

@Composable
fun PressKitHighlightsCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tactile = rememberTactileFeedbackController()
    val facts = PromotionalMixRepository.pressKitFacts
    val stories = PromotionalMixRepository.communityStories

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("press_kit_highlights_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = TealPrimary.copy(alpha = 0.14f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Newspaper,
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "PRESS & PUBLIC RELATIONS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary,
                        letterSpacing = 0.7.sp
                    )
                    Text(
                        text = "Press Kit & Community Stories",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                facts.forEach { fact ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(15.dp)
                        )
                        Text(
                            text = "${fact.label}: ${fact.detail}",
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Text(
                text = "Community Story Highlights",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                stories.forEach { story ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "“${story.quote}”",
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "— ${story.attribution}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TealDark
                            )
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
                        copyTextToClipboard(
                            context = context,
                            label = "Bhasha AI Press Kit",
                            text = PromotionalMixRepository.formattedPressKitSummary(),
                            toastMessage = "Media fact sheet copied"
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TealPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("copy_press_kit_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Fact Sheet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                        sharePlainText(
                            context = context,
                            subject = "Bhasha AI — Press & Media Fact Sheet",
                            text = PromotionalMixRepository.formattedPressKitSummary()
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("share_press_kit_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Summary", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =========================================================================
// 5. DIRECT / DIGITAL MARKETING — Opt-In Weekly Slang Email Digest Signup
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeeklySlangDigestCard(
    digestState: EmailDigestState,
    onSubscribe: (email: String, topics: Set<String>) -> Unit,
    onUpdateTopics: (topics: Set<String>) -> Unit,
    onUnsubscribe: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tactile = rememberTactileFeedbackController()
    var emailInput by remember(digestState.email) { mutableStateOf(digestState.email) }
    var selectedTopics by remember(digestState.selectedTopics) { mutableStateOf(digestState.selectedTopics) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_slang_digest_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (digestState.isSubscribed) Color(0xFF2E7D32).copy(alpha = 0.5f)
            else TealPrimary.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (digestState.isSubscribed) Color(0xFFE8F5E9) else TealPrimary.copy(alpha = 0.14f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (digestState.isSubscribed) Icons.Default.MarkEmailRead else Icons.Default.Email,
                            contentDescription = null,
                            tint = if (digestState.isSubscribed) Color(0xFF2E7D32) else TealPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "DIRECT & DIGITAL UPDATES",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (digestState.isSubscribed) Color(0xFF2E7D32) else TealPrimary,
                        letterSpacing = 0.7.sp
                    )
                    Text(
                        text = "Weekly Slang & Idiom Digest",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = "Opt in for one concise phrase note per week tailored to your interests. Saved on this device (no live emails are sent yet).",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = !digestState.isSubscribed) {
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = {
                        emailInput = it
                        if (errorMessage != null) errorMessage = null
                    },
                    label = { Text("Email address") },
                    placeholder = { Text("you@example.com") },
                    singleLine = true,
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("digest_email_input")
                )
            }

            if (digestState.isSubscribed) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFE8F5E9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Opt-in saved for ${digestState.email}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Choose your topics",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PromotionalMixRepository.digestTopics.forEach { topic ->
                        val isSelected = selectedTopics.contains(topic)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                tactile.trigger(TactileCueProfile.LIGHT_SELECTION)
                                val next = selectedTopics.toMutableSet()
                                if (isSelected && next.size > 1) {
                                    next.remove(topic)
                                } else {
                                    next.add(topic)
                                }
                                selectedTopics = next
                            },
                            label = { Text(topic, fontSize = 12.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("digest_topic_${topic.lowercase().replace(" ", "_").replace("&", "and")}")
                        )
                    }
                }
            }

            if (!digestState.isSubscribed) {
                Button(
                    onClick = {
                        val trimmed = emailInput.trim()
                        if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
                            errorMessage = "Please enter a valid email address."
                            tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                        } else {
                            errorMessage = null
                            tactile.trigger(TactileCueProfile.OUTCOME_SUCCESS)
                            onSubscribe(trimmed, selectedTopics)
                            Toast.makeText(context, "Weekly digest opt-in saved on device", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("digest_subscribe_button")
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Subscribe to Weekly Digest", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                            onUpdateTopics(selectedTopics)
                            Toast.makeText(context, "Digest topics updated", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, TealPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("digest_update_topics_button")
                    ) {
                        Text("Update Topics", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            tactile.trigger(TactileCueProfile.GENTLE_CORRECTION)
                            onUnsubscribe()
                            Toast.makeText(context, "Unsubscribed from weekly digest", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("digest_unsubscribe_button")
                    ) {
                        Text(
                            "Unsubscribe",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
