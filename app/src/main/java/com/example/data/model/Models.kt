package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class GenerationType(val label: String, val defaultCoinCost: Int) {
    IMAGE("AI Image", 30),
    IMAGE_EDIT("AI Image Edit", 30),
    VIDEO("AI Video", 100),
    IMAGE_TO_VIDEO("Image to Video", 100),
    VOICE("AI Voice", 20),
    PROJECT("AI Project Builder", 50),
    PROMPT_ENHANCE("Prompt Enhancer", 5)
}

enum class GenerationStatus {
    QUEUED,
    GENERATING,
    PROCESSING,
    COMPLETED,
    FAILED
}

enum class CoinCategory(val label: String) {
    BONUS("Bonus 🎁"),
    EARNED("Earned 📺"),
    SPENT("Spent ⚡"),
    PURCHASE("Purchased 💳"),
    ADMIN("Admin 🛠️"),
    REFUND("Refund 🔄")
}

@Entity(tableName = "generations")
data class GenerationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String = "user_default",
    val type: GenerationType,
    val prompt: String,
    val enhancedPrompt: String? = null,
    val model: String,
    val status: GenerationStatus = GenerationStatus.COMPLETED,
    val outputUrl: String? = null,
    val base64Data: String? = null,
    val localFilePath: String? = null,
    val aspectRatio: String? = null,
    val style: String? = null,
    val metadataJson: String? = null,
    val projectJson: String? = null,
    val audioDurationSeconds: Int? = null,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "coin_transactions")
data class CoinTransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String = "user_default",
    val amount: Int, // positive for earn/bonus, negative for spent
    val balanceAfter: Int = 0,
    val category: CoinCategory = CoinCategory.SPENT,
    val type: GenerationType? = null,
    val title: String = "",
    val reason: String = "",
    val generationId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class ProjectFile(
    val name: String,
    val path: String,
    val content: String,
    val language: String = "html"
)

data class GeneratedProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val projectType: String,
    val folderStructure: String,
    val files: List<ProjectFile>,
    val readme: String,
    val installInstructions: String,
    val previewHtml: String? = null
)

data class TemplateItem(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val prompt: String,
    val type: GenerationType,
    val style: String,
    val aspectRatio: String,
    val previewUrl: String,
    val tags: List<String>
)

data class UserProfile(
    val name: String = "Alex Rivera",
    val email: String = "alex.rivera@airealstudio.com",
    val phone: String = "+1 (555) 382-9104",
    val plan: String = "Pro Creator",
    val avatarUrl: String = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&auto=format&fit=crop&q=80",
    val coinBalance: Int = 1000,
    val totalCoinsSpent: Int = 0,
    val totalCoinsEarned: Int = 0,
    val totalBonusCoins: Int = 1000,
    val isVerified: Boolean = true
)

data class CoinEconomyConfig(
    val costImage: Int = 30,
    val costImageEdit: Int = 30,
    val costVideo: Int = 100,
    val costImageToVideo: Int = 100,
    val costVoice: Int = 20,
    val costProject: Int = 50,
    val costPromptEnhance: Int = 5,
    val adRewardCoins: Int = 10,
    val dailyAdLimit: Int = 5,
    val welcomeBonusCoins: Int = 1000
)

data class DailyCheckinDay(
    val dayNumber: Int,
    val rewardCoins: Int,
    val isClaimed: Boolean,
    val isToday: Boolean,
    val isLocked: Boolean
)

data class CoinPackage(
    val id: String,
    val coins: Int,
    val bonusCoins: Int,
    val priceUsd: String,
    val badge: String? = null,
    val isPopular: Boolean = false
)

data class RewardedAdCreative(
    val id: String,
    val brandName: String,
    val title: String,
    val description: String,
    val ctaText: String,
    val logoUrl: String,
    val bannerUrl: String,
    val durationSeconds: Int = 15
)

