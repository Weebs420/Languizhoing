package com.example.banglatranslator.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.CoachingRepository
import com.example.banglatranslator.data.ConsumerClassificationRepository
import com.example.banglatranslator.data.IntroPricingRepository
import com.example.banglatranslator.data.MultiLanguageCoachingRepository
import com.example.banglatranslator.data.PromotionalMixRepository
import com.example.banglatranslator.data.PushPullStrategyRepository
import com.example.banglatranslator.model.BillingCycle
import com.example.banglatranslator.model.CoachingTier
import com.example.banglatranslator.model.CurrencyRegion
import com.example.banglatranslator.ui.components.CoachingLanguageTrackBar
import com.example.banglatranslator.ui.components.LanguageDifficultyRankingCard
import com.example.banglatranslator.ui.components.LimitedTimePromoOfferCard
import com.example.banglatranslator.ui.components.PartnerBulkCalculatorCard
import com.example.banglatranslator.ui.components.RequestFutureLanguageSheet
import com.example.banglatranslator.ui.components.SampleLessonPreviewSheet
import com.example.banglatranslator.ui.components.SampleLessonPreviewTriggerCard
import com.example.banglatranslator.ui.components.TierLanguageTrackStrip
import com.example.banglatranslator.ui.theme.TealAccent
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PricingScreen(
    modifier: Modifier = Modifier,
    onPlanSelected: (CoachingTier) -> Unit = {}
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        PromotionalMixRepository.init(context)
        PushPullStrategyRepository.init(context)
        MultiLanguageCoachingRepository.init(context)
    }
    val promoOffer by PromotionalMixRepository.promoOffer.collectAsState()
    val bulkCalcRole by PushPullStrategyRepository.selectedCalcRole.collectAsState()
    val bulkCalcTierId by PushPullStrategyRepository.selectedCalcTierId.collectAsState()
    val bulkCalcSeats by PushPullStrategyRepository.selectedCalcSeats.collectAsState()
    val selectedLanguageId by MultiLanguageCoachingRepository.selectedLanguageId.collectAsState()
    val requestedLanguages by MultiLanguageCoachingRepository.requestedLanguages.collectAsState()
    val activeLanguageTrack = remember(selectedLanguageId) {
        MultiLanguageCoachingRepository.getTrack(selectedLanguageId)
    }
    var showFutureLanguagesSheet by remember { mutableStateOf(false) }
    var selectedRegion by remember { mutableStateOf(CurrencyRegion.BANGLADESH) }
    var selectedBillingCycle by remember { mutableStateOf(BillingCycle.MONTHLY) }
    var activeTierId by remember { mutableStateOf("free") }
    var selectedPlanDialog by remember { mutableStateOf<CoachingTier?>(null) }
    var selectedGoalId by remember { mutableStateOf(ConsumerClassificationRepository.coachingGoals.first().id) }
    var showSampleLessonSheet by remember { mutableStateOf(false) }

    // Full 8-tier coaching spectrum (Free, 7-Day Pass, Learner, Coach, Career Sprint, Pro, Premium, Executive & Team)
    val tiers = remember {
        CoachingRepository.tiers
    }
    val selectedGoal = remember(selectedGoalId) {
        ConsumerClassificationRepository.coachingGoals.firstOrNull { it.id == selectedGoalId }
            ?: ConsumerClassificationRepository.coachingGoals.first()
    }
    val matchedRecommendedTier = remember(selectedGoal, tiers) {
        tiers.firstOrNull { it.id == selectedGoal.recommendedTierId } ?: tiers.first()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(TealDark, TealPrimary)
                    ),
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "COACHING ECOSYSTEM",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Turn practice into progress.",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 30.sp
                )

                Text(
                    text = "Translation stays free. Coaching gives you the curriculum, feedback, and accountability to improve faster.",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Free translation for everyone",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Guided practice, structured lessons, and measurable progress.",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sales Promotion: Limited-Time Launch Discount & BOGO Friend Pass
            LimitedTimePromoOfferCard(
                offerState = promoOffer,
                onClaimOffer = { PromotionalMixRepository.claimPromoOffer() }
            )

            // Region / Currency Selector (Bangladesh vs International)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pricing_currency_card"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val isBangladesh = selectedRegion == CurrencyRegion.BANGLADESH
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedRegion = CurrencyRegion.BANGLADESH },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isBangladesh) TealPrimary else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🇧🇩 Bangladesh (৳)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isBangladesh) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    val isInternational = selectedRegion == CurrencyRegion.INTERNATIONAL
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedRegion = CurrencyRegion.INTERNATIONAL },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isInternational) TealPrimary else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🌐 International ($)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isInternational) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Multi-Language Coaching Track Selector (applies across every tier & category)
            CoachingLanguageTrackBar(
                selectedLanguageId = selectedLanguageId,
                onSelectLanguage = { MultiLanguageCoachingRepository.selectLanguage(it) },
                onOpenFutureLanguages = { showFutureLanguagesSheet = true }
            )

            // Difficulty & Demand Ranking Table (tap any language to update category prices)
            LanguageDifficultyRankingCard(
                selectedLanguageId = selectedLanguageId,
                onSelectLanguage = { MultiLanguageCoachingRepository.selectLanguage(it) }
            )

            // Push Channel: Teacher, Coaching Center & Campus Reseller Bulk Discount Calculator
            PartnerBulkCalculatorCard(
                selectedRegion = selectedRegion,
                selectedRole = bulkCalcRole,
                selectedTierId = bulkCalcTierId,
                seatCount = bulkCalcSeats,
                selectedLanguageId = selectedLanguageId,
                onSelectRole = { PushPullStrategyRepository.setCalcRole(it) },
                onSelectTierId = { PushPullStrategyRepository.setCalcTierId(it) },
                onChangeSeats = { PushPullStrategyRepository.setCalcSeats(it) }
            )

            // Billing Cycle Toggle (Monthly vs Annual with Launch Savings)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pricing_billing_cycle_card"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isMonthly = selectedBillingCycle == BillingCycle.MONTHLY
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedBillingCycle = BillingCycle.MONTHLY }
                            .testTag("billing_monthly_btn"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isMonthly) TealPrimary else Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Monthly Billing",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isMonthly) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    val isAnnual = selectedBillingCycle == BillingCycle.ANNUAL
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedBillingCycle = BillingCycle.ANNUAL }
                            .testTag("billing_annual_btn"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isAnnual) TealPrimary else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Annual",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isAnnual) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isAnnual) Color(0xFFFFD54F) else TealPrimary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "Save up to 25%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealDark,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Try-Before-You-Buy Interactive Sample Lesson Preview
            SampleLessonPreviewTriggerCard(
                onOpenPreview = { showSampleLessonSheet = true }
            )

            // Interactive Goal Fit Finder & Plan Comparison Matrix (Shopping Comparison)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shopping_plan_comparison_card"),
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
                        Icon(
                            imageVector = Icons.Default.CompareArrows,
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "COMPARE PLANS & FIND YOUR FIT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = "Pick your main study goal to compare tiers side-by-side",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ConsumerClassificationRepository.coachingGoals.forEach { goal ->
                            val isSelected = selectedGoalId == goal.id
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (isSelected) BorderStroke(1.dp, TealDark) else null,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedGoalId = goal.id }
                                    .testTag("goal_chip_${goal.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = goal.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = goal.subtitle,
                                        fontSize = 10.sp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Recommended tier summary for selected goal
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Best Match: ${matchedRecommendedTier.name}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealDark
                                )
                                val recSymbol = if (selectedRegion == CurrencyRegion.BANGLADESH) "৳" else "$"
                                val recResolved = remember(matchedRecommendedTier.id, selectedRegion, selectedBillingCycle, selectedLanguageId) {
                                    MultiLanguageCoachingRepository.resolveLanguageTierPrice(
                                        matchedRecommendedTier,
                                        selectedRegion,
                                        selectedBillingCycle,
                                        selectedLanguageId
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    recResolved.strikethroughAmount?.let { regular ->
                                        Text(
                                            text = "$recSymbol$regular",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                    }
                                    Text(
                                        text = "$recSymbol${recResolved.primaryAmount} ${recResolved.periodLabel}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TealPrimary
                                    )
                                }
                            }
                            Text(
                                text = selectedGoal.whyBestFit,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    selectedPlanDialog = matchedRecommendedTier
                                    onPlanSelected(matchedRecommendedTier)
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("select_recommended_tier_btn")
                            ) {
                                Text(
                                    text = if (matchedRecommendedTier.isFree) {
                                        "Keep Free Translation"
                                    } else {
                                        "Choose ${matchedRecommendedTier.name}"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    // Side-by-side Compact Comparison Matrix centered on selected goal's spectrum
                    val recId = selectedGoal.recommendedTierId
                    val comparisonColumns = remember(recId) {
                        when (recId) {
                            "free", "student_pass", "learner" -> listOf(
                                "free" to "Free",
                                "student_pass" to "7-Day",
                                "learner" to "Learn",
                                "coach" to "Coach"
                            )
                            "coach", "career_sprint", "pro" -> listOf(
                                "learner" to "Learn",
                                "coach" to "Coach",
                                "career_sprint" to "Sprint",
                                "pro" to "Pro"
                            )
                            else -> listOf(
                                "career_sprint" to "Sprint",
                                "pro" to "Pro",
                                "premium" to "Prem",
                                "executive_team" to "Team"
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Feature",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.35f)
                        )
                        comparisonColumns.forEach { (id, label) ->
                            val isHighlight = id == recId
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isHighlight) TealPrimary.copy(alpha = 0.14f) else Color.Transparent,
                                modifier = Modifier.weight(0.66f)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isHighlight) TealDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }

                    ConsumerClassificationRepository.planComparisonRows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.feature,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1.35f)
                            )
                            comparisonColumns.forEach { (id, _) ->
                                val isHighlight = id == recId
                                Text(
                                    text = row.valueForTier(id),
                                    fontSize = 10.sp,
                                    fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isHighlight) TealDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .weight(0.66f)
                                        .background(
                                            if (isHighlight) TealPrimary.copy(alpha = 0.08f) else Color.Transparent,
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(vertical = 3.dp, horizontal = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Subheader
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CHOOSE YOUR LEVEL",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "Plans unlock learning system",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Subscription Plan Tiers
            tiers.forEach { tier ->
                val isActive = activeTierId == tier.id
                val isGoalMatch = selectedGoal.recommendedTierId == tier.id
                val priceSymbol = if (selectedRegion == CurrencyRegion.BANGLADESH) "৳" else "$"
                val resolvedRate = remember(tier.id, selectedRegion, selectedBillingCycle, selectedLanguageId) {
                    MultiLanguageCoachingRepository.resolveLanguageTierPrice(
                        tier,
                        selectedRegion,
                        selectedBillingCycle,
                        selectedLanguageId
                    )
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pricing_card_${tier.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (tier.isPopular) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (tier.isPopular || isActive) 2.dp else 1.dp,
                        color = if (isActive) {
                            TealPrimary
                        } else if (tier.isPopular) {
                            TealAccent
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Header Row: Plan Name, Badges, and Animated Dynamic Price
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = tier.name,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    if (tier.isPopular) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = TealPrimary
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = Color(0xFFFFD54F),
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Text(
                                                    text = "MOST POPULAR",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }

                                    if (isActive) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = "ACTIVE",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TealDark,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    } else if (isGoalMatch) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = TealPrimary.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "GOAL FIT",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TealDark,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = tier.tagline,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Price Section with Animated Cycle Transition & Strikethrough Anchor
                            AnimatedContent(
                                targetState = Triple(priceSymbol, resolvedRate.primaryAmount, resolvedRate.periodLabel),
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                                },
                                label = "tier_price_transition"
                            ) { (sym, amt, per) ->
                                Column(horizontalAlignment = Alignment.End) {
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        resolvedRate.strikethroughAmount?.let { regular ->
                                            Text(
                                                text = "$sym$regular",
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textDecoration = TextDecoration.LineThrough,
                                                modifier = Modifier.padding(bottom = 3.dp)
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = sym,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TealPrimary
                                            )
                                            Text(
                                                text = amt,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Text(
                                        text = per,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Introductory Offer Badges + Savings Pill + Plan Context Badge
                        if (resolvedRate.introOfferBadge != null || resolvedRate.savingsTag != null || tier.badge != null) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                resolvedRate.introOfferBadge?.let { offerLabel ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFFD54F).copy(alpha = 0.28f),
                                        modifier = Modifier.testTag("intro_offer_badge_${tier.id}")
                                    ) {
                                        Text(
                                            text = offerLabel,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TealDark,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                resolvedRate.savingsTag?.let { saveLabel ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = TealPrimary.copy(alpha = 0.14f),
                                        modifier = Modifier.testTag("savings_badge_${tier.id}")
                                    ) {
                                        Text(
                                            text = saveLabel,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TealDark,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                tier.badge?.let { badge ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = badge,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TealDark,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = resolvedRate.billingNote,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (resolvedRate.regionalClarityNote.isNotBlank()) {
                            Text(
                                text = resolvedRate.regionalClarityNote,
                                fontSize = 10.5.sp,
                                color = TealDark.copy(alpha = 0.85f)
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )

                        // Feature List
                        tier.features.forEach { feature ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = TealPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = feature,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Per-category highlights for the selected coaching language
                        TierLanguageTrackStrip(
                            tierId = tier.id,
                            languageTrack = activeLanguageTrack
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Action Button
                        if (isActive) {
                            OutlinedButton(
                                onClick = {
                                    Toast.makeText(context, "${tier.name} is your active plan.", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Current Active Plan")
                            }
                        } else {
                            Button(
                                onClick = {
                                    selectedPlanDialog = tier
                                    onPlanSelected(tier)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (tier.isPopular) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (tier.isPopular) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                Text(
                                    text = if (tier.isFree) "Switch to Free" else "Select ${tier.name}",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Monthly Progress Guarantees
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pricing_progress_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "EVERY MONTH SHOULD SHOW PROGRESS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Measurable growth benchmarks unlocked by your coaching tier",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 2.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    )

                    val progressItems = listOf(
                        Triple("Level progression", "Consistent stage milestones from A1 beginner to C2 fluent", Icons.Default.TrendingUp),
                        Triple("Vocabulary growth", "Targeted Oxford 3000/5000 and contextual regional phrases", Icons.Default.AutoStories),
                        Triple("Mistake reduction", "Active feedback eliminating recurring dialect & grammar slips", Icons.Default.CheckCircle),
                        Triple("Speaking improvement", "Spoken rhythm, intonation clarity, and conversational speed", Icons.Default.RecordVoiceOver)
                    )

                    progressItems.forEach { (title, subtitle, icon) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = TealPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = subtitle,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Private Practice Note
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "NEED PRIVATE PRACTICE?",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark
                    )
                    Text(
                        text = "1:1 conversation and specialist sessions are paid separately. Coaches set prices inside platform-defined service categories.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Ecosystem Disclaimer
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Plans unlock structured learning modules and guided coaching. 1:1 private sessions are booked separately.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    // Confirmation Dialog synchronized with selected BillingCycle & CurrencyRegion
    selectedPlanDialog?.let { plan ->
        val priceSymbol = if (selectedRegion == CurrencyRegion.BANGLADESH) "৳" else "$"
        val resolved = MultiLanguageCoachingRepository.resolveLanguageTierPrice(
            plan,
            selectedRegion,
            selectedBillingCycle,
            selectedLanguageId
        )

        AlertDialog(
            onDismissRequest = { selectedPlanDialog = null },
            title = {
                Text(text = "Enroll in ${plan.name} Plan")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        resolved.strikethroughAmount?.let { regular ->
                            Text(
                                text = "$priceSymbol$regular",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        Text(
                            text = "Price: $priceSymbol${resolved.primaryAmount} ${resolved.periodLabel}",
                            fontWeight = FontWeight.Bold,
                            color = TealPrimary
                        )
                    }
                    resolved.introOfferBadge?.let { offer ->
                        Text(
                            text = if (resolved.savingsTag != null) "$offer · ${resolved.savingsTag}" else offer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TealDark
                        )
                    }
                    Text(
                        text = resolved.billingNote,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (resolved.regionalClarityNote.isNotBlank()) {
                        Text(
                            text = resolved.regionalClarityNote,
                            fontSize = 11.sp,
                            color = TealDark
                        )
                    }
                    Text(
                        text = plan.tagline,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enrolling in ${plan.name} unlocks the corresponding curriculum, tracking tools, and coaching ecosystem benefits.",
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        activeTierId = plan.id
                        selectedPlanDialog = null
                        Toast.makeText(context, "Welcome to ${plan.name} Plan!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPlanDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showSampleLessonSheet) {
        SampleLessonPreviewSheet(
            onSelectRecommendedPlan = { recTierId ->
                val recTier = tiers.firstOrNull { it.id == recTierId }
                if (recTier != null) {
                    selectedPlanDialog = recTier
                    onPlanSelected(recTier)
                }
            },
            onDismiss = { showSampleLessonSheet = false }
        )
    }

    if (showFutureLanguagesSheet) {
        RequestFutureLanguageSheet(
            requestedLanguages = requestedLanguages,
            onToggleSuggested = { MultiLanguageCoachingRepository.toggleRequestedLanguage(it) },
            onAddCustomLanguage = { MultiLanguageCoachingRepository.addCustomRequestedLanguage(it) },
            onDismiss = { showFutureLanguagesSheet = false }
        )
    }
}
