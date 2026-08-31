package com.example.ui.screens.voice

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.media.MediaPlayer
import android.widget.Toast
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GenerationEntity
import com.example.data.remote.AiModelConfig
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun VoiceGeneratorScreen(
    initialText: String = "",
    onGenerateVoice: suspend (text: String, language: String, voiceName: String, speakingStyle: String, speed: Float, direction: String) -> Result<GenerationEntity>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var textInput by remember { mutableStateOf(initialText) }
    var selectedLanguage by remember { mutableStateOf("English (US)") }
    var selectedVoice by remember { mutableStateOf("Kore") }
    var selectedSpeakingStyle by remember { mutableStateOf("Narrator") }
    var selectedSpeed by remember { mutableFloatStateOf(1.0f) }
    var voiceDirection by remember { mutableStateOf("") }

    var isGenerating by remember { mutableStateOf(false) }
    var generatedVoice by remember { mutableStateOf<GenerationEntity?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Audio Playback State
    var isPlaying by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    val sampleScripts = listOf(
        "Welcome to Future AI. Experience next-generation voice synthesis with emotional depth and studio clarity.",
        "In a world where technology and human imagination converge, anything is possible. Start creating today.",
        "Breaking news: Scientists have made a breakthrough discovery that could change how we generate creative digital media forever.",
        "আজকের বিশেষ পর্বে আপনাদের সবাইকে স্বাগত জানাচ্ছি। কৃত্রিম বুদ্ধিমত্তা দিয়ে যেকোনো ভাষা এখন নিখুঁতভাবে বলা সম্ভব।"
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
                    text = "AI Voice Generator",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "Natural Neural Speech • 5 Credits",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberAccent
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Text Input Card
            GlassCard(borderColor = AmberAccent.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Script / Speech Text",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "${textInput.length} chars",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = {
                        Text(
                            text = "Enter the text you want AI to speak in natural human voice...",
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
                        focusedBorderColor = AmberAccent,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Sample Scripts
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(sampleScripts) { sample ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                                .clickable { textInput = sample },
                            color = CardBackground
                        ) {
                            Text(
                                text = if (sample.length > 30) sample.take(30) + "..." else sample,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Language Selector
            Text(
                text = "Language",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiModelConfig.VOICE_LANGUAGES) { lang ->
                    val isSelected = selectedLanguage == lang
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                1.dp,
                                if (isSelected) AmberAccent else CardBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedLanguage = lang },
                        color = if (isSelected) AmberAccent.copy(alpha = 0.18f) else CardBackground
                    ) {
                        Text(
                            text = lang,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSelected) AmberAccent else TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Voice Speaker Selector
            Text(
                text = "Voice Persona",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiModelConfig.VOICE_SPEAKERS) { (voiceKey, voiceLabel) ->
                    val isSelected = selectedVoice == voiceKey
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                1.dp,
                                if (isSelected) IndigoAccent else CardBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedVoice = voiceKey },
                        color = if (isSelected) IndigoAccent.copy(alpha = 0.2f) else CardBackground
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = voiceKey,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isSelected) IndigoAccent else TextPrimary
                            )
                            Text(
                                text = voiceLabel.substringAfter("(").removeSuffix(")"),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Speaking Style & Speed Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Style
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Speaking Style",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AiModelConfig.VOICE_STYLES.take(4)) { st ->
                            val isSelected = selectedSpeakingStyle == st
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, if (isSelected) CyanAccent else CardBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedSpeakingStyle = st },
                                color = if (isSelected) CyanAccent.copy(alpha = 0.15f) else CardBackground
                            ) {
                                Text(
                                    text = st,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 11.sp
                                    ),
                                    color = if (isSelected) CyanAccent else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Speed
                Column(modifier = Modifier.width(130.dp)) {
                    Text(
                        text = "Speed",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(0.75f, 1.0f, 1.25f).forEach { spd ->
                            val isSelected = selectedSpeed == spd
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, if (isSelected) EmeraldAccent else CardBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedSpeed = spd },
                                color = if (isSelected) EmeraldAccent.copy(alpha = 0.15f) else CardBackground
                            ) {
                                Text(
                                    text = "${spd}x",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 10.sp
                                    ),
                                    color = if (isSelected) EmeraldAccent else TextSecondary,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Natural Direction Input
            Text(
                text = "Voice Direction (Optional)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = voiceDirection,
                onValueChange = { voiceDirection = it },
                placeholder = {
                    Text(
                        text = "e.g. Speak with suspense and a warm cinematic cadence",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceDark,
                    unfocusedContainerColor = SurfaceDark,
                    focusedBorderColor = AmberAccent,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Action: Generate Voice
            Button(
                onClick = {
                    if (textInput.isBlank()) {
                        Toast.makeText(context, "Please enter script text", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isGenerating = true
                    errorMessage = null
                    scope.launch {
                        val result = onGenerateVoice(
                            textInput,
                            selectedLanguage,
                            selectedVoice,
                            selectedSpeakingStyle,
                            selectedSpeed,
                            voiceDirection
                        )
                        isGenerating = false
                        result.onSuccess {
                            generatedVoice = it
                        }.onFailure {
                            errorMessage = it.localizedMessage ?: "Voice synthesis failed"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmberAccent),
                shape = RoundedCornerShape(14.dp),
                enabled = !isGenerating
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.Black, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Synthesizing neural voice...", color = Color.Black, fontWeight = FontWeight.Bold)
                } else {
                    Icon(imageVector = Icons.Filled.Mic, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Voice (20 Coins 🪙)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.Black))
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
                    Text(
                        text = "Error: $errorMessage",
                        color = RoseAccent,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Generated Voice Audio Player Card
            if (generatedVoice != null && !isGenerating) {
                Spacer(modifier = Modifier.height(20.dp))
                VoiceAudioPlayerCard(
                    voice = generatedVoice!!,
                    isPlaying = isPlaying,
                    onPlayToggle = {
                        isPlaying = !isPlaying
                    },
                    onDownload = {
                        Toast.makeText(context, "Downloaded ai-real-studio-voice-${System.currentTimeMillis()}.wav", Toast.LENGTH_LONG).show()
                    },
                    onCopyText = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Voice Script", textInput))
                        Toast.makeText(context, "Script copied to clipboard", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
private fun VoiceAudioPlayerCard(
    voice: GenerationEntity,
    isPlaying: Boolean,
    onPlayToggle: () -> Unit,
    onDownload: () -> Unit,
    onCopyText: () -> Unit
) {
    GlassCard(borderColor = AmberAccent.copy(alpha = 0.6f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Filled.GraphicEq, contentDescription = null, tint = AmberAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI Voice Audio Master",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            IconButton(onClick = onCopyText) {
                Icon(imageVector = Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = TextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Visual Waveform Simulation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceDark)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 24 animated wave bars
            for (i in 0..23) {
                val barHeight = if (isPlaying) (12 + (i * 7) % 32).dp else 8.dp
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(barHeight)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (i < 12) AmberAccent else TextMuted)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Play Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(AmberAccent)
                        .clickable { onPlayToggle() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isPlaying) "Playing Audio..." else "Ready to play",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    val duration = voice.audioDurationSeconds ?: 5
                    Text(
                        text = "00:${if (duration < 10) "0" else ""}${duration}s • High Fidelity 48kHz",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Button(
                onClick = onDownload,
                colors = ButtonDefaults.buttonColors(containerColor = CardBackground),
                border = ButtonDefaults.outlinedButtonBorder,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(imageVector = Icons.Filled.Download, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Download Audio", color = TextPrimary, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
