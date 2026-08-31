package com.example.ui.screens.wallet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PreferencesManager
import com.example.data.model.*
import com.example.data.repository.GenerationRepository
import com.example.ui.components.GlassCard
import com.example.ui.components.RewardedAdPlayerDialog
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WalletScreen(
    repository: GenerationRepository,
    prefsManager: PreferencesManager,
    onBack: () -> Unit,
    onNavigateToCreate: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val coinBalance by prefsManager.coinBalance.collectAsState()
    val userProfile by prefsManager.userProfile.collectAsState()
    val economyConfig by prefsManager.economyConfig.collectAsState()
    val dailyAdsWatched by prefsManager.dailyAdsWatched.collectAsState()
    val checkinStreak by prefsManager.checkinStreak.collectAsState()
    val isCheckinClaimedToday by prefsManager.isCheckinClaimedToday.collectAsState()

    val allTransactions by repository.allCoinTransactions.collectAsState(initial = emptyList())
    val totalBonusSum by repository.totalBonusCoins.collectAsState(initial = 1000)
    val totalEarnedSum by repository.totalEarnedCoins.collectAsState(initial = 0)
    val totalSpentSum by repository.totalSpentCoins.collectAsState(initial = 0)

    var selectedTab by remember { mutableStateOf("ALL") }
    var showRewardedAdDialog by remember { mutableStateOf(false) }
    var activeAdCreative by remember { mutableStateOf<RewardedAdCreative?>(null) }

    // Simulated Ad Creatives Catalog
    val adCreatives = remember {
        listOf(
            RewardedAdCreative(
                id = "ad_1",
                brandName = "Google Cloud AI",
                title = "Gemini 2.5 Pro & Veo Video Models",
                description = "Deploy next-gen multimodal AI agents with ultra-low latency on Vertex AI.",
                ctaText = "Explore Vertex AI",
                logoUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=100&auto=format&fit=crop&q=80",
                bannerUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800&auto=format&fit=crop&q=80",
                durationSeconds = 15
            ),
            RewardedAdCreative(
                id = "ad_2",
                brandName = "Pixel 9 Pro AI Studio",
                title = "Magic Editor & Video Boost 8K",
                description = "The most powerful generative AI smartphone experience ever engineered.",
                ctaText = "Learn More",
                logoUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=100&auto=format&fit=crop&q=80",
                bannerUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800&auto=format&fit=crop&q=80",
                durationSeconds = 15
            ),
            RewardedAdCreative(
                id = "ad_3",
                brandName = "CyberStudio 3D",
                title = "Realtime Unreal Engine 5.4 Assets",
                description = "Download thousands of 8K photorealistic materials & cinematic environments.",
                ctaText = "Get Free Assets",
                logoUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=100&auto=format&fit=crop&q=80",
                bannerUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=800&auto=format&fit=crop&q=80",
                durationSeconds = 15
            )
        )
    }

    val coinPackages = remember {
        listOf(
            CoinPackage(
                id = "pack_500",
                coins = 500,
                bonusCoins = 0,
                priceUsd = "$4.99",
                badge = "Starter Pack"
            ),
            CoinPackage(
                id = "pack_1200",
                coins = 1200,
                bonusCoins = 200,
                priceUsd = "$9.99",
                badge = "+20% Extra Bonus",
                isPopular = true
            ),
            CoinPackage(
                id = "pack_3000",
                coins = 3000,
                bonusCoins = 750,
                priceUsd = "$19.99",
                badge = "+35% Super Value"
            ),
            CoinPackage(
                id = "pack_10000",
                coins = 10000,
                bonusCoins = 3000,
                priceUsd = "$49.99",
                badge = "+50% Studio VIP"
            )
        )
    }

    // Filtered Transactions
    val filteredTransactions = remember(allTransactions, selectedTab) {
        when (selectedTab) {
            "SPENT" -> allTransactions.filter { it.category == CoinCategory.SPENT }
            "EARNED" -> allTransactions.filter { it.category == CoinCategory.EARNED }
            "BONUS" -> allTransactions.filter { it.category == CoinCategory.BONUS }
            "PURCHASE" -> allTransactions.filter { it.category == CoinCategory.PURCHASE }
            else -> allTransactions
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = SpaceBlack
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Header Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(CardBackground)
                                .border(1.dp, CardBorder, CircleShape)
                        ) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Coin Wallet 🪙",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = "Manage your balance & earn free coins",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldAccent.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(EmeraldAccent))
                            Text(
                                text = "Verified",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldAccent
                            )
                        }
                    }
                }
            }

            // 1. Current Coin Balance Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF1E1B4B),
                                    Color(0xFF311042),
                                    Color(0xFF2E1065)
                                )
                            )
                        )
                        .border(1.5.dp, AmberAccent.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                        .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = AmberAccent)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(AmberAccent.copy(alpha = 0.2f))
                                        .border(1.dp, AmberAccent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🪙", fontSize = 22.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "CURRENT BALANCE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        ),
                                        color = AmberAccent
                                    )
                                    Text(
                                        text = "$coinBalance AI Coins",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 28.sp
                                        ),
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color.White.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick Actions: Watch Ad + Daily Checkin + Create
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (prefsManager.canWatchRewardedAd()) {
                                        activeAdCreative = adCreatives.random()
                                        showRewardedAdDialog = true
                                    } else {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Daily limit reached (${economyConfig.dailyAdLimit} ads/day). Come back tomorrow!")
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AmberAccent)
                            ) {
                                Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "+10 Coins 📺",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                )
                            }

                            Button(
                                onClick = onNavigateToCreate,
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoAccent)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Create AI ✨",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 2. Breakdown Analytics Cards (Bonus, Earned, Spent)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "Bonus Coins",
                        value = "${totalBonusSum ?: 1000}",
                        icon = "🎁",
                        accent = AmberAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Earned Coins",
                        value = "${totalEarnedSum ?: 0}",
                        icon = "📺",
                        accent = EmeraldAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Spent Coins",
                        value = "${Math.abs(totalSpentSum ?: 0)}",
                        icon = "⚡",
                        accent = CyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. 7-Day Login Streak Reward Calendar
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    borderColor = IndigoAccent.copy(alpha = 0.4f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📅", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "7-Day Login Streak Rewards",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "Current streak: $checkinStreak days",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        if (!isCheckinClaimedToday) {
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        val res = repository.claimDailyCheckin()
                                        if (res.isSuccess) {
                                            val (streak, coins) = res.getOrThrow()
                                            snackbarHostState.showSnackbar("🎉 Claimed Day $streak daily reward: +$coins AI Coins!")
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
                            ) {
                                Text(
                                    text = "Claim Today 🎁",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldAccent.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Claimed Today",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldAccent
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 7 Day Grid
                    val rewardsList = listOf(15, 20, 25, 30, 40, 50, 100)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(7) { index ->
                            val dayNum = index + 1
                            val isClaimed = dayNum <= checkinStreak && (dayNum < checkinStreak || isCheckinClaimedToday)
                            val isCurrentTarget = dayNum == (checkinStreak + 1) || (dayNum == checkinStreak && !isCheckinClaimedToday)

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isClaimed -> EmeraldAccent.copy(alpha = 0.12f)
                                    isCurrentTarget -> AmberAccent.copy(alpha = 0.15f)
                                    else -> CardBackground
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isClaimed -> EmeraldAccent.copy(alpha = 0.4f)
                                        isCurrentTarget -> AmberAccent.copy(alpha = 0.6f)
                                        else -> CardBorder
                                    }
                                ),
                                modifier = Modifier.width(72.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Day $dayNum",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isCurrentTarget) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 11.sp
                                        ),
                                        color = if (isCurrentTarget) AmberAccent else TextMuted
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (dayNum == 7) "💎" else "🪙",
                                        fontSize = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "+${rewardsList[index]}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        color = if (isClaimed) EmeraldAccent else TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    if (isClaimed) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(12.dp))
                                    } else if (isCurrentTarget) {
                                        Text("READY", fontSize = 8.sp, fontWeight = FontWeight.Black, color = AmberAccent)
                                    } else {
                                        Icon(Icons.Filled.Lock, contentDescription = null, tint = TextMuted, modifier = Modifier.size(10.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Watch Rewarded Ads Card
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    borderColor = AmberAccent.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AmberAccent.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Tv, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Watch Ad & Earn Coins",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Earn +10 Coins per completed sponsor video",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CardBackground,
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Text(
                                text = "$dailyAdsWatched / ${economyConfig.dailyAdLimit} today",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AmberAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { (dailyAdsWatched.toFloat() / economyConfig.dailyAdLimit.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = AmberAccent,
                        trackColor = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (prefsManager.canWatchRewardedAd()) {
                                activeAdCreative = adCreatives.random()
                                showRewardedAdDialog = true
                            } else {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Daily ad limit reached (${economyConfig.dailyAdLimit} / day).")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberAccent),
                        enabled = prefsManager.canWatchRewardedAd()
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (prefsManager.canWatchRewardedAd()) "Watch Video Ad (+10 Coins)" else "Daily Limit Reached",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (prefsManager.canWatchRewardedAd()) Color.Black else TextMuted
                            )
                        )
                    }
                }
            }

            // 5. Coin Packages Store
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Instant Coin Packages 💳",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Power your workflow with instant creator packs",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    coinPackages.chunked(2).forEach { rowPacks ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowPacks.forEach { pkg ->
                                CoinPackageCard(
                                    pkg = pkg,
                                    modifier = Modifier.weight(1f),
                                    onPurchase = {
                                        coroutineScope.launch {
                                            repository.purchaseCoinPackage(pkg)
                                            snackbarHostState.showSnackbar("🎉 Added ${pkg.coins + pkg.bonusCoins} AI Coins to your wallet!")
                                        }
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            // 6. Configurable Service Costs Breakdown
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "AI Service Rates & Costs ⚡",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val rates = listOf(
                        Triple("AI Image Generation (8K Photo)", "${economyConfig.costImage} Coins", IndigoAccent),
                        Triple("AI Image Edit & Style Transform", "${economyConfig.costImageEdit} Coins", VioletAccent),
                        Triple("AI Cinematic Video (Veo)", "${economyConfig.costVideo} Coins", CyanAccent),
                        Triple("Image to Video Animation", "${economyConfig.costImageToVideo} Coins", EmeraldAccent),
                        Triple("AI Voice Synthesis & TTS", "${economyConfig.costVoice} Coins", AmberAccent),
                        Triple("AI Project Builder (Code & Web)", "${economyConfig.costProject} Coins", RoseAccent),
                        Triple("Prompt Enhancer Optimization", "${economyConfig.costPromptEnhance} Coins", IndigoAccent)
                    )

                    rates.forEach { (name, cost, color) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(name, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Text(cost, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = AmberAccent)
                        }
                    }
                }
            }

            // 7. Transaction History Ledger
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Transaction History 📜",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Tab Filters
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabs = listOf("ALL", "SPENT", "EARNED", "BONUS", "PURCHASE")
                        items(tabs) { tab ->
                            val isSelected = selectedTab == tab
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) IndigoAccent else CardBackground,
                                border = BorderStroke(1.dp, if (isSelected) IndigoAccent else CardBorder),
                                modifier = Modifier.clickable { selectedTab = tab }
                            ) {
                                Text(
                                    text = when (tab) {
                                        "ALL" -> "All Movements"
                                        "SPENT" -> "Spent ⚡"
                                        "EARNED" -> "Earned 📺"
                                        "BONUS" -> "Bonus 🎁"
                                        "PURCHASE" -> "Store 💳"
                                        else -> tab
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 11.sp
                                    ),
                                    color = if (isSelected) Color.White else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Transactions List Items
            if (filteredTransactions.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("📭", fontSize = 32.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No transactions found",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Movements in this category will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            } else {
                items(filteredTransactions) { tx ->
                    TransactionItemRow(tx = tx)
                }
            }
        }
    }

    // Rewarded Ad Dialog Player
    if (showRewardedAdDialog && activeAdCreative != null) {
        RewardedAdPlayerDialog(
            creative = activeAdCreative!!,
            rewardAmount = economyConfig.adRewardCoins,
            onRewardEarned = {
                coroutineScope.launch {
                    val result = repository.completeRewardedAd()
                    if (result.isSuccess) {
                        snackbarHostState.showSnackbar("🎉 Earned +${economyConfig.adRewardCoins} AI Coins!")
                    }
                }
            },
            onDismiss = {
                showRewardedAdDialog = false
                activeAdCreative = null
            }
        )
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
        color = CardBackground
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(icon, fontSize = 16.sp)
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(accent))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, fontSize = 16.sp),
                color = TextPrimary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun CoinPackageCard(
    pkg: CoinPackage,
    modifier: Modifier = Modifier,
    onPurchase: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(
                1.dp,
                if (pkg.isPopular) AmberAccent else CardBorder,
                RoundedCornerShape(16.dp)
            ),
        color = CardBackground
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            if (pkg.badge != null) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (pkg.isPopular) AmberAccent.copy(alpha = 0.2f) else IndigoAccent.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = pkg.badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (pkg.isPopular) AmberAccent else CyanAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = "🪙 ${pkg.coins + pkg.bonusCoins}",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, fontSize = 18.sp),
                color = TextPrimary
            )

            if (pkg.bonusCoins > 0) {
                Text(
                    text = "Includes +${pkg.bonusCoins} Bonus",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = EmeraldAccent
                )
            } else {
                Text(
                    text = "Standard Pack",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onPurchase,
                modifier = Modifier.fillMaxWidth().height(36.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (pkg.isPopular) AmberAccent else IndigoAccent
                )
            ) {
                Text(
                    text = pkg.priceUsd,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (pkg.isPopular) Color.Black else Color.White
                    )
                )
            }
        }
    }
}

@Composable
private fun TransactionItemRow(tx: CoinTransactionEntity) {
    val isPositive = tx.amount > 0
    val dateStr = remember(tx.createdAt) {
        SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US).format(Date(tx.createdAt))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(14.dp)),
        color = CardBackground.copy(alpha = 0.85f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPositive) EmeraldAccent.copy(alpha = 0.15f) else RoseAccent.copy(alpha = 0.15f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (tx.category) {
                            CoinCategory.BONUS -> "🎁"
                            CoinCategory.EARNED -> "📺"
                            CoinCategory.PURCHASE -> "💳"
                            CoinCategory.ADMIN -> "🛠️"
                            CoinCategory.REFUND -> "🔄"
                            else -> "⚡"
                        },
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = tx.title.ifBlank { tx.category.label },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = tx.reason.ifBlank { dateStr },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TextSecondary,
                        maxLines = 1
                    )
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = TextMuted
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPositive) EmeraldAccent.copy(alpha = 0.15f) else RoseAccent.copy(alpha = 0.15f),
                    border = BorderStroke(
                        1.dp,
                        if (isPositive) EmeraldAccent.copy(alpha = 0.3f) else RoseAccent.copy(alpha = 0.3f)
                    )
                ) {
                    Text(
                        text = if (isPositive) "+${tx.amount}" else "${tx.amount}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        ),
                        color = if (isPositive) EmeraldAccent else RoseAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (tx.balanceAfter > 0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Bal: ${tx.balanceAfter}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = TextMuted
                    )
                }
            }
        }
    }
}
