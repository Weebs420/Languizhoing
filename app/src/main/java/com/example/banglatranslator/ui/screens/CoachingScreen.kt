package com.example.banglatranslator.ui.screens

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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.CoachEarningsRepository
import com.example.banglatranslator.data.CoachingRepository
import com.example.banglatranslator.data.FlashcardSrsRepository
import com.example.banglatranslator.data.IntroPricingRepository
import com.example.banglatranslator.data.MultiLanguageCoachingRepository
import com.example.banglatranslator.data.ProcessingLevelRepository
import com.example.banglatranslator.data.ProductLifecycleRepository
import com.example.banglatranslator.data.PromotionalMixRepository
import com.example.banglatranslator.data.PushPullStrategyRepository
import com.example.banglatranslator.data.ServiceCharacteristicsRepository
import com.example.banglatranslator.model.BillingCycle
import com.example.banglatranslator.model.CoachProfile
import com.example.banglatranslator.model.CoachingTier
import com.example.banglatranslator.model.CurrencyRegion
import com.example.banglatranslator.model.TactileCueProfile
import com.example.banglatranslator.ui.components.ActiveSessionPrepBannerCard
import com.example.banglatranslator.ui.components.CoachApplicationBottomSheet
import com.example.banglatranslator.ui.components.CoachEarningOpportunityCard
import com.example.banglatranslator.ui.components.CoachStandardsBannerCard
import com.example.banglatranslator.ui.components.CoachStandardsSheet
import com.example.banglatranslator.ui.components.CoachingLanguageTrackBar
import com.example.banglatranslator.ui.components.ConciergeBookingBottomSheet
import com.example.banglatranslator.ui.components.ConciergeTrialBookingCard
import com.example.banglatranslator.ui.components.LanguageStarterPracticeCard
import com.example.banglatranslator.ui.components.ReflectiveLearningRecapCard
import com.example.banglatranslator.ui.components.RequestFutureLanguageSheet
import com.example.banglatranslator.ui.components.ResellerApplicationBottomSheet
import com.example.banglatranslator.ui.components.ResellerIncentiveCard
import com.example.banglatranslator.ui.components.SessionPrepBookingSheet
import com.example.banglatranslator.ui.components.TierLanguageTrackStrip
import com.example.banglatranslator.ui.components.rememberTactileFeedbackController
import com.example.banglatranslator.ui.theme.TealAccent
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CoachingScreen(
    modifier: Modifier = Modifier,
    initialSubTab: Int = 0,
    onOpenAiTutor: () -> Unit = {},
    onOpenGuide: () -> Unit = {}
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        PromotionalMixRepository.init(context)
        PushPullStrategyRepository.init(context)
        MultiLanguageCoachingRepository.init(context)
        CoachEarningsRepository.init(context)
    }
    val tactile = rememberTactileFeedbackController()
    var selectedSubTab by remember { mutableStateOf(initialSubTab) } // 0 = Plans & Pricing, 1 = 1:1 Mentors & Progress
    LaunchedEffect(initialSubTab) {
        selectedSubTab = initialSubTab
    }
    var selectedRegion by remember { mutableStateOf(CurrencyRegion.BANGLADESH) }
    var selectedBillingCycle by remember { mutableStateOf(BillingCycle.MONTHLY) }
    var currentActiveTierId by remember { mutableStateOf("free") }
    var selectedCoachForBooking by remember { mutableStateOf<CoachProfile?>(null) }
    var showPlanConfirmationDialog by remember { mutableStateOf<CoachingTier?>(null) }
    var showCoachStandardsSheet by remember { mutableStateOf(false) }
    var showConciergeSheet by remember { mutableStateOf(false) }
    var showResellerSheet by remember { mutableStateOf(false) }
    var showCoachApplySheet by remember { mutableStateOf(false) }
    var showFutureLanguagesSheet by remember { mutableStateOf(false) }
    var showAllLanguageCoaches by remember { mutableStateOf(false) }
    val selectedLanguageId by MultiLanguageCoachingRepository.selectedLanguageId.collectAsState()
    val practicedPhraseIds by MultiLanguageCoachingRepository.practicedPhraseIds.collectAsState()
    val requestedLanguages by MultiLanguageCoachingRepository.requestedLanguages.collectAsState()
    val activeLanguageTrack = remember(selectedLanguageId) {
        MultiLanguageCoachingRepository.getTrack(selectedLanguageId)
    }
    val coachEarningsConfig by CoachEarningsRepository.config.collectAsState()
    val coachApplication by CoachEarningsRepository.coachApplication.collectAsState()
    val conciergeBooking by PromotionalMixRepository.conciergeBooking.collectAsState()
    val resellerApplication by PushPullStrategyRepository.resellerApplication.collectAsState()
    val lastSavedPrep by ServiceCharacteristicsRepository.lastSavedBooking.collectAsState()
    val retentionSnapshot by ProductLifecycleRepository.retentionSnapshot.collectAsState()
    val srsProgress by FlashcardSrsRepository.progressMap.collectAsState()
    val totalFlashcardReviews by FlashcardSrsRepository.totalReviews.collectAsState()
    val goalMatchConfirmations by ProcessingLevelRepository.goalMatchConfirmations.collectAsState()
    val learningRecap = remember(retentionSnapshot, srsProgress, totalFlashcardReviews, goalMatchConfirmations) {
        ProcessingLevelRepository.buildRecapSnapshot(
            retention = retentionSnapshot,
            srsProgress = srsProgress,
            totalFlashcardReviews = totalFlashcardReviews,
            goalMatchConfirmations = goalMatchConfirmations
        )
    }

    LaunchedEffect(Unit) {
        ServiceCharacteristicsRepository.init(context)
        ProductLifecycleRepository.init(context)
        FlashcardSrsRepository.init(context)
        ProcessingLevelRepository.init(context)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Explicit separation banner: Human Tutors (Paid) vs AI Tutor (Free · Ads)
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("human_vs_ai_separation_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Groups,
                    contentDescription = null,
                    tint = TealDark,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Human Coaching & Plans",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark
                    )
                    Text(
                        "Live 1:1 mentors & paid tiers. AI Tutor is separate & free (ad-supported).",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onOpenAiTutor,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("jump_to_free_ai_tutor_btn")
                ) {
                    Text("Free AI", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = onOpenGuide,
                    modifier = Modifier.testTag("coach_open_guide_btn")
                ) {
                    Icon(
                        Icons.Default.School,
                        contentDescription = "Open Grammar Guide",
                        tint = TealDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Top Sub-Tabs for Pricing vs Mentors & Progress
        PrimaryTabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = TealDark,
            contentColor = Color.White
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Subscription Plans", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Default.Loyalty, contentDescription = null) },
                selectedContentColor = Color.White,
                unselectedContentColor = Color.White.copy(alpha = 0.7f)
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("1:1 Mentors & Progress", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Default.Groups, contentDescription = null) },
                selectedContentColor = Color.White,
                unselectedContentColor = Color.White.copy(alpha = 0.7f)
            )
        }

        if (selectedSubTab == 0) {
            PricingScreen(
                modifier = Modifier.fillMaxSize(),
                onPlanSelected = { tier ->
                    currentActiveTierId = tier.id
                }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
        // Gradient Hero Header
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
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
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
                    color = Color.Black.copy(alpha = 0.2f),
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
                                text = "“Free core translation, structured progress when you want it.”",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Multi-Language Coaching Track Switcher (synced across Plans & Mentors tabs)
            CoachingLanguageTrackBar(
                selectedLanguageId = selectedLanguageId,
                onSelectLanguage = { MultiLanguageCoachingRepository.selectLanguage(it) },
                onOpenFutureLanguages = { showFutureLanguagesSheet = true }
            )

            // Region & Currency Toggle (Bangladesh vs International)
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                    val isBd = selectedRegion == CurrencyRegion.BANGLADESH
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedRegion = CurrencyRegion.BANGLADESH },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isBd) TealPrimary else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🇧🇩 Bangladesh (৳ BDT)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isBd) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    val isIntl = selectedRegion == CurrencyRegion.INTERNATIONAL
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedRegion = CurrencyRegion.INTERNATIONAL },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isIntl) TealPrimary else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🌐 International ($ USD)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isIntl) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Billing Cycle Toggle (Monthly vs Annual with Launch Savings)
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                            .clickable { selectedBillingCycle = BillingCycle.MONTHLY },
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
                            .clickable { selectedBillingCycle = BillingCycle.ANNUAL },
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

            // Section: Choose Your Level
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
                    text = "No contract · Cancel anytime",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Tiers List
            CoachingRepository.tiers.forEach { tier ->
                val isCurrent = currentActiveTierId == tier.id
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
                        .testTag("tier_card_${tier.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (tier.isPopular) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = if (tier.isPopular || isCurrent) 2.dp else 1.dp,
                        color = if (isCurrent) TealPrimary else if (tier.isPopular) TealAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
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
                                            Text(
                                                text = "MOST POPULAR",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    if (isCurrent) {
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
                                    }
                                }

                                Text(
                                    text = tier.tagline,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    resolvedRate.strikethroughAmount?.let { regular ->
                                        Text(
                                            text = "$priceSymbol$regular",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textDecoration = TextDecoration.LineThrough,
                                            modifier = Modifier.padding(bottom = 3.dp)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = priceSymbol,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TealPrimary
                                        )
                                        Text(
                                            text = resolvedRate.primaryAmount,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Text(
                                    text = resolvedRate.periodLabel,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (resolvedRate.introOfferBadge != null || resolvedRate.savingsTag != null || tier.badge != null) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                resolvedRate.introOfferBadge?.let { offerLabel ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFFD54F).copy(alpha = 0.28f)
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
                                        color = TealPrimary.copy(alpha = 0.14f)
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
                                tier.badge?.let { badgeText ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = badgeText,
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

                        // Feature Bullets
                        tier.features.forEach { feat ->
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
                                    text = feat,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        TierLanguageTrackStrip(
                            tierId = tier.id,
                            languageTrack = activeLanguageTrack
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Plan Action Button
                        if (isCurrent) {
                            OutlinedButton(
                                onClick = {
                                    Toast.makeText(context, "${tier.name} is your current active plan.", Toast.LENGTH_SHORT).show()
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
                                onClick = { showPlanConfirmationDialog = tier },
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

            // Section: Every Month Should Show Progress
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                text = "Quantifiable benchmarks tracked in your learning dashboard",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Interactive starter drills for the active language
                    LanguageStarterPracticeCard(
                        track = activeLanguageTrack,
                        practicedPhraseIds = practicedPhraseIds,
                        onTogglePracticed = { MultiLanguageCoachingRepository.togglePhrasePracticed(it) }
                    )

                    activeLanguageTrack.progressMetrics.forEach { metric ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = metric.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = metric.value,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealPrimary
                                )
                            }

                            LinearProgressIndicator(
                                progress = { metric.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = TealPrimary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )

                            Text(
                                text = metric.subtitle,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Reflective Goal vs. Practice Learning Recap
            ReflectiveLearningRecapCard(
                recap = learningRecap,
                onActionClick = {
                    tactile.trigger(TactileCueProfile.EXECUTION_CONFIRM)
                    selectedSubTab = 0
                }
            )

            // Verified Platform Coach Standards (Eliminating Provider & Dialect Variability)
            CoachStandardsBannerCard(
                onOpenFullRubric = { showCoachStandardsSheet = true }
            )

            // Personal Selling: Direct 1-on-1 Concierge Trial Booking Card
            ConciergeTrialBookingCard(
                booking = conciergeBooking,
                onOpenSheet = { showConciergeSheet = true },
                onCancelBooking = {
                    PromotionalMixRepository.cancelConciergeBooking()
                    Toast.makeText(context, "Concierge intro request canceled", Toast.LENGTH_SHORT).show()
                }
            )

            // Push Channel: Teacher & Campus Reseller Incentive Application Card
            ResellerIncentiveCard(
                application = resellerApplication,
                onOpenSheet = { showResellerSheet = true },
                onCancelApplication = {
                    PushPullStrategyRepository.cancelResellerApplication()
                    Toast.makeText(context, "Reseller application canceled", Toast.LENGTH_SHORT).show()
                }
            )

            // Coach Earning Opportunity: 4-stream interactive estimator + Apply to Teach
            CoachEarningOpportunityCard(
                languageId = selectedLanguageId,
                region = selectedRegion,
                config = coachEarningsConfig,
                existingApplication = coachApplication,
                onUpdateConfig = { transform -> CoachEarningsRepository.updateConfig(transform) },
                onOpenApplySheet = { showCoachApplySheet = true },
                onCancelApplication = {
                    CoachEarningsRepository.cancelCoachApplication()
                    Toast.makeText(context, "Coach application canceled", Toast.LENGTH_SHORT).show()
                }
            )

            // Latest Co-Created 1:1 Session Prep Brief (if scheduled)
            lastSavedPrep?.let { record ->
                ActiveSessionPrepBannerCard(record = record)
            }

            // Section: Need Private Practice? (1:1 Conversation & Specialist Sessions)
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "NEED PRIVATE PRACTICE?",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "1:1 conversation and specialist sessions are paid separately. Coaches set prices inside platform-defined service categories.",
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !showAllLanguageCoaches,
                            onClick = { showAllLanguageCoaches = false },
                            label = {
                                Text(
                                    "${activeLanguageTrack.flag} ${activeLanguageTrack.name} Coaches",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("coaches_filter_active_lang")
                        )
                        FilterChip(
                            selected = showAllLanguageCoaches,
                            onClick = { showAllLanguageCoaches = true },
                            label = {
                                Text(
                                    "All Languages (${MultiLanguageCoachingRepository.allCoaches().size})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("coaches_filter_all_langs")
                        )
                    }

                    val displayedCoaches = remember(showAllLanguageCoaches, selectedLanguageId) {
                        if (showAllLanguageCoaches) {
                            MultiLanguageCoachingRepository.allCoaches()
                        } else {
                            MultiLanguageCoachingRepository.coachesForLanguage(selectedLanguageId)
                        }
                    }

                    displayedCoaches.forEach { coach ->
                        val coachRate = if (selectedRegion == CurrencyRegion.BANGLADESH) "৳${coach.bdtHourly}/hr" else "$${coach.usdHourly}/hr"

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = coach.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = coach.title,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = coachRate,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TealPrimary
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Color(0xFFFFB300),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "${coach.rating} (${coach.reviewCount})",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = coach.bio,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Text(
                                            text = "🎯 ${coach.specialty}",
                                            fontSize = 10.sp,
                                            color = TealDark,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }

                                    Button(
                                        onClick = { selectedCoachForBooking = coach },
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = TealPrimary,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Book 1:1", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Disclaimer Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
    }

    // Plan Activation Confirmation Dialog
    showPlanConfirmationDialog?.let { tier ->
        AlertDialog(
            onDismissRequest = { showPlanConfirmationDialog = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = TealPrimary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(text = "Activate ${tier.name} Plan")
            },
            text = {
                val symbol = if (selectedRegion == CurrencyRegion.BANGLADESH) "৳" else "$"
                val resolved = MultiLanguageCoachingRepository.resolveLanguageTierPrice(
                    tier,
                    selectedRegion,
                    selectedBillingCycle,
                    selectedLanguageId
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        resolved.strikethroughAmount?.let { regular ->
                            Text(
                                text = "$symbol$regular",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        Text(
                            text = "Price: $symbol${resolved.primaryAmount} ${resolved.periodLabel}",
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
                        text = tier.tagline,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "This will enroll your account into the ${tier.name} track, unlocking your personalized curriculum and progress feedback.",
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        currentActiveTierId = tier.id
                        showPlanConfirmationDialog = null
                        Toast.makeText(context, "Welcome to ${tier.name} Plan!", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) {
                    Text("Confirm Enrollment")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPlanConfirmationDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 1:1 Coach Co-Creation Prep & Booking Sheet
    selectedCoachForBooking?.let { coach ->
        SessionPrepBookingSheet(
            coach = coach,
            selectedRegion = selectedRegion,
            onConfirmBooking = { record ->
                ServiceCharacteristicsRepository.saveSessionPrepBooking(record)
                selectedCoachForBooking = null
                Toast.makeText(
                    context,
                    "1:1 session & prep sent to ${coach.name}!",
                    Toast.LENGTH_LONG
                ).show()
            },
            onDismiss = { selectedCoachForBooking = null }
        )
    }

    if (showCoachStandardsSheet) {
        CoachStandardsSheet(
            onDismiss = { showCoachStandardsSheet = false }
        )
    }

    if (showConciergeSheet) {
        ConciergeBookingBottomSheet(
            existingBooking = conciergeBooking,
            onSave = { goal, slot, channel, note ->
                PromotionalMixRepository.saveConciergeBooking(goal, slot, channel, note)
                showConciergeSheet = false
                Toast.makeText(context, "1-on-1 intro request saved on device", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showConciergeSheet = false }
        )
    }

    if (showResellerSheet) {
        ResellerApplicationBottomSheet(
            existing = resellerApplication,
            onSave = { role, org, seats, incentive, contact, note ->
                PushPullStrategyRepository.saveResellerApplication(role, org, seats, incentive, contact, note)
                showResellerSheet = false
                Toast.makeText(context, "Partner application saved on device", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showResellerSheet = false }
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

    if (showCoachApplySheet) {
        val currentEstimate = remember(selectedLanguageId, selectedRegion, coachEarningsConfig) {
            CoachEarningsRepository.estimateMonthly(selectedLanguageId, selectedRegion, coachEarningsConfig)
        }
        CoachApplicationBottomSheet(
            existing = coachApplication,
            defaultLanguageName = activeLanguageTrack.name,
            defaultHourlyText = "${currentEstimate.money(currentEstimate.effectiveHourlyRate)}/hr",
            onSave = { name, langName, streams, avail, hourly, exp, contact ->
                CoachEarningsRepository.saveCoachApplication(name, langName, streams, avail, hourly, exp, contact)
                showCoachApplySheet = false
                Toast.makeText(context, "Coach application saved on device", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showCoachApplySheet = false }
        )
    }
}
}
