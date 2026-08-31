package com.example.ui.navigation

import android.app.Application
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.PreferencesManager
import com.example.data.model.GenerationEntity
import com.example.data.model.GenerationType
import com.example.data.model.TemplateItem
import com.example.data.repository.GenerationRepository
import com.example.ui.components.BottomNavBar
import com.example.ui.components.CreateBottomSheet
import com.example.ui.components.TopHeader
import com.example.ui.components.WelcomeBonusDialog
import com.example.ui.screens.admin.AdminPanelScreen
import com.example.ui.screens.editor.ImageEditorScreen
import com.example.ui.screens.history.HistoryScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.image.ImageGeneratorScreen
import com.example.ui.screens.pricing.PricingScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.project.ProjectBuilderScreen
import com.example.ui.screens.templates.TemplatesScreen
import com.example.ui.screens.video.VideoGeneratorScreen
import com.example.ui.screens.voice.VoiceGeneratorScreen
import com.example.ui.screens.wallet.WalletScreen
import com.example.ui.theme.SpaceBlack
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val repository = remember { GenerationRepository(context) }
    val prefsManager = remember { PreferencesManager(context) }

    val generations by repository.allGenerations.collectAsState(initial = emptyList())
    val totalCount by repository.totalCount.collectAsState(initial = 0)
    val imageCount by repository.imageCount.collectAsState(initial = 0)
    val videoCount by repository.videoCount.collectAsState(initial = 0)
    val voiceCount by repository.voiceCount.collectAsState(initial = 0)
    val projectCount by repository.projectCount.collectAsState(initial = 0)

    val coinBalance by prefsManager.coinBalance.collectAsState()
    val userProfile by prefsManager.userProfile.collectAsState()

    var showCreateSheet by remember { mutableStateOf(false) }
    var showWelcomeBonusDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Trigger welcome bonus grant on initial launch
        val granted = repository.checkAndGrantWelcomeBonus()
        if (granted) {
            showWelcomeBonusDialog = true
        }
    }

    // Inter-screen navigation parameters
    var templatePromptForImage by remember { mutableStateOf("") }
    var templateStyleForImage by remember { mutableStateOf("Photorealistic") }
    var templateAspectForImage by remember { mutableStateOf("1:1") }

    var editorSourceImageUrl by remember { mutableStateOf<String?>(null) }
    var videoSourceImageUrl by remember { mutableStateOf<String?>(null) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    val isTopLevelScreen = currentRoute in listOf("home", "templates", "history", "profile")

    Scaffold(
        topBar = {
            if (isTopLevelScreen) {
                TopHeader(
                    coins = coinBalance,
                    userAvatar = userProfile.avatarUrl,
                    onCoinsClick = { navController.navigate("wallet") },
                    onNotificationsClick = {
                        Toast.makeText(context, "All AI models & Coin Economy are operational ⚡", Toast.LENGTH_SHORT).show()
                    },
                    onProfileClick = { navController.navigate("profile") },
                    onAdminClick = { navController.navigate("admin") }
                )
            }
        },
        bottomBar = {
            if (isTopLevelScreen) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onCreateClick = { showCreateSheet = true }
                )
            }
        },
        containerColor = SpaceBlack
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Home Dashboard
            composable("home") {
                HomeScreen(
                    coins = coinBalance,
                    recentGenerations = generations,
                    onNavigate = { route -> navController.navigate(route) },
                    onUseTemplate = { template ->
                        when (template.type) {
                            GenerationType.IMAGE -> {
                                templatePromptForImage = template.prompt
                                templateStyleForImage = template.style ?: "Photorealistic"
                                templateAspectForImage = template.aspectRatio ?: "1:1"
                                navController.navigate("image_gen")
                            }
                            GenerationType.VIDEO -> {
                                navController.navigate("video_gen")
                            }
                            GenerationType.PROJECT -> {
                                navController.navigate("project_builder")
                            }
                            else -> navController.navigate("image_gen")
                        }
                    },
                    onPreviewGeneration = { gen ->
                        when (gen.type) {
                            GenerationType.IMAGE, GenerationType.IMAGE_EDIT -> {
                                editorSourceImageUrl = gen.outputUrl
                                navController.navigate("image_edit")
                            }
                            GenerationType.VIDEO, GenerationType.IMAGE_TO_VIDEO -> {
                                navController.navigate("video_gen")
                            }
                            GenerationType.VOICE -> {
                                navController.navigate("voice_gen")
                            }
                            GenerationType.PROJECT -> {
                                navController.navigate("project_builder")
                            }
                            else -> navController.navigate("image_gen")
                        }
                    }
                )
            }

            // 2. Templates Gallery
            composable("templates") {
                TemplatesScreen(
                    onUseTemplate = { template ->
                        when (template.type) {
                            GenerationType.IMAGE -> {
                                templatePromptForImage = template.prompt
                                templateStyleForImage = template.style ?: "Photorealistic"
                                templateAspectForImage = template.aspectRatio ?: "1:1"
                                navController.navigate("image_gen")
                            }
                            GenerationType.VIDEO -> {
                                navController.navigate("video_gen")
                            }
                            GenerationType.PROJECT -> {
                                navController.navigate("project_builder")
                            }
                            else -> navController.navigate("image_gen")
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 3. History
            composable("history") {
                HistoryScreen(
                    generations = generations,
                    onToggleFavorite = { id, current ->
                        scope.launch { repository.toggleFavorite(id, current) }
                    },
                    onDelete = { id ->
                        scope.launch { repository.deleteGeneration(id) }
                    },
                    onReusePrompt = { gen ->
                        when (gen.type) {
                            GenerationType.IMAGE, GenerationType.IMAGE_EDIT -> {
                                templatePromptForImage = gen.prompt
                                navController.navigate("image_gen")
                            }
                            GenerationType.VIDEO, GenerationType.IMAGE_TO_VIDEO -> {
                                navController.navigate("video_gen")
                            }
                            GenerationType.VOICE -> {
                                navController.navigate("voice_gen")
                            }
                            GenerationType.PROJECT -> {
                                navController.navigate("project_builder")
                            }
                            else -> navController.navigate("image_gen")
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 4. Profile
            composable("profile") {
                ProfileScreen(
                    userProfile = userProfile,
                    coins = coinBalance,
                    totalGenerations = totalCount,
                    imageCount = imageCount,
                    videoCount = videoCount,
                    voiceCount = voiceCount,
                    projectCount = projectCount,
                    onUpdateProfile = { name, email ->
                        prefsManager.updateUserProfile(name, email, userProfile.phone, userProfile.plan)
                    },
                    onNavigateToWallet = { navController.navigate("wallet") },
                    onNavigateToPricing = { navController.navigate("pricing") },
                    onNavigateToAdmin = { navController.navigate("admin") },
                    onBack = { navController.popBackStack() }
                )
            }

            // 5. Image Generator
            composable("image_gen") {
                ImageGeneratorScreen(
                    initialPrompt = templatePromptForImage,
                    initialStyle = templateStyleForImage,
                    initialAspectRatio = templateAspectForImage,
                    onGenerate = { p, ar, st, q, count ->
                        repository.generateImage(p, ar, st, q, count)
                    },
                    onEnhancePrompt = { p ->
                        repository.enhancePrompt(p, "image")
                    },
                    onEditInImageEditor = { gen ->
                        editorSourceImageUrl = gen.outputUrl
                        navController.navigate("image_edit")
                    },
                    onCreateVideoFromImage = { gen ->
                        videoSourceImageUrl = gen.outputUrl
                        navController.navigate("img_to_video")
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 6. Image Editor
            composable("image_edit") {
                ImageEditorScreen(
                    initialImageUrl = editorSourceImageUrl,
                    onEditImage = { b64, mime, instruction ->
                        repository.editImage(b64, mime, instruction)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 7. Video Generator (Text to Video)
            composable("video_gen") {
                VideoGeneratorScreen(
                    initialImageUrl = null,
                    isImageToVideoDefault = false,
                    onGenerateVideo = { p, ar, st, srcImg ->
                        repository.generateVideo(p, ar, st, srcImg)
                    },
                    onEnhancePrompt = { p ->
                        repository.enhancePrompt(p, "video")
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 8. Image to Video Studio
            composable("img_to_video") {
                VideoGeneratorScreen(
                    initialImageUrl = videoSourceImageUrl,
                    isImageToVideoDefault = true,
                    onGenerateVideo = { p, ar, st, srcImg ->
                        repository.generateVideo(p, ar, st, srcImg)
                    },
                    onEnhancePrompt = { p ->
                        repository.enhancePrompt(p, "video")
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 9. Voice Generator
            composable("voice_gen") {
                VoiceGeneratorScreen(
                    onGenerateVoice = { text, lang, voice, style, speed, dir ->
                        repository.generateVoice(text, lang, voice, style, speed, dir)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 10. Project Builder
            composable("project_builder") {
                ProjectBuilderScreen(
                    onGenerateProject = { prompt, type, existing ->
                        repository.generateProject(prompt, type, existing)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 11. AI Coin Wallet & Rewards Screen
            composable("wallet") {
                WalletScreen(
                    repository = repository,
                    prefsManager = prefsManager,
                    onBack = { navController.popBackStack() },
                    onNavigateToCreate = { navController.navigate("home") }
                )
            }

            // 12. Pricing & Plans
            composable("pricing") {
                PricingScreen(
                    currentPlan = userProfile.plan,
                    onSelectPlan = { plan, bonusCoins ->
                        prefsManager.updateUserProfile(userProfile.name, userProfile.email, userProfile.phone, plan)
                        if (bonusCoins > 0) {
                            prefsManager.addCoins(bonusCoins, isBonus = true)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 13. Admin Panel
            composable("admin") {
                AdminPanelScreen(
                    currentCoins = coinBalance,
                    onGrantCoins = { amount ->
                        scope.launch {
                            repository.grantAdminCoins(amount, "Admin Quota Grant")
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }

    // Welcome 1,000 Free AI Coins Bonus Dialog
    if (showWelcomeBonusDialog) {
        WelcomeBonusDialog(
            bonusCoins = 1000,
            onDismiss = { showWelcomeBonusDialog = false },
            onExploreStudios = {
                showWelcomeBonusDialog = false
                navController.navigate("image_gen")
            }
        )
    }

    // Modal Create Bottom Sheet
    if (showCreateSheet) {
        CreateBottomSheet(
            onDismiss = { showCreateSheet = false },
            onSelectTool = { route ->
                navController.navigate(route)
            }
        )
    }
}
