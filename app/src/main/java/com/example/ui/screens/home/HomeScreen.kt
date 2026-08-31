package com.example.ui.screens.home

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.GenerationEntity
import com.example.data.model.GenerationType
import com.example.data.model.TemplateItem
import com.example.data.remote.AiModelConfig
import com.example.data.repository.TemplateRepository
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    coins: Int,
    recentGenerations: List<GenerationEntity>,
    onNavigate: (String) -> Unit,
    onUseTemplate: (TemplateItem) -> Unit,
    onPreviewGeneration: (GenerationEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Hero Section
        item {
            HeroSection(
                coins = coins,
                onExploreClick = { onNavigate("image_gen") },
                onWalletClick = { onNavigate("wallet") }
            )
        }

        // Quick Create Bar
        item {
            QuickCreateBar(onQuickCreate = { onNavigate(it) })
        }

        // Main Creation Studios Grid
        item {
            Text(
                text = "AI Creation Studios",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            CreationStudiosGrid(onNavigate = onNavigate)
        }

        // Trending AI Styles
        item {
            Spacer(modifier = Modifier.height(16.dp))
            TrendingAiStylesSection(onStyleClick = { onNavigate("image_gen") })
        }

        // Recent Creations
        item {
            Spacer(modifier = Modifier.height(16.dp))
            RecentCreationsSection(
                generations = recentGenerations,
                onViewAll = { onNavigate("history") },
                onItemClick = onPreviewGeneration,
                onCreateFirst = { onNavigate("image_gen") }
            )
        }

        // Templates Carousel
        item {
            Spacer(modifier = Modifier.height(16.dp))
            TemplatesPreviewSection(
                templates = TemplateRepository.templates.take(5),
                onViewAll = { onNavigate("templates") },
                onUseTemplate = onUseTemplate
            )
        }

        // Coins / Wallet Status Banner
        item {
            Spacer(modifier = Modifier.height(20.dp))
            CoinsBanner(
                coins = coins,
                onWallet = { onNavigate("wallet") },
                onAdmin = { onNavigate("admin") }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HeroSection(
    coins: Int,
    onExploreClick: () -> Unit,
    onWalletClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        IndigoAccent.copy(alpha = 0.25f),
                        CardBackground.copy(alpha = 0.95f),
                        SurfaceDark
                    )
                )
            )
            .border(1.dp, CardBorderGlow, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column {
            // Badges row: suite + coins pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(IndigoAccent.copy(alpha = 0.15f))
                        .border(1.dp, IndigoAccent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(CyanAccent)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "NEXT-GEN AI CREATIVE SUITE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.sp
                        ),
                        color = CyanAccent
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AmberAccent.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable { onWalletClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("🪙", fontSize = 11.sp)
                        Text(
                            text = "$coins Coins",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = AmberAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Create Anything With AI",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp
                ),
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Turn your imagination into realistic photos, cinematic videos, natural voices and complete digital projects in seconds.",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onExploreClick,
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoAccent),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "Start",
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Start Creating",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onWalletClick,
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(AmberAccent.copy(alpha = 0.5f), AmberAccent))),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Coin Wallet 🪙",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = AmberAccent
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickCreateBar(onQuickCreate: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 6.dp)
    ) {
        val quickActions = listOf(
            Triple("📸 8K Realistic Image", "image_gen", IndigoAccent),
            Triple("🎬 Cinematic Veo Video", "video_gen", CyanAccent),
            Triple("🎙️ Storyteller Voice", "voice_gen", AmberAccent),
            Triple("💻 Full-Stack SaaS App", "project_builder", RoseAccent),
            Triple("✨ Photo Background Editor", "image_edit", VioletAccent),
            Triple("🌀 Image-to-Video Animate", "img_to_video", EmeraldAccent)
        )

        items(quickActions) { (title, route, color) ->
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .clickable { onQuickCreate(route) },
                color = CardBackground
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun CreationStudiosGrid(onNavigate: (String) -> Unit) {
    val studios = listOf(
        StudioItem("AI Image", "8K realistic photos, portraits & renders", Icons.Filled.Image, IndigoAccent, "image_gen", "30 Coins"),
        StudioItem("AI Video", "Realistic cinematic Veo videos from text", Icons.Filled.Videocam, CyanAccent, "video_gen", "100 Coins"),
        StudioItem("Image to Video", "Turn photos into fluid moving scenes", Icons.Filled.MovieCreation, EmeraldAccent, "img_to_video", "100 Coins"),
        StudioItem("AI Voice", "Natural voices, multilingual speech & TTS", Icons.Filled.Mic, AmberAccent, "voice_gen", "20 Coins"),
        StudioItem("AI Project Builder", "Generate complete working apps & sites", Icons.Filled.Code, RoseAccent, "project_builder", "50 Coins"),
        StudioItem("AI Image Editor", "Modify backgrounds, objects & styling", Icons.Filled.AutoFixHigh, VioletAccent, "image_edit", "30 Coins")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        studios.chunked(2).forEach { rowStudios ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowStudios.forEach { studio ->
                    StudioCard(
                        studio = studio,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(studio.route) }
                    )
                }
            }
        }
    }
}

private data class StudioItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val route: String,
    val coinInfo: String
)

@Composable
private fun StudioCard(
    studio: StudioItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
            .clickable { onClick() },
        color = CardBackground
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(studio.color.copy(alpha = 0.15f))
                        .border(1.dp, studio.color.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = studio.icon,
                        contentDescription = studio.title,
                        tint = studio.color,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AmberAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = studio.coinInfo,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AmberAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = studio.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = studio.description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 15.sp),
                color = TextSecondary,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun TrendingAiStylesSection(onStyleClick: () -> Unit) {
    Column {
        Text(
            text = "Trending AI Styles",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            val styles = listOf(
                Pair("Photorealistic", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300&auto=format&fit=crop&q=80"),
                Pair("Cinematic Veo", "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=300&auto=format&fit=crop&q=80"),
                Pair("3D Render", "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=300&auto=format&fit=crop&q=80"),
                Pair("Product Studio", "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=300&auto=format&fit=crop&q=80"),
                Pair("Cyberpunk Art", "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=300&auto=format&fit=crop&q=80")
            )

            items(styles) { (styleName, imgUrl) ->
                Box(
                    modifier = Modifier
                        .size(width = 120.dp, height = 140.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                        .clickable { onStyleClick() }
                ) {
                    AsyncImage(
                        model = imgUrl,
                        contentDescription = styleName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                )
                            )
                    )
                    Text(
                        text = styleName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentCreationsSection(
    generations: List<GenerationEntity>,
    onViewAll: () -> Unit,
    onItemClick: (GenerationEntity) -> Unit,
    onCreateFirst: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Creations",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            TextButton(onClick = onViewAll) {
                Text("View All", color = CyanAccent)
            }
        }

        if (generations.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                color = CardBackground
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = "Empty",
                        tint = TextMuted,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No creations yet",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Generate your first AI image, video, or voice",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onCreateFirst,
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoAccent),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Create First Image")
                    }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(generations.take(6)) { item ->
                    RecentCreationCard(item = item, onClick = { onItemClick(item) })
                }
            }
        }
    }
}

@Composable
private fun RecentCreationCard(
    item: GenerationEntity,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 150.dp, height = 180.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = CardBackground
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .background(SurfaceDark)
            ) {
                if (!item.outputUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.outputUrl,
                        contentDescription = item.prompt,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (item.type) {
                                GenerationType.IMAGE, GenerationType.IMAGE_EDIT -> Icons.Filled.Image
                                GenerationType.VIDEO, GenerationType.IMAGE_TO_VIDEO -> Icons.Filled.Videocam
                                GenerationType.VOICE -> Icons.Filled.Mic
                                GenerationType.PROJECT -> Icons.Filled.Code
                                else -> Icons.Filled.AutoAwesome
                            },
                            contentDescription = null,
                            tint = IndigoAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // Type badge
                Surface(
                    modifier = Modifier
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .align(Alignment.TopStart),
                    color = SpaceBlack.copy(alpha = 0.75f)
                ) {
                    Text(
                        text = item.type.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = item.prompt,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TextPrimary,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun TemplatesPreviewSection(
    templates: List<TemplateItem>,
    onViewAll: () -> Unit,
    onUseTemplate: (TemplateItem) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Featured Templates",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            TextButton(onClick = onViewAll) {
                Text("All Templates", color = CyanAccent)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(templates) { template ->
                TemplatePreviewCard(
                    template = template,
                    onUse = { onUseTemplate(template) }
                )
            }
        }
    }
}

@Composable
private fun TemplatePreviewCard(
    template: TemplateItem,
    onUse: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 220.dp, height = 210.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(18.dp)),
        color = CardBackground
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                AsyncImage(
                    model = template.previewUrl,
                    contentDescription = template.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .align(Alignment.TopStart),
                    color = IndigoAccent.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = template.category,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(10.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = template.description,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = TextSecondary,
                        maxLines = 2
                    )
                }

                Button(
                    onClick = onUse,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoAccent.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Use Template ✨",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = IndigoAccent
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun CoinsBanner(
    coins: Int,
    onWallet: () -> Unit,
    onAdmin: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        borderColor = AmberAccent.copy(alpha = 0.4f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🪙", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Coin Economy Wallet",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Balance: $coins AI Coins • Free rewards ready",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberAccent
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onWallet,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberAccent),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Wallet 🪙",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    )
                }

                IconButton(
                    onClick = onAdmin,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SurfaceDark)
                        .border(1.dp, CardBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Admin",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
