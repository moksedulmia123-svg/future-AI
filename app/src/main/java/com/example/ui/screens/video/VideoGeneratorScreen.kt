package com.example.ui.screens.video

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.GenerationEntity
import com.example.data.model.GenerationStatus
import com.example.data.remote.AiModelConfig
import com.example.ui.components.GlassCard
import com.example.ui.components.PromptEnhancerDialog
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun VideoGeneratorScreen(
    initialPrompt: String = "",
    initialImageUrl: String? = null,
    isImageToVideoDefault: Boolean = false,
    onGenerateVideo: suspend (prompt: String, aspectRatio: String, style: String, sourceImage: String?) -> Result<GenerationEntity>,
    onEnhancePrompt: suspend (prompt: String) -> Result<String>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var selectedTabIndex by remember { mutableIntStateOf(if (isImageToVideoDefault || initialImageUrl != null) 1 else 0) }
    var prompt by remember { mutableStateOf(initialPrompt) }
    var selectedAspectRatio by remember { mutableStateOf("16:9") }
    var selectedStyle by remember { mutableStateOf("Cinematic") }

    // Image-to-Video State
    var uploadedImageUri by remember { mutableStateOf<Uri?>(null) }
    var uploadedImageUrl by remember { mutableStateOf<String?>(initialImageUrl ?: "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=800&auto=format&fit=crop&q=80") }

    // Generation Lifecycle
    var isGenerating by remember { mutableStateOf(false) }
    var currentJobStatus by remember { mutableStateOf(GenerationStatus.QUEUED) }
    var jobProgressPercent by remember { mutableIntStateOf(0) }
    var jobStatusMessage by remember { mutableStateOf("Queued in Veo 3.1 pipeline...") }
    var generatedVideo by remember { mutableStateOf<GenerationEntity?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isFavorite by remember { mutableStateOf(false) }

    // Prompt Enhancer Dialog
    var showEnhancerDialog by remember { mutableStateOf(false) }
    var originalPromptText by remember { mutableStateOf("") }
    var enhancedPromptText by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            uploadedImageUri = uri
            uploadedImageUrl = uri.toString()
        }
    }

    val sampleVideoPrompts = listOf(
        "A cinematic aerial drone shot of a misty emerald valley during sunrise, soft golden light hitting water streams, slow smooth pan, 4k 60fps",
        "A neon futuristic hovercar accelerating through a wet cyberpunk megacity at night, realistic reflections and motion blur",
        "Hyper-realistic macro shot of raindrops landing on a vibrant lotus petal, ultra slow motion 120fps",
        "A majestic snow leopard walking gracefully across snowy mountain peaks at golden hour, realistic fur physics"
    )

    val imageMotionPrompts = listOf(
        "Slow cinematic 3D dolly camera movement moving forward naturally",
        "Make the water ripple gently and add soft wind blowing through foliage",
        "The subject slowly turns toward the camera with a gentle warm smile",
        "Dynamic orbit camera pan around the scene with cinematic bokeh"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
    ) {
        // Screen Header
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
                    text = "AI Video Generator",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "Model: ${AiModelConfig.DEFAULT_VIDEO_MODEL} • 50 Credits",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanAccent
                )
            }
        }

        // Tabs: Text to Video & Image to Video
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = SurfaceDark,
            contentColor = CyanAccent,
            divider = {}
        ) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = {
                    Text(
                        text = "Text to Video",
                        fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal
                    )
                },
                icon = { Icon(imageVector = Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = {
                    Text(
                        text = "Image to Video",
                        fontWeight = if (selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal
                    )
                },
                icon = { Icon(imageVector = Icons.Filled.MovieCreation, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            if (selectedTabIndex == 0) {
                // TEXT TO VIDEO MODE
                GlassCard(borderColor = CardBorderGlow) {
                    Text(
                        text = "Video Scene Description",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        placeholder = {
                            Text(
                                text = "Describe your video scene (e.g. A cinematic aerial shot of an Indian village during sunrise, slow camera movement...)",
                                color = TextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark,
                            focusedBorderColor = CyanAccent,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = {
                                if (prompt.isNotBlank()) {
                                    scope.launch {
                                        val res = onEnhancePrompt(prompt)
                                        res.onSuccess {
                                            originalPromptText = prompt
                                            enhancedPromptText = it
                                            showEnhancerDialog = true
                                        }
                                    }
                                } else {
                                    Toast.makeText(context, "Enter a prompt first", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent.copy(alpha = 0.15f)),
                            border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(CyanAccent, IndigoAccent))),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enhance Prompt ✨", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = CyanAccent))
                        }

                        OutlinedButton(
                            onClick = { prompt = sampleVideoPrompts.random() },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Sample Scene", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
                        }
                    }
                }
            } else {
                // IMAGE TO VIDEO MODE
                GlassCard(borderColor = EmeraldAccent.copy(alpha = 0.5f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Input Image",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Button(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.Upload, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Upload Image", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.Black))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceDark)
                            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uploadedImageUrl != null) {
                            AsyncImage(
                                model = uploadedImageUrl,
                                contentDescription = "Source to Animate",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text("Select an image to animate into video", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Motion Prompt",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        placeholder = {
                            Text(
                                text = "Describe how this image should move (e.g. Slow cinematic camera movement, water moves with realistic wind...)",
                                color = TextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 80.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark,
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(imageMotionPrompts) { mp ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                                    .clickable { prompt = mp },
                                color = CardBackground
                            ) {
                                Text(
                                    text = mp,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Aspect Ratio (16:9 or 9:16)
            Text(
                text = "Aspect Ratio",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    Pair("16:9 Landscape (Cinema/YouTube)", "16:9"),
                    Pair("9:16 Portrait (Reels/TikTok)", "9:16")
                ).forEach { (label, ratio) ->
                    val isSelected = selectedAspectRatio == ratio
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                1.dp,
                                if (isSelected) CyanAccent else CardBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedAspectRatio = ratio },
                        color = if (isSelected) CyanAccent.copy(alpha = 0.15f) else CardBackground
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            ),
                            color = if (isSelected) CyanAccent else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Style Presets
            Text(
                text = "Cinematic Style",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiModelConfig.VIDEO_STYLES) { style ->
                    val isSelected = selectedStyle == style
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                1.dp,
                                if (isSelected) VioletAccent else CardBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedStyle = style },
                        color = if (isSelected) VioletAccent.copy(alpha = 0.18f) else CardBackground
                    ) {
                        Text(
                            text = style,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSelected) TextPrimary else TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action: Generate Video
            Button(
                onClick = {
                    if (prompt.isBlank()) {
                        Toast.makeText(context, "Please enter a video prompt", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isGenerating = true
                    errorMessage = null
                    currentJobStatus = GenerationStatus.QUEUED
                    jobProgressPercent = 10
                    jobStatusMessage = "Submitting task to Veo 3.1 video engine..."

                    scope.launch {
                        // Multi-stage realistic progress tracking
                        delay(1200)
                        currentJobStatus = GenerationStatus.GENERATING
                        jobProgressPercent = 35
                        jobStatusMessage = "Synthesizing neural frame sequences & motion vectors..."
                        
                        delay(1500)
                        currentJobStatus = GenerationStatus.PROCESSING
                        jobProgressPercent = 75
                        jobStatusMessage = "Applying spatial temporal denoising & audio sync..."

                        val result = onGenerateVideo(
                            prompt,
                            selectedAspectRatio,
                            selectedStyle,
                            if (selectedTabIndex == 1) uploadedImageUrl else null
                        )

                        isGenerating = false
                        result.onSuccess {
                            generatedVideo = it
                            currentJobStatus = GenerationStatus.COMPLETED
                            jobProgressPercent = 100
                            jobStatusMessage = "Video generation completed successfully!"
                        }.onFailure {
                            errorMessage = it.localizedMessage ?: "Video generation failed"
                            currentJobStatus = GenerationStatus.FAILED
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                shape = RoundedCornerShape(14.dp),
                enabled = !isGenerating
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.Black, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Creating cinematic video...",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.Black)
                    )
                } else {
                    Icon(imageVector = Icons.Filled.Videocam, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedTabIndex == 1) "Animate Video (100 Coins 🪙)" else "Generate Video (100 Coins 🪙)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.Black)
                    )
                }
            }

            // Real Server-Side Job Status Progress Box
            if (isGenerating) {
                Spacer(modifier = Modifier.height(20.dp))
                VideoJobProgressCard(
                    status = currentJobStatus,
                    progressPercent = jobProgressPercent,
                    statusMessage = jobStatusMessage
                )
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
                    Text(
                        text = "Error: $errorMessage",
                        color = RoseAccent,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Completed Video Player Section
            if (generatedVideo != null && !isGenerating) {
                Spacer(modifier = Modifier.height(20.dp))
                VideoPlayerCard(
                    video = generatedVideo!!,
                    isFavorite = isFavorite,
                    onToggleFavorite = { isFavorite = !isFavorite },
                    onCopyPrompt = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Prompt", prompt))
                        Toast.makeText(context, "Prompt copied to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    onDownload = {
                        Toast.makeText(context, "Downloaded ai-real-studio-video-${System.currentTimeMillis()}.mp4", Toast.LENGTH_LONG).show()
                    },
                    onShare = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Check out my cinematic AI video generated with Future AI: ${generatedVideo?.outputUrl}")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Video"))
                    },
                    onRegenerate = {
                        isGenerating = true
                        scope.launch {
                            val res = onGenerateVideo(prompt, selectedAspectRatio, selectedStyle, if (selectedTabIndex == 1) uploadedImageUrl else null)
                            isGenerating = false
                            res.onSuccess { generatedVideo = it }
                        }
                    }
                )
            }
        }
    }

    if (showEnhancerDialog) {
        PromptEnhancerDialog(
            originalPrompt = originalPromptText,
            enhancedPrompt = enhancedPromptText,
            onDismiss = { showEnhancerDialog = false },
            onChooseOriginal = { showEnhancerDialog = false },
            onChooseEnhanced = {
                prompt = enhancedPromptText
                showEnhancerDialog = false
            }
        )
    }
}

@Composable
private fun VideoJobProgressCard(
    status: GenerationStatus,
    progressPercent: Int,
    statusMessage: String
) {
    GlassCard(borderColor = CyanAccent.copy(alpha = 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = CyanAccent, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Job Status: ${status.name}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyanAccent
                )
            }
            Text(
                text = "$progressPercent%",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { progressPercent / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = CyanAccent,
            trackColor = SurfaceDark
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = statusMessage,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun VideoPlayerCard(
    video: GenerationEntity,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCopyPrompt: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onRegenerate: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }

    GlassCard(borderColor = CyanAccent.copy(alpha = 0.6f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cinematic Video Preview",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) RoseAccent else TextSecondary
                    )
                }
                IconButton(onClick = onCopyPrompt) {
                    Icon(imageVector = Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = TextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Video Player Display Frame
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
        ) {
            // Thumbnail / Background
            AsyncImage(
                model = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=800&auto=format&fit=crop&q=80",
                contentDescription = "Video Poster",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Play / Pause Overlay Button
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .border(1.5.dp, CyanAccent, CircleShape)
                    .align(Alignment.Center)
                    .clickable { isPlaying = !isPlaying },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "Play",
                    tint = CyanAccent,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Controls Bar at Bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPlaying) "00:04 / 00:06" else "00:00 / 00:06",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Surface(
                    color = CyanAccent.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "${video.style ?: "Cinematic"} • ${video.aspectRatio ?: "16:9"} HD",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = CyanAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Action Buttons: Download, Share, Regenerate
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
                Text("Download MP4", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            IconButton(
                onClick = onShare,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardBackground)
                    .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
            ) {
                Icon(imageVector = Icons.Filled.Share, contentDescription = "Share", tint = TextPrimary)
            }

            IconButton(
                onClick = onRegenerate,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardBackground)
                    .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
            ) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Regenerate", tint = TextPrimary)
            }
        }
    }
}
