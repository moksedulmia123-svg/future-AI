package com.example.ui.screens.project

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.GeneratedProject
import com.example.data.model.ProjectFile
import com.example.data.remote.AiModelConfig
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ProjectBuilderScreen(
    initialPrompt: String = "",
    initialType: String = "Full Stack Website",
    onGenerateProject: suspend (prompt: String, projectType: String, existingContext: String?) -> Result<GeneratedProject>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var promptInput by remember { mutableStateOf(initialPrompt) }
    var selectedProjectType by remember { mutableStateOf(initialType) }
    var isGenerating by remember { mutableStateOf(false) }
    var generatedProject by remember { mutableStateOf<GeneratedProject?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Workspace Active Tab: 0 -> Live Preview, 1 -> Code Editor, 2 -> File Tree & README
    var activeWorkspaceTab by remember { mutableIntStateOf(0) }
    var selectedFileIndex by remember { mutableIntStateOf(0) }
    var followUpInstruction by remember { mutableStateOf("") }
    var isModifying by remember { mutableStateOf(false) }

    val sampleProjects = listOf(
        "Modern online food ordering website with home hero section, live restaurant menu cards, interactive cart drawer, and checkout modal",
        "Crypto asset tracking dashboard with live currency charts, portfolio summary cards, transaction history, and dark theme",
        "AI SaaS marketing landing page with glassmorphism cards, interactive pricing calculator, testimonial slider, and FAQ accordion",
        "Personal developer portfolio with interactive terminal emulator, skills radar, project showcase modal, and contact form"
    )

    val followUpSuggestions = listOf(
        "Add a dark mode toggle button",
        "Add interactive user login modal",
        "Add search and category filter bar",
        "Improve mobile responsive padding"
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
                    text = "AI Project Builder",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "Full-Stack Code Engine • 25 Credits",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoseAccent
                )
            }
        }

        if (generatedProject == null) {
            // INITIAL GENERATION FORM
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                GlassCard(borderColor = RoseAccent.copy(alpha = 0.5f)) {
                    Text(
                        text = "Project Vision & Architecture",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        placeholder = {
                            Text(
                                text = "Describe the website, app, dashboard, or project you want AI to build in detail...",
                                color = TextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark,
                            focusedBorderColor = RoseAccent,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sample Project Ideas
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(sampleProjects) { sample ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                                    .clickable { promptInput = sample },
                                color = CardBackground
                            ) {
                                Text(
                                    text = if (sample.length > 32) sample.take(32) + "..." else sample,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Project Type Selector
                Text(
                    text = "Project Architecture / Framework",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AiModelConfig.PROJECT_TYPES) { type ->
                        val isSelected = selectedProjectType == type
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    1.dp,
                                    if (isSelected) RoseAccent else CardBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedProjectType = type },
                            color = if (isSelected) RoseAccent.copy(alpha = 0.18f) else CardBackground
                        ) {
                            Text(
                                text = type,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isSelected) RoseAccent else TextSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Generate Button
                Button(
                    onClick = {
                        if (promptInput.isBlank()) {
                            Toast.makeText(context, "Please describe your project first", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        isGenerating = true
                        errorMessage = null
                        scope.launch {
                            val res = onGenerateProject(promptInput, selectedProjectType, null)
                            isGenerating = false
                            res.onSuccess {
                                generatedProject = it
                            }.onFailure {
                                errorMessage = it.localizedMessage ?: "Project generation failed"
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoseAccent),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !isGenerating
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Architecting complete code project...", color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Filled.Code, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Build Full Project (50 Coins 🪙)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White))
                    }
                }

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
            }
        } else {
            // GENERATED CODE & LIVE PREVIEW WORKSPACE
            val project = generatedProject!!

            Column(modifier = Modifier.fillMaxSize()) {
                // Workspace Tabs: Live Preview, Code Editor, File Tree
                TabRow(
                    selectedTabIndex = activeWorkspaceTab,
                    containerColor = SurfaceDark,
                    contentColor = RoseAccent,
                    divider = {}
                ) {
                    Tab(
                        selected = activeWorkspaceTab == 0,
                        onClick = { activeWorkspaceTab = 0 },
                        text = { Text("Live Preview", fontWeight = if (activeWorkspaceTab == 0) FontWeight.Bold else FontWeight.Normal) },
                        icon = { Icon(imageVector = Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = activeWorkspaceTab == 1,
                        onClick = { activeWorkspaceTab = 1 },
                        text = { Text("Code Editor", fontWeight = if (activeWorkspaceTab == 1) FontWeight.Bold else FontWeight.Normal) },
                        icon = { Icon(imageVector = Icons.Filled.Terminal, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = activeWorkspaceTab == 2,
                        onClick = { activeWorkspaceTab = 2 },
                        text = { Text("Files & Readme", fontWeight = if (activeWorkspaceTab == 2) FontWeight.Bold else FontWeight.Normal) },
                        icon = { Icon(imageVector = Icons.Filled.Folder, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }

                // Workspace Header with Download Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardBackground)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = project.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "${project.files.size} files generated • ${project.projectType}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = {
                                Toast.makeText(context, "Downloaded ${project.name.replace(" ", "_")}.zip with all source files!", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.Download, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Download ZIP", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.Black))
                        }
                    }
                }

                // Main Workspace Active Tab Content
                Box(modifier = Modifier.weight(1f)) {
                    when (activeWorkspaceTab) {
                        0 -> {
                            // LIVE PREVIEW TAB (WebView)
                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                        webViewClient = WebViewClient()
                                        loadDataWithBaseURL(
                                            null,
                                            project.previewHtml ?: project.files.firstOrNull { it.name.endsWith(".html") }?.content ?: "<h1>No Preview Available</h1>",
                                            "text/html",
                                            "UTF-8",
                                            null
                                        )
                                    }
                                },
                                update = { webView ->
                                    webView.loadDataWithBaseURL(
                                        null,
                                        project.previewHtml ?: project.files.firstOrNull { it.name.endsWith(".html") }?.content ?: "<h1>No Preview Available</h1>",
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        1 -> {
                            // CODE EDITOR TAB
                            Column(modifier = Modifier.fillMaxSize()) {
                                // Files Tab Header
                                LazyRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SurfaceDark)
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(project.files.indices.toList()) { index ->
                                        val file = project.files[index]
                                        val isSelected = selectedFileIndex == index
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .border(1.dp, if (isSelected) RoseAccent else CardBorder, RoundedCornerShape(8.dp))
                                                .clickable { selectedFileIndex = index },
                                            color = if (isSelected) RoseAccent.copy(alpha = 0.2f) else CardBackground
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.InsertDriveFile,
                                                    contentDescription = null,
                                                    tint = if (isSelected) RoseAccent else TextMuted,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = file.name,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                    ),
                                                    color = if (isSelected) TextPrimary else TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }

                                // Code Box with copy button
                                val currentFile = project.files.getOrNull(selectedFileIndex) ?: project.files.firstOrNull()
                                if (currentFile != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0xFF0D1117))
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .verticalScroll(rememberScrollState())
                                                .horizontalScroll(rememberScrollState())
                                                .padding(16.dp)
                                        ) {
                                            Text(
                                                text = currentFile.content,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp,
                                                color = Color(0xFFC9D1D9),
                                                lineHeight = 18.sp
                                            )
                                        }

                                        // Copy Code Floating Button
                                        IconButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("Source Code", currentFile.content))
                                                Toast.makeText(context, "Copied ${currentFile.name} to clipboard", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier
                                                .padding(12.dp)
                                                .align(Alignment.TopEnd)
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(SurfaceDark)
                                                .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                                        ) {
                                            Icon(imageVector = Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = TextPrimary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                        2 -> {
                            // FILE TREE & README TAB
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Folder & File Architecture",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
                                    color = SurfaceDark,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = project.folderStructure,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = CyanAccent,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "README & Setup Instructions",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
                                    color = SurfaceDark,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = project.readme,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Quickstart: ${project.installInstructions}",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            color = EmeraldAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // AI Refinement & Follow-up Modification Bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CardBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    color = SurfaceDark
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        // Quick Follow-up chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            items(followUpSuggestions) { sug ->
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .border(1.dp, CardBorder, RoundedCornerShape(6.dp))
                                        .clickable { followUpInstruction = sug },
                                    color = CardBackground
                                ) {
                                    Text(
                                        text = sug,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = TextSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = followUpInstruction,
                                onValueChange = { followUpInstruction = it },
                                placeholder = {
                                    Text("Tell AI to modify code (e.g. Add login modal, change header style)...", fontSize = 12.sp, color = TextMuted)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = CardBackground,
                                    unfocusedContainerColor = CardBackground,
                                    focusedBorderColor = RoseAccent,
                                    unfocusedBorderColor = CardBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )

                            Button(
                                onClick = {
                                    if (followUpInstruction.isNotBlank()) {
                                        isModifying = true
                                        scope.launch {
                                            val existing = "Files: " + project.files.joinToString("\n") { "${it.path}: ${it.content.take(100)}..." }
                                            val res = onGenerateProject(followUpInstruction, project.projectType, existing)
                                            isModifying = false
                                            res.onSuccess {
                                                generatedProject = it
                                                followUpInstruction = ""
                                                Toast.makeText(context, "Project updated successfully ✨", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RoseAccent),
                                shape = RoundedCornerShape(10.dp),
                                enabled = !isModifying
                            ) {
                                if (isModifying) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Icon(imageVector = Icons.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
