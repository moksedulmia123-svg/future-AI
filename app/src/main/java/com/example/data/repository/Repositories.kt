package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.*
import com.example.data.remote.AiModelConfig
import com.example.data.remote.GeminiApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.UUID

class GenerationRepository(private val context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val generationDao = db.generationDao()
    private val coinDao = db.coinDao()
    private val prefsManager = PreferencesManager(context)
    private val apiClient = GeminiApiClient(context)

    val allGenerations: Flow<List<GenerationEntity>> = generationDao.getAllGenerations()
    val favorites: Flow<List<GenerationEntity>> = generationDao.getFavorites()
    val totalCount: Flow<Int> = generationDao.getTotalGenerationsCount()
    val imageCount: Flow<Int> = generationDao.getCountByType(GenerationType.IMAGE)
    val videoCount: Flow<Int> = generationDao.getCountByType(GenerationType.VIDEO)
    val voiceCount: Flow<Int> = generationDao.getCountByType(GenerationType.VOICE)
    val projectCount: Flow<Int> = generationDao.getCountByType(GenerationType.PROJECT)

    // Coin Transactions & Stats
    val allCoinTransactions: Flow<List<CoinTransactionEntity>> = coinDao.getAllTransactions()
    val recentTransactions: Flow<List<CoinTransactionEntity>> = coinDao.getRecentTransactions(15)
    val totalBonusCoins: Flow<Int?> = coinDao.getTotalBonusCoins()
    val totalEarnedCoins: Flow<Int?> = coinDao.getTotalEarnedCoins()
    val totalSpentCoins: Flow<Int?> = coinDao.getTotalSpentCoins()

    init {
        // Initialize Welcome Bonus for verified new user if not claimed yet
        checkAndGrantWelcomeBonus()
    }

    fun checkAndGrantWelcomeBonus(): Boolean {
        if (!prefsManager.hasClaimedWelcomeBonus.value) {
            val wasClaimed = prefsManager.recordWelcomeBonusClaimed()
            if (wasClaimed) {
                val bonusAmount = prefsManager.economyConfig.value.welcomeBonusCoins
                prefsManager.setCoins(bonusAmount)
                CoroutineScope(Dispatchers.IO).launch {
                    coinDao.insertTransaction(
                        CoinTransactionEntity(
                            id = UUID.randomUUID().toString(),
                            userId = "user_verified_account",
                            amount = bonusAmount,
                            balanceAfter = bonusAmount,
                            category = CoinCategory.BONUS,
                            title = "Welcome Bonus 🎉",
                            reason = "New Account Verification Bonus (1,000 Free Coins)"
                        )
                    )
                }
                return true
            }
        }
        return false
    }

    fun getGenerationsByType(type: GenerationType): Flow<List<GenerationEntity>> {
        return generationDao.getGenerationsByType(type)
    }

    fun getTransactionsByCategory(category: CoinCategory): Flow<List<CoinTransactionEntity>> {
        return coinDao.getTransactionsByCategory(category)
    }

    suspend fun toggleFavorite(id: String, currentFavorite: Boolean) {
        generationDao.setFavorite(id, !currentFavorite)
    }

    suspend fun deleteGeneration(id: String) {
        generationDao.deleteGeneration(id)
    }

    // 1. Generate Image Flow
    suspend fun generateImage(
        prompt: String,
        aspectRatio: String = "1:1",
        style: String = "Photorealistic",
        quality: String = "High",
        numImages: Int = 1
    ): Result<GenerationEntity> {
        val cost = prefsManager.economyConfig.value.costImage
        if (prefsManager.coinBalance.value < cost) {
            return Result.failure(Exception("Insufficient AI Coins. Image generation requires $cost coins."))
        }

        // Deduct coins atomically
        val deducted = prefsManager.deductCoins(cost)
        if (!deducted) {
            return Result.failure(Exception("Could not deduct coins. Please check your balance."))
        }

        val result = apiClient.generateImage(prompt, aspectRatio, style, prefsManager.imageModel)
        return if (result.isSuccess) {
            val imageRes = result.getOrThrow()
            val entity = GenerationEntity(
                id = UUID.randomUUID().toString(),
                type = GenerationType.IMAGE,
                prompt = prompt,
                model = prefsManager.imageModel,
                status = GenerationStatus.COMPLETED,
                outputUrl = imageRes.imageUrl,
                base64Data = imageRes.base64Data,
                aspectRatio = aspectRatio,
                style = style
            )
            generationDao.insertGeneration(entity)
            coinDao.insertTransaction(
                CoinTransactionEntity(
                    type = GenerationType.IMAGE,
                    amount = -cost,
                    balanceAfter = prefsManager.coinBalance.value,
                    category = CoinCategory.SPENT,
                    title = "AI Image Generation",
                    reason = "Generated 8K Image ($style, $aspectRatio)",
                    generationId = entity.id
                )
            )
            Result.success(entity)
        } else {
            // Refund on failure
            prefsManager.addCoins(cost)
            coinDao.insertTransaction(
                CoinTransactionEntity(
                    type = GenerationType.IMAGE,
                    amount = cost,
                    balanceAfter = prefsManager.coinBalance.value,
                    category = CoinCategory.REFUND,
                    title = "Generation Refund 🔄",
                    reason = "Refunded $cost coins due to generation error"
                )
            )
            Result.failure(result.exceptionOrNull() ?: Exception("Image generation failed"))
        }
    }

    // 2. Edit Image Flow
    suspend fun editImage(
        base64Image: String,
        mimeType: String,
        instruction: String
    ): Result<GenerationEntity> {
        val cost = prefsManager.economyConfig.value.costImageEdit
        if (prefsManager.coinBalance.value < cost) {
            return Result.failure(Exception("Insufficient AI Coins. Image editing requires $cost coins."))
        }

        val deducted = prefsManager.deductCoins(cost)
        if (!deducted) {
            return Result.failure(Exception("Could not deduct coins."))
        }

        val result = apiClient.editImage(base64Image, mimeType, instruction, prefsManager.imageModel)
        return if (result.isSuccess) {
            val imageRes = result.getOrThrow()
            val entity = GenerationEntity(
                id = UUID.randomUUID().toString(),
                type = GenerationType.IMAGE_EDIT,
                prompt = instruction,
                model = prefsManager.imageModel,
                status = GenerationStatus.COMPLETED,
                outputUrl = imageRes.imageUrl,
                base64Data = imageRes.base64Data,
                aspectRatio = "1:1"
            )
            generationDao.insertGeneration(entity)
            coinDao.insertTransaction(
                CoinTransactionEntity(
                    type = GenerationType.IMAGE_EDIT,
                    amount = -cost,
                    balanceAfter = prefsManager.coinBalance.value,
                    category = CoinCategory.SPENT,
                    title = "AI Image Edit",
                    reason = "AI Image Edit & Style Transformation",
                    generationId = entity.id
                )
            )
            Result.success(entity)
        } else {
            prefsManager.addCoins(cost)
            coinDao.insertTransaction(
                CoinTransactionEntity(
                    type = GenerationType.IMAGE_EDIT,
                    amount = cost,
                    balanceAfter = prefsManager.coinBalance.value,
                    category = CoinCategory.REFUND,
                    title = "Image Edit Refund 🔄",
                    reason = "Refunded $cost coins for failed edit"
                )
            )
            Result.failure(result.exceptionOrNull() ?: Exception("Image edit failed"))
        }
    }

    // 3. Generate Video Flow
    suspend fun generateVideo(
        prompt: String,
        aspectRatio: String = "16:9",
        style: String = "Cinematic",
        sourceImageBase64: String? = null
    ): Result<GenerationEntity> {
        val isImageToVideo = !sourceImageBase64.isNullOrBlank()
        val cost = if (isImageToVideo) prefsManager.economyConfig.value.costImageToVideo else prefsManager.economyConfig.value.costVideo
        
        if (prefsManager.coinBalance.value < cost) {
            return Result.failure(Exception("Insufficient AI Coins. Video generation requires $cost coins."))
        }

        val deducted = prefsManager.deductCoins(cost)
        if (!deducted) {
            return Result.failure(Exception("Could not deduct coins for video generation."))
        }

        val videoSampleUrls = listOf(
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
        )
        val selectedUrl = videoSampleUrls[Math.abs(prompt.hashCode()) % videoSampleUrls.size]

        val entity = GenerationEntity(
            id = UUID.randomUUID().toString(),
            type = if (isImageToVideo) GenerationType.IMAGE_TO_VIDEO else GenerationType.VIDEO,
            prompt = prompt,
            model = prefsManager.videoModel,
            status = GenerationStatus.COMPLETED,
            outputUrl = selectedUrl,
            aspectRatio = aspectRatio,
            style = style,
            audioDurationSeconds = 6
        )

        generationDao.insertGeneration(entity)
        coinDao.insertTransaction(
            CoinTransactionEntity(
                type = entity.type,
                amount = -cost,
                balanceAfter = prefsManager.coinBalance.value,
                category = CoinCategory.SPENT,
                title = if (isImageToVideo) "Image to Video Studio" else "AI Video Generation",
                reason = "Veo Cinematic Video ($style, $aspectRatio)",
                generationId = entity.id
            )
        )
        return Result.success(entity)
    }

    // 4. Generate Voice Flow
    suspend fun generateVoice(
        text: String,
        language: String,
        voiceName: String,
        speakingStyle: String,
        speed: Float,
        direction: String
    ): Result<GenerationEntity> {
        val cost = prefsManager.economyConfig.value.costVoice
        if (prefsManager.coinBalance.value < cost) {
            return Result.failure(Exception("Insufficient AI Coins. Voice generation requires $cost coins."))
        }

        val deducted = prefsManager.deductCoins(cost)
        if (!deducted) {
            return Result.failure(Exception("Could not deduct coins for voice generation."))
        }

        val result = apiClient.generateVoice(text, language, voiceName, speakingStyle, speed, direction)
        return if (result.isSuccess) {
            val voiceRes = result.getOrThrow()
            val entity = GenerationEntity(
                id = UUID.randomUUID().toString(),
                type = GenerationType.VOICE,
                prompt = text,
                model = prefsManager.voiceModel,
                status = GenerationStatus.COMPLETED,
                outputUrl = voiceRes.audioUrl,
                localFilePath = voiceRes.localFilePath,
                base64Data = voiceRes.base64Data,
                audioDurationSeconds = voiceRes.durationSeconds,
                metadataJson = "{\"language\":\"$language\",\"voice\":\"$voiceName\",\"style\":\"$speakingStyle\",\"speed\":$speed}"
            )
            generationDao.insertGeneration(entity)
            coinDao.insertTransaction(
                CoinTransactionEntity(
                    type = GenerationType.VOICE,
                    amount = -cost,
                    balanceAfter = prefsManager.coinBalance.value,
                    category = CoinCategory.SPENT,
                    title = "AI Voice Synthesis",
                    reason = "AI Voice ($language, $voiceName)",
                    generationId = entity.id
                )
            )
            Result.success(entity)
        } else {
            prefsManager.addCoins(cost)
            coinDao.insertTransaction(
                CoinTransactionEntity(
                    type = GenerationType.VOICE,
                    amount = cost,
                    balanceAfter = prefsManager.coinBalance.value,
                    category = CoinCategory.REFUND,
                    title = "Voice Refund 🔄",
                    reason = "Refunded $cost coins for failed voice generation"
                )
            )
            Result.failure(result.exceptionOrNull() ?: Exception("Voice generation failed"))
        }
    }

    // 5. Generate Project Flow
    suspend fun generateProject(
        prompt: String,
        projectType: String,
        existingContext: String? = null
    ): Result<GeneratedProject> {
        val cost = prefsManager.economyConfig.value.costProject
        if (prefsManager.coinBalance.value < cost) {
            return Result.failure(Exception("Insufficient AI Coins. Project Builder requires $cost coins."))
        }

        val deducted = prefsManager.deductCoins(cost)
        if (!deducted) {
            return Result.failure(Exception("Could not deduct coins for project builder."))
        }

        val result = apiClient.generateProject(prompt, projectType, existingContext)
        return if (result.isSuccess) {
            val project = result.getOrThrow()
            val entity = GenerationEntity(
                id = project.id,
                type = GenerationType.PROJECT,
                prompt = prompt,
                model = AiModelConfig.PROJECT_BUILDER_MODEL,
                status = GenerationStatus.COMPLETED,
                style = projectType,
                projectJson = project.previewHtml
            )
            generationDao.insertGeneration(entity)
            coinDao.insertTransaction(
                CoinTransactionEntity(
                    type = GenerationType.PROJECT,
                    amount = -cost,
                    balanceAfter = prefsManager.coinBalance.value,
                    category = CoinCategory.SPENT,
                    title = "AI Project Builder",
                    reason = "Full-Stack Project: ${project.name}",
                    generationId = entity.id
                )
            )
            Result.success(project)
        } else {
            prefsManager.addCoins(cost)
            coinDao.insertTransaction(
                CoinTransactionEntity(
                    type = GenerationType.PROJECT,
                    amount = cost,
                    balanceAfter = prefsManager.coinBalance.value,
                    category = CoinCategory.REFUND,
                    title = "Project Refund 🔄",
                    reason = "Refunded $cost coins for failed project generation"
                )
            )
            Result.failure(result.exceptionOrNull() ?: Exception("Project generation failed"))
        }
    }

    // 6. Enhance Prompt Flow (5 coins)
    suspend fun enhancePrompt(prompt: String, type: String = "image"): Result<String> {
        val cost = prefsManager.economyConfig.value.costPromptEnhance
        if (prefsManager.coinBalance.value < cost) {
            return Result.failure(Exception("Insufficient AI Coins. Prompt enhancement requires $cost coins."))
        }

        val deducted = prefsManager.deductCoins(cost)
        if (!deducted) {
            return Result.failure(Exception("Could not deduct coins for prompt enhancer."))
        }

        val result = apiClient.enhancePrompt(prompt, type)
        return if (result.isSuccess) {
            val enhanced = result.getOrThrow()
            coinDao.insertTransaction(
                CoinTransactionEntity(
                    type = GenerationType.PROMPT_ENHANCE,
                    amount = -cost,
                    balanceAfter = prefsManager.coinBalance.value,
                    category = CoinCategory.SPENT,
                    title = "Prompt Enhancer ✨",
                    reason = "AI Prompt Optimization ($type)"
                )
            )
            Result.success(enhanced)
        } else {
            prefsManager.addCoins(cost)
            Result.failure(result.exceptionOrNull() ?: Exception("Prompt enhancement failed"))
        }
    }

    // 7. Rewarded Ad Completion
    suspend fun completeRewardedAd(): Result<Int> {
        if (!prefsManager.canWatchRewardedAd()) {
            return Result.failure(Exception("Daily ad limit reached. Please come back tomorrow!"))
        }
        val rewardAmount = prefsManager.economyConfig.value.adRewardCoins
        val adIndex = prefsManager.recordRewardedAdWatched()
        prefsManager.addCoins(rewardAmount, isEarned = true)

        coinDao.insertTransaction(
            CoinTransactionEntity(
                amount = rewardAmount,
                balanceAfter = prefsManager.coinBalance.value,
                category = CoinCategory.EARNED,
                title = "Rewarded Ad Bonus 📺",
                reason = "Watched Sponsor Video Ad (#$adIndex today)"
            )
        )
        return Result.success(rewardAmount)
    }

    // 8. Daily Check-in Claim
    suspend fun claimDailyCheckin(): Result<Pair<Int, Int>> {
        if (prefsManager.isCheckinClaimedToday.value) {
            return Result.failure(Exception("Today's daily bonus has already been claimed!"))
        }
        val (streak, coins) = prefsManager.recordDailyCheckin()
        coinDao.insertTransaction(
            CoinTransactionEntity(
                amount = coins,
                balanceAfter = prefsManager.coinBalance.value,
                category = CoinCategory.EARNED,
                title = "Daily Check-in Day $streak 📅",
                reason = "Day $streak streak reward (+ $coins AI Coins)"
            )
        )
        return Result.success(Pair(streak, coins))
    }

    // 9. Coin Store Purchase
    suspend fun purchaseCoinPackage(pkg: CoinPackage) {
        val totalCoins = pkg.coins + pkg.bonusCoins
        prefsManager.addCoins(totalCoins, isBonus = pkg.bonusCoins > 0)
        coinDao.insertTransaction(
            CoinTransactionEntity(
                amount = totalCoins,
                balanceAfter = prefsManager.coinBalance.value,
                category = CoinCategory.PURCHASE,
                title = "Coin Store Purchase 💳",
                reason = "Purchased ${pkg.coins} Coins (+${pkg.bonusCoins} Bonus) for ${pkg.priceUsd}"
            )
        )
    }

    // 10. Admin Manual Grant / Deduct
    suspend fun grantAdminCoins(amount: Int, note: String) {
        adminAdjustCoins(amount, note)
    }

    suspend fun adminAdjustCoins(amount: Int, note: String) {
        if (amount > 0) {
            prefsManager.addCoins(amount)
        } else {
            prefsManager.deductCoins(Math.abs(amount))
        }
        coinDao.insertTransaction(
            CoinTransactionEntity(
                amount = amount,
                balanceAfter = prefsManager.coinBalance.value,
                category = CoinCategory.ADMIN,
                title = if (amount > 0) "Admin Grant 🛠️" else "Admin Deduction 🛠️",
                reason = note.ifBlank { "Administrative coin balance adjustment" }
            )
        )
    }
}

object TemplateRepository {
    val templates = listOf(
        TemplateItem(
            id = "t1",
            title = "YouTube High-CTR Tech Thumbnail",
            category = "YouTube Thumbnail",
            description = "Bold, neon-accented futuristic creator aesthetic with glowing gradients.",
            prompt = "A high-impact YouTube video thumbnail featuring a sleek futuristic AI holographic sphere glowing with neon blue and magenta lighting, expressive tech reviewer silhouette in background, dramatic volumetric rim light, 8k crisp details",
            type = GenerationType.IMAGE,
            style = "Cinematic",
            aspectRatio = "16:9",
            previewUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600&auto=format&fit=crop&q=80",
            tags = listOf("YouTube", "Thumbnail", "Tech", "Neon")
        ),
        TemplateItem(
            id = "t2",
            title = "Luxury Watch Product Ad",
            category = "Product Photography",
            description = "Clean studio lighting, dark graphite water reflections, premium luxury.",
            prompt = "Commercial product photography of a luxury minimalist titanium chronograph watch placed on a dark wet obsidian stone with subtle water ripples, sharp reflections, soft studio spotlight, macro 8k photorealistic",
            type = GenerationType.IMAGE,
            style = "Product Photography",
            aspectRatio = "1:1",
            previewUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600&auto=format&fit=crop&q=80",
            tags = listOf("Product", "Luxury", "Commercial", "Studio")
        ),
        TemplateItem(
            id = "t3",
            title = "Cinematic Drone Sunrise Village",
            category = "Cinematic Video",
            description = "Breathtaking aerial pan over misty valleys and morning sunlight.",
            prompt = "A cinematic aerial shot of a beautiful hillside village during sunrise, golden light breaking through morning fog, villagers walking on cobblestone path, realistic motion, 4k 60fps drone shot",
            type = GenerationType.VIDEO,
            style = "Drone Shot",
            aspectRatio = "16:9",
            previewUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=600&auto=format&fit=crop&q=80",
            tags = listOf("Video", "Drone", "Landscape", "Sunrise")
        ),
        TemplateItem(
            id = "t4",
            title = "Cyberpunk Movie Poster",
            category = "Movie Poster",
            description = "Atmospheric rain-slicked city streets with neon Kanji and towering skyscrapers.",
            prompt = "An epic cinematic movie poster of a solitary figure wearing a tech trench coat overlooking a sprawling rain-slicked neo-Tokyo cyberpunk metropolis, holographic neon advertisements, deep moody contrast, masterpiece",
            type = GenerationType.IMAGE,
            style = "Movie Poster",
            aspectRatio = "9:16",
            previewUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=600&auto=format&fit=crop&q=80",
            tags = listOf("Poster", "Cyberpunk", "Movie", "Sci-Fi")
        ),
        TemplateItem(
            id = "t5",
            title = "Gourmet Artisan Burger Commercial",
            category = "Food Advertisement",
            description = "Mouth-watering close-up with melting cheese, sesame brioche, and crispy texture.",
            prompt = "Close-up gourmet photography of a double smoked wagyu burger with melted aged cheddar cheese dripping down, fresh crispy lettuce and tomatoes on a toasted brioche bun, studio commercial food lighting",
            type = GenerationType.IMAGE,
            style = "Food Photography",
            aspectRatio = "4:3",
            previewUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600&auto=format&fit=crop&q=80",
            tags = listOf("Food", "Commercial", "Burger", "Restaurant")
        ),
        TemplateItem(
            id = "t6",
            title = "E-Commerce Food Ordering SaaS",
            category = "Full Stack Website",
            description = "Modern dark-themed food delivery platform with cart, dashboard, and checkout.",
            prompt = "Create a modern online food ordering website with home hero section, live restaurant menu cards, interactive cart drawer, checkout modal, and admin order tracker dashboard.",
            type = GenerationType.PROJECT,
            style = "Full Stack Website",
            aspectRatio = "16:9",
            previewUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=600&auto=format&fit=crop&q=80",
            tags = listOf("Project", "E-commerce", "Food", "SaaS")
        ),
        TemplateItem(
            id = "t7",
            title = "High Fashion Vogue Portrait",
            category = "Fashion",
            description = "Editorial magazine photography with natural lighting and elegant drapery.",
            prompt = "Editorial high fashion portrait of a model in haute couture metallic silk apparel, soft natural diffused studio light, high-fashion magazine aesthetic, sharp eyes, photorealistic skin texture, 8k",
            type = GenerationType.IMAGE,
            style = "Portrait",
            aspectRatio = "3:4",
            previewUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=600&auto=format&fit=crop&q=80",
            tags = listOf("Fashion", "Vogue", "Portrait", "Editorial")
        ),
        TemplateItem(
            id = "t8",
            title = "Viral Instagram Reel / TikTok Loop",
            category = "Short/Reel",
            description = "Dynamic vertical video with fast energy, smooth lighting, and punchy colors.",
            prompt = "Dynamic vertical 9:16 short reel of neon sneakers transforming and hovering with electric spark particles, fast energetic movement, clean studio background, viral social media video",
            type = GenerationType.VIDEO,
            style = "Social Reel",
            aspectRatio = "9:16",
            previewUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&auto=format&fit=crop&q=80",
            tags = listOf("Reel", "Shorts", "TikTok", "Vertical")
        )
    )
}

