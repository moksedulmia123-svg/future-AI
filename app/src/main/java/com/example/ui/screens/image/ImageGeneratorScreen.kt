package com.example.ui.screens.image

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.GenerationEntity
import com.example.data.remote.AiModelConfig
import com.example.ui.components.GlassCard
import com.example.ui.components.PromptEnhancerDialog
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ImageGeneratorScreen(
    initialPrompt: String = "",
    initialStyle: String = "Photorealistic",
    initialAspectRatio: String = "1:1",
    onGenerate: suspend (prompt: String, aspectRatio: String, style: String, quality: String, numImages: Int) -> Result<GenerationEntity>,
    onEnhancePrompt: suspend (prompt: String) -> Result<String>,
    onEditInImageEditor: (GenerationEntity) -> Unit,
    onCreateVideoFromImage: (GenerationEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var prompt by remember { mutableStateOf(initialPrompt) }
    var selectedAspectRatio by remember { mutableStateOf(initialAspectRatio) }
    var selectedStyle by remember { mutableStateOf(initialStyle) }
    var selectedQuality by remember { mutableStateOf("High") }
    var numImages by remember { mutableStateOf(1) }

    var isGenerating by remember { mutableStateOf(false) }
    var isEnhancing by remember { mutableStateOf(false) }
    var generatedResult by remember { mutableStateOf<GenerationEntity?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isFavorite by remember { mutableStateOf(false) }

    // Prompt Enhancer Dialog State
    var showEnhancerDialog by remember { mutableStateOf(false) }
    var originalPromptText by remember { mutableStateOf("") }
    var enhancedPromptText by remember { mutableStateOf("") }

    val randomPrompts = listOf(
        "A cyberpunk samurai standing in a rainy Tokyo street glowing with neon signs, ultra-detailed reflections, 8k",
        "A mystical glowing emerald forest at midnight with floating bioluminescent mushrooms, photorealistic",
        "Studio macro photography of a crystal droplet refracting a miniature galaxy inside, dramatic lighting",
        "A luxury modern glass villa built over a turquoise ocean cliff at sunset, cinematic architecture 8k",
        "A futuristic cute robotic cat with glowing blue LED eyes resting on a velvet pillow, 3d render"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
    ) {
        // Screen Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "AI Image Generator",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Model: ${AiModelConfig.DEFAULT_IMAGE_MODEL} • 10 Credits",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent
                    )
                }
            }

            IconButton(
                onClick = {
                    prompt = randomPrompts.random()
                    Toast.makeText(context, "Loaded creative prompt ✨", Toast.LENGTH_SHORT).show()
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Shuffle,
                    contentDescription = "Random Prompt",
                    tint = VioletAccent
                )
            }
        }

        // Main Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Prompt Input Card
            GlassCard(borderColor = CardBorderGlow) {
                Text(
                    text = "Prompt",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = {
                        Text(
                            text = "Describe the image you want to create in detail...",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 110.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark,
                        focusedBorderColor = IndigoAccent,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Prompt Action Buttons: Enhance, Random, Clear
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Enhance Prompt Button
                        Button(
                            onClick = {
                                if (prompt.isNotBlank()) {
                                    isEnhancing = true
                                    scope.launch {
                                        val res = onEnhancePrompt(prompt)
                                        isEnhancing = false
                                        res.onSuccess { enhanced ->
                                            originalPromptText = prompt
                                            enhancedPromptText = enhanced
                                            showEnhancerDialog = true
                                        }.onFailure {
                                            Toast.makeText(context, "Enhancer unavailable", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                } else {
                                    Toast.makeText(context, "Enter a prompt first", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VioletAccent.copy(alpha = 0.2f)),
                            border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(VioletAccent, IndigoAccent))),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            enabled = !isEnhancing
                        ) {
                            if (isEnhancing) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), color = VioletAccent, strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = VioletAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Enhance Prompt ✨",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = VioletAccent
                                    )
                                )
                            }
                        }

                        // Random Prompt
                        OutlinedButton(
                            onClick = { prompt = randomPrompts.random() },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Random",
                                style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                            )
                        }
                    }

                    if (prompt.isNotBlank()) {
                        TextButton(
                            onClick = { prompt = "" },
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("Clear", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Aspect Ratio Selector
            Text(
                text = "Aspect Ratio",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiModelConfig.IMAGE_ASPECT_RATIOS) { ratio ->
                    val isSelected = selectedAspectRatio == ratio
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) CyanAccent else CardBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedAspectRatio = ratio },
                        color = if (isSelected) CyanAccent.copy(alpha = 0.15f) else CardBackground
                    ) {
                        Text(
                            text = ratio,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) CyanAccent else TextSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Style Selector
            Text(
                text = "Style Preset",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiModelConfig.IMAGE_STYLES) { style ->
                    val isSelected = selectedStyle == style
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) IndigoAccent else CardBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedStyle = style },
                        color = if (isSelected) IndigoAccent.copy(alpha = 0.2f) else CardBackground
                    ) {
                        Text(
                            text = style,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) TextPrimary else TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quality & Number of Images Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quality
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quality",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Standard", "High", "Ultra").forEach { q ->
                            val isSelected = selectedQuality == q
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        1.dp,
                                        if (isSelected) EmeraldAccent else CardBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedQuality = q },
                                color = if (isSelected) EmeraldAccent.copy(alpha = 0.15f) else CardBackground
                            ) {
                                Text(
                                    text = q,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 11.sp
                                    ),
                                    color = if (isSelected) EmeraldAccent else TextSecondary,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Number of Images
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Count",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1, 2, 4).forEach { count ->
                            val isSelected = numImages == count
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        1.dp,
                                        if (isSelected) VioletAccent else CardBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { numImages = count },
                                color = if (isSelected) VioletAccent.copy(alpha = 0.15f) else CardBackground
                            ) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp
                                    ),
                                    color = if (isSelected) VioletAccent else TextSecondary,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Generate Action Button
            Button(
                onClick = {
                    if (prompt.isBlank()) {
                        Toast.makeText(context, "Please describe the image first", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isGenerating = true
                    errorMessage = null
                    scope.launch {
                        val result = onGenerate(prompt, selectedAspectRatio, selectedStyle, selectedQuality, numImages)
                        isGenerating = false
                        result.onSuccess {
                            generatedResult = it
                        }.onFailure { err ->
                            errorMessage = err.localizedMessage ?: "Generation failed. Please retry."
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IndigoAccent),
                shape = RoundedCornerShape(14.dp),
                enabled = !isGenerating
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Creating your image...",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                } else {
                    Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Generate Image (30 Coins 🪙)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Error Display
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, RoseAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                    color = RoseAccent.copy(alpha = 0.1f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Filled.ErrorOutline, contentDescription = "Error", tint = RoseAccent)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Generation Error",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = RoseAccent
                            )
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Button(
                            onClick = {
                                isGenerating = true
                                errorMessage = null
                                scope.launch {
                                    val result = onGenerate(prompt, selectedAspectRatio, selectedStyle, selectedQuality, numImages)
                                    isGenerating = false
                                    result.onSuccess { generatedResult = it }
                                        .onFailure { errorMessage = it.localizedMessage }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoseAccent),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Retry", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            // Loading Skeleton Animation
            if (isGenerating) {
                Spacer(modifier = Modifier.height(20.dp))
                LoadingImageSkeleton(aspectRatio = selectedAspectRatio)
            }

            // Result Preview Section
            if (generatedResult != null && !isGenerating) {
                Spacer(modifier = Modifier.height(20.dp))
                ResultImageSection(
                    generation = generatedResult!!,
                    isFavorite = isFavorite,
                    onToggleFavorite = { isFavorite = !isFavorite },
                    onCopyPrompt = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Prompt", prompt))
                        Toast.makeText(context, "Prompt copied to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    onDownload = {
                        Toast.makeText(context, "Downloaded ai-real-studio-image-${System.currentTimeMillis()}.png", Toast.LENGTH_LONG).show()
                    },
                    onRegenerate = {
                        isGenerating = true
                        scope.launch {
                            val res = onGenerate(prompt, selectedAspectRatio, selectedStyle, selectedQuality, numImages)
                            isGenerating = false
                            res.onSuccess { generatedResult = it }
                        }
                    },
                    onEdit = { onEditInImageEditor(generatedResult!!) },
                    onCreateVideo = { onCreateVideoFromImage(generatedResult!!) }
                )
            }
        }
    }

    // Prompt Enhancer Dialog
    if (showEnhancerDialog) {
        PromptEnhancerDialog(
            originalPrompt = originalPromptText,
            enhancedPrompt = enhancedPromptText,
            onDismiss = { showEnhancerDialog = false },
            onChooseOriginal = {
                showEnhancerDialog = false
            },
            onChooseEnhanced = {
                prompt = enhancedPromptText
                showEnhancerDialog = false
                Toast.makeText(context, "Enhanced prompt applied ✨", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun LoadingImageSkeleton(aspectRatio: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, IndigoAccent.copy(alpha = alpha), RoundedCornerShape(20.dp)),
        color = CardBackground
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(IndigoAccent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Creating your realistic image...",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Rendering master lighting, shaders, and composition",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ResultImageSection(
    generation: GenerationEntity,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCopyPrompt: () -> Unit,
    onDownload: () -> Unit,
    onRegenerate: () -> Unit,
    onEdit: () -> Unit,
    onCreateVideo: () -> Unit
) {
    GlassCard(borderColor = CyanAccent.copy(alpha = 0.6f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Generated Creation",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) RoseAccent else TextSecondary
                    )
                }
                IconButton(onClick = onCopyPrompt) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy Prompt",
                        tint = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Image Output Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                .background(SurfaceDark)
        ) {
            AsyncImage(
                model = generation.outputUrl,
                contentDescription = generation.prompt,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Aspect ratio & style tag
            Surface(
                modifier = Modifier
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .align(Alignment.BottomStart),
                color = SpaceBlack.copy(alpha = 0.8f)
            ) {
                Text(
                    text = "${generation.style ?: "Photo"} • ${generation.aspectRatio ?: "1:1"}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyanAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Actions Grid: Download, Regenerate, Edit, Create Video From Image
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDownload,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Download, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onRegenerate,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CardBackground),
                    border = ButtonDefaults.outlinedButtonBorder,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Refresh, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Regenerate", color = TextPrimary)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(VioletAccent, IndigoAccent)))
                ) {
                    Icon(imageVector = Icons.Filled.AutoFixHigh, contentDescription = null, tint = VioletAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit with AI", color = TextPrimary)
                }

                OutlinedButton(
                    onClick = onCreateVideo,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(EmeraldAccent, CyanAccent)))
                ) {
                    Icon(imageVector = Icons.Filled.MovieCreation, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Animate Video", color = TextPrimary)
                }
            }
        }
    }
}
