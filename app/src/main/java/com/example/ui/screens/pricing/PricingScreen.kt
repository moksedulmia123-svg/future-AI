package com.example.ui.screens.pricing

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun PricingScreen(
    currentPlan: String,
    onSelectPlan: (String, Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = "Plans & Credits",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "Upgrade your studio capacity with unlimited creation",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanAccent
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Free Starter Plan
            PlanCard(
                name = "Free Starter",
                price = "$0",
                period = "forever free",
                credits = "100 Monthly Credits",
                features = listOf(
                    "Standard resolution AI images",
                    "720p 4s Video generation previews",
                    "Standard Voice speech synthesis",
                    "Community Template Library access"
                ),
                buttonLabel = if (currentPlan == "Free Starter") "Active Plan" else "Select Free Plan",
                isCurrent = currentPlan == "Free Starter",
                isPopular = false,
                accentColor = TextSecondary,
                onSelect = {
                    onSelectPlan("Free Starter", 100)
                    Toast.makeText(context, "Switched to Free Starter Plan", Toast.LENGTH_SHORT).show()
                }
            )

            // Creator Pro Plan (Most Popular)
            PlanCard(
                name = "Pro Creator",
                price = "$19",
                period = "per month",
                credits = "1,000 Monthly Credits",
                features = listOf(
                    "Ultra 8K Photorealistic Image Generator",
                    "Veo 3.1 1080p Cinematic Videos",
                    "Image-to-Video Animation Suite",
                    "Multilingual AI Voices & Direction",
                    "Full-Stack Web & App Project Builder",
                    "Priority GPU Cloud Queue"
                ),
                buttonLabel = if (currentPlan == "Pro Creator") "Active Plan" else "Upgrade to Pro ($19/mo)",
                isCurrent = currentPlan == "Pro Creator",
                isPopular = true,
                accentColor = CyanAccent,
                onSelect = {
                    onSelectPlan("Pro Creator", 1000)
                    Toast.makeText(context, "Granted 1,000 Pro Credits! ✨", Toast.LENGTH_LONG).show()
                }
            )

            // Studio Enterprise Plan
            PlanCard(
                name = "Studio Enterprise",
                price = "$49",
                period = "per month",
                credits = "5,000 Monthly Credits",
                features = listOf(
                    "Unlimited 8K Image Enhancers & Upscalers",
                    "4K 60fps Veo Long Video Generations",
                    "Dedicated Custom Voice Clones",
                    "Unlimited Project Architecture Exports (ZIP)",
                    "Commercial Rights & Royalty Free License",
                    "24/7 Dedicated Studio Support"
                ),
                buttonLabel = if (currentPlan == "Studio Enterprise") "Active Plan" else "Upgrade to Enterprise ($49/mo)",
                isCurrent = currentPlan == "Studio Enterprise",
                isPopular = false,
                accentColor = VioletAccent,
                onSelect = {
                    onSelectPlan("Studio Enterprise", 5000)
                    Toast.makeText(context, "Granted 5,000 Enterprise Credits! 🚀", Toast.LENGTH_LONG).show()
                }
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PlanCard(
    name: String,
    price: String,
    period: String,
    credits: String,
    features: List<String>,
    buttonLabel: String,
    isCurrent: Boolean,
    isPopular: Boolean,
    accentColor: Color,
    onSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isPopular) {
                    Brush.verticalGradient(
                        listOf(IndigoAccent.copy(alpha = 0.25f), CardBackground, SurfaceDark)
                    )
                } else {
                    Brush.verticalGradient(listOf(CardBackground, SurfaceDark))
                }
            )
            .border(
                width = if (isPopular) 1.5.dp else 1.dp,
                color = if (isPopular) CyanAccent else CardBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )

                if (isPopular) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CyanAccent
                    ) {
                        Text(
                            text = "MOST POPULAR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 9.sp,
                                color = Color.Black
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = price,
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "/ $period",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "⚡ $credits",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isPopular) CyanAccent else AmberAccent
            )

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = CardBorder)
            Spacer(modifier = Modifier.height(14.dp))

            features.forEach { feat ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (isPopular) CyanAccent else EmeraldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = feat,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onSelect,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPopular) CyanAccent else if (isCurrent) SurfaceDark else IndigoAccent
                ),
                shape = RoundedCornerShape(12.dp),
                border = if (isCurrent) ButtonDefaults.outlinedButtonBorder else null
            ) {
                Text(
                    text = buttonLabel,
                    fontWeight = FontWeight.Bold,
                    color = if (isPopular) Color.Black else TextPrimary
                )
            }
        }
    }
}
