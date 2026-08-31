package com.example.ui.screens.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.AiModelConfig
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun AdminPanelScreen(
    currentCoins: Int,
    onGrantCoins: (Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedTextModel by remember { mutableStateOf(AiModelConfig.DEFAULT_TEXT_MODEL) }
    var selectedImageModel by remember { mutableStateOf(AiModelConfig.DEFAULT_IMAGE_MODEL) }
    var selectedVideoModel by remember { mutableStateOf(AiModelConfig.DEFAULT_VIDEO_MODEL) }
    var selectedVoiceModel by remember { mutableStateOf(AiModelConfig.DEFAULT_VOICE_MODEL) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
    ) {
        // Header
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
                    text = "Studio Control Center",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "System Administration, Model Routing & AI Coin Economy",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanAccent
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Server Telemetry
            GlassCard(borderColor = CardBorderGlow) {
                Text(
                    text = "System Health & Engine Telemetry",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMetric("API Engine", "Operational", CyanAccent, Modifier.weight(1f))
                    AdminMetric("GPU Latency", "42ms (Fast)", EmeraldAccent, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMetric("Active Pipelines", "6 Studios", VioletAccent, Modifier.weight(1f))
                    AdminMetric("Economy Ledger", "Active (Room DB)", AmberAccent, Modifier.weight(1f))
                }
            }

            // Quick AI Coin Management
            GlassCard(borderColor = AmberAccent.copy(alpha = 0.5f)) {
                Text(
                    text = "AI Coins Quota Management",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Current User Balance: 🪙 $currentCoins AI Coins",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmberAccent
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onGrantCoins(500)
                            Toast.makeText(context, "+500 AI Coins granted!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberAccent),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+500 Coins", color = androidx.compose.ui.graphics.Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            onGrantCoins(1000)
                            Toast.makeText(context, "+1,000 AI Coins granted!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+1,000 Coins", color = androidx.compose.ui.graphics.Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Active AI Models Configuration
            GlassCard(borderColor = IndigoAccent.copy(alpha = 0.5f)) {
                Text(
                    text = "AI Model Engine Routing",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                ModelConfigRow("Text & Architecture", selectedTextModel)
                Divider(color = CardBorder, modifier = Modifier.padding(vertical = 8.dp))
                ModelConfigRow("Image Synthesis", selectedImageModel)
                Divider(color = CardBorder, modifier = Modifier.padding(vertical = 8.dp))
                ModelConfigRow("Video Engine", selectedVideoModel)
                Divider(color = CardBorder, modifier = Modifier.padding(vertical = 8.dp))
                ModelConfigRow("Neural TTS Voice", selectedVoiceModel)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun AdminMetric(label: String, value: String, accentColor: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .border(1.dp, CardBorder, RoundedCornerShape(10.dp)),
        color = SurfaceDark,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = accentColor)
        }
    }
}

@Composable
private fun ModelConfigRow(label: String, model: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
            Text(text = model, style = MaterialTheme.typography.labelSmall, color = CyanAccent)
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = EmeraldAccent.copy(alpha = 0.15f)
        ) {
            Text(
                text = "ACTIVE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp, color = EmeraldAccent),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
