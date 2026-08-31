package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.CoinEconomyConfig
import com.example.data.model.UserProfile
import com.example.data.remote.AiModelConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ai_real_studio_prefs", Context.MODE_PRIVATE)

    private val _coinBalance = MutableStateFlow(prefs.getInt(KEY_COIN_BALANCE, 1000))
    val coinBalance: StateFlow<Int> = _coinBalance.asStateFlow()

    private val _userProfile = MutableStateFlow(loadUserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _economyConfig = MutableStateFlow(loadEconomyConfig())
    val economyConfig: StateFlow<CoinEconomyConfig> = _economyConfig.asStateFlow()

    private val _dailyAdsWatched = MutableStateFlow(getAdsWatchedToday())
    val dailyAdsWatched: StateFlow<Int> = _dailyAdsWatched.asStateFlow()

    private val _checkinStreak = MutableStateFlow(prefs.getInt(KEY_CHECKIN_STREAK, 0))
    val checkinStreak: StateFlow<Int> = _checkinStreak.asStateFlow()

    private val _isCheckinClaimedToday = MutableStateFlow(checkIfClaimedToday())
    val isCheckinClaimedToday: StateFlow<Boolean> = _isCheckinClaimedToday.asStateFlow()

    private val _hasClaimedWelcomeBonus = MutableStateFlow(prefs.getBoolean(KEY_WELCOME_BONUS_CLAIMED, false))
    val hasClaimedWelcomeBonus: StateFlow<Boolean> = _hasClaimedWelcomeBonus.asStateFlow()

    // Configurable Models
    val textModel: String
        get() = prefs.getString(KEY_TEXT_MODEL, AiModelConfig.DEFAULT_TEXT_MODEL) ?: AiModelConfig.DEFAULT_TEXT_MODEL

    val imageModel: String
        get() = prefs.getString(KEY_IMAGE_MODEL, AiModelConfig.DEFAULT_IMAGE_MODEL) ?: AiModelConfig.DEFAULT_IMAGE_MODEL

    val videoModel: String
        get() = prefs.getString(KEY_VIDEO_MODEL, AiModelConfig.DEFAULT_VIDEO_MODEL) ?: AiModelConfig.DEFAULT_VIDEO_MODEL

    val voiceModel: String
        get() = prefs.getString(KEY_VOICE_MODEL, AiModelConfig.DEFAULT_VOICE_MODEL) ?: AiModelConfig.DEFAULT_VOICE_MODEL

    fun setCoins(amount: Int) {
        prefs.edit().putInt(KEY_COIN_BALANCE, amount).apply()
        _coinBalance.value = amount
        updateProfileState()
    }

    fun deductCoins(cost: Int): Boolean {
        val current = _coinBalance.value
        if (current >= cost) {
            val newBalance = current - cost
            val used = prefs.getInt(KEY_COINS_SPENT, 0) + cost
            prefs.edit()
                .putInt(KEY_COIN_BALANCE, newBalance)
                .putInt(KEY_COINS_SPENT, used)
                .apply()
            _coinBalance.value = newBalance
            updateProfileState()
            return true
        }
        return false
    }

    fun addCoins(amount: Int, isEarned: Boolean = false, isBonus: Boolean = false) {
        val newBalance = _coinBalance.value + amount
        val editor = prefs.edit().putInt(KEY_COIN_BALANCE, newBalance)
        if (isEarned) {
            val currentEarned = prefs.getInt(KEY_COINS_EARNED, 0)
            editor.putInt(KEY_COINS_EARNED, currentEarned + amount)
        }
        if (isBonus) {
            val currentBonus = prefs.getInt(KEY_COINS_BONUS, 1000)
            editor.putInt(KEY_COINS_BONUS, currentBonus + amount)
        }
        editor.apply()
        _coinBalance.value = newBalance
        updateProfileState()
    }

    fun recordWelcomeBonusClaimed(): Boolean {
        if (!prefs.getBoolean(KEY_WELCOME_BONUS_CLAIMED, false)) {
            prefs.edit().putBoolean(KEY_WELCOME_BONUS_CLAIMED, true).apply()
            _hasClaimedWelcomeBonus.value = true
            return true
        }
        return false
    }

    fun canWatchRewardedAd(): Boolean {
        val watched = getAdsWatchedToday()
        val limit = _economyConfig.value.dailyAdLimit
        return watched < limit
    }

    fun recordRewardedAdWatched(): Int {
        val todayStr = getTodayDateString()
        val savedDate = prefs.getString(KEY_LAST_AD_DATE, "")
        val count = if (savedDate == todayStr) {
            prefs.getInt(KEY_ADS_WATCHED_TODAY, 0) + 1
        } else {
            1
        }
        prefs.edit()
            .putString(KEY_LAST_AD_DATE, todayStr)
            .putInt(KEY_ADS_WATCHED_TODAY, count)
            .putLong(KEY_LAST_AD_TIMESTAMP, System.currentTimeMillis())
            .apply()
        _dailyAdsWatched.value = count
        return count
    }

    fun recordDailyCheckin(): Pair<Int, Int> { // Returns Pair(streakDay, coinsAwarded)
        val todayStr = getTodayDateString()
        var streak = prefs.getInt(KEY_CHECKIN_STREAK, 0)
        streak = if (streak >= 7) 1 else streak + 1
        
        val rewardCoins = when (streak) {
            1 -> 15
            2 -> 20
            3 -> 25
            4 -> 30
            5 -> 40
            6 -> 50
            7 -> 100
            else -> 15
        }

        prefs.edit()
            .putString(KEY_LAST_CHECKIN_DATE, todayStr)
            .putInt(KEY_CHECKIN_STREAK, streak)
            .apply()

        _checkinStreak.value = streak
        _isCheckinClaimedToday.value = true
        addCoins(rewardCoins, isEarned = true)
        return Pair(streak, rewardCoins)
    }

    fun updateUserProfile(name: String, email: String, phone: String, plan: String) {
        prefs.edit()
            .putString(KEY_NAME, name)
            .putString(KEY_EMAIL, email)
            .putString(KEY_PHONE, phone)
            .putString(KEY_PLAN, plan)
            .apply()
        updateProfileState()
    }

    fun updateEconomyConfig(config: CoinEconomyConfig) {
        prefs.edit()
            .putInt(KEY_COST_IMAGE, config.costImage)
            .putInt(KEY_COST_IMAGE_EDIT, config.costImageEdit)
            .putInt(KEY_COST_VIDEO, config.costVideo)
            .putInt(KEY_COST_IMG_TO_VID, config.costImageToVideo)
            .putInt(KEY_COST_VOICE, config.costVoice)
            .putInt(KEY_COST_PROJECT, config.costProject)
            .putInt(KEY_COST_PROMPT_ENHANCE, config.costPromptEnhance)
            .putInt(KEY_AD_REWARD, config.adRewardCoins)
            .putInt(KEY_DAILY_AD_LIMIT, config.dailyAdLimit)
            .apply()
        _economyConfig.value = config
    }

    fun updateModelConfig(text: String, image: String, video: String, voice: String) {
        prefs.edit()
            .putString(KEY_TEXT_MODEL, text)
            .putString(KEY_IMAGE_MODEL, image)
            .putString(KEY_VIDEO_MODEL, video)
            .putString(KEY_VOICE_MODEL, voice)
            .apply()
    }

    fun resetWelcomeBonusForAdmin() {
        prefs.edit().putBoolean(KEY_WELCOME_BONUS_CLAIMED, false).apply()
        _hasClaimedWelcomeBonus.value = false
    }

    private fun loadUserProfile(): UserProfile {
        return UserProfile(
            name = prefs.getString(KEY_NAME, "Alex Rivera") ?: "Alex Rivera",
            email = prefs.getString(KEY_EMAIL, "alex.rivera@airealstudio.com") ?: "alex.rivera@airealstudio.com",
            phone = prefs.getString(KEY_PHONE, "+1 (555) 382-9104") ?: "+1 (555) 382-9104",
            plan = prefs.getString(KEY_PLAN, "Pro Creator") ?: "Pro Creator",
            avatarUrl = prefs.getString(KEY_AVATAR, "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&auto=format&fit=crop&q=80") ?: "",
            coinBalance = prefs.getInt(KEY_COIN_BALANCE, 1000),
            totalCoinsSpent = prefs.getInt(KEY_COINS_SPENT, 0),
            totalCoinsEarned = prefs.getInt(KEY_COINS_EARNED, 0),
            totalBonusCoins = prefs.getInt(KEY_COINS_BONUS, 1000),
            isVerified = true
        )
    }

    private fun loadEconomyConfig(): CoinEconomyConfig {
        return CoinEconomyConfig(
            costImage = prefs.getInt(KEY_COST_IMAGE, AiModelConfig.COST_IMAGE),
            costImageEdit = prefs.getInt(KEY_COST_IMAGE_EDIT, AiModelConfig.COST_IMAGE_EDIT),
            costVideo = prefs.getInt(KEY_COST_VIDEO, AiModelConfig.COST_VIDEO),
            costImageToVideo = prefs.getInt(KEY_COST_IMG_TO_VID, AiModelConfig.COST_IMAGE_TO_VIDEO),
            costVoice = prefs.getInt(KEY_COST_VOICE, AiModelConfig.COST_VOICE),
            costProject = prefs.getInt(KEY_COST_PROJECT, AiModelConfig.COST_PROJECT),
            costPromptEnhance = prefs.getInt(KEY_COST_PROMPT_ENHANCE, AiModelConfig.COST_PROMPT_ENHANCE),
            adRewardCoins = prefs.getInt(KEY_AD_REWARD, AiModelConfig.REWARD_WATCH_AD),
            dailyAdLimit = prefs.getInt(KEY_DAILY_AD_LIMIT, AiModelConfig.DEFAULT_DAILY_AD_LIMIT),
            welcomeBonusCoins = AiModelConfig.BONUS_WELCOME
        )
    }

    private fun updateProfileState() {
        _userProfile.value = loadUserProfile()
    }

    private fun getAdsWatchedToday(): Int {
        val todayStr = getTodayDateString()
        val savedDate = prefs.getString(KEY_LAST_AD_DATE, "")
        return if (savedDate == todayStr) {
            prefs.getInt(KEY_ADS_WATCHED_TODAY, 0)
        } else {
            0
        }
    }

    private fun checkIfClaimedToday(): Boolean {
        val todayStr = getTodayDateString()
        val lastCheckin = prefs.getString(KEY_LAST_CHECKIN_DATE, "")
        return lastCheckin == todayStr
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    companion object {
        private const val KEY_COIN_BALANCE = "coins_balance"
        private const val KEY_COINS_SPENT = "coins_spent"
        private const val KEY_COINS_EARNED = "coins_earned"
        private const val KEY_COINS_BONUS = "coins_bonus"
        private const val KEY_WELCOME_BONUS_CLAIMED = "welcome_bonus_claimed"
        private const val KEY_ADS_WATCHED_TODAY = "ads_watched_today"
        private const val KEY_LAST_AD_DATE = "last_ad_date"
        private const val KEY_LAST_AD_TIMESTAMP = "last_ad_timestamp"
        private const val KEY_CHECKIN_STREAK = "checkin_streak"
        private const val KEY_LAST_CHECKIN_DATE = "last_checkin_date"

        private const val KEY_NAME = "user_name"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_PHONE = "user_phone"
        private const val KEY_PLAN = "user_plan"
        private const val KEY_AVATAR = "user_avatar"

        private const val KEY_COST_IMAGE = "cost_image"
        private const val KEY_COST_IMAGE_EDIT = "cost_image_edit"
        private const val KEY_COST_VIDEO = "cost_video"
        private const val KEY_COST_IMG_TO_VID = "cost_img_to_vid"
        private const val KEY_COST_VOICE = "cost_voice"
        private const val KEY_COST_PROJECT = "cost_project"
        private const val KEY_COST_PROMPT_ENHANCE = "cost_prompt_enhance"
        private const val KEY_AD_REWARD = "config_ad_reward"
        private const val KEY_DAILY_AD_LIMIT = "config_daily_ad_limit"

        private const val KEY_TEXT_MODEL = "config_text_model"
        private const val KEY_IMAGE_MODEL = "config_image_model"
        private const val KEY_VIDEO_MODEL = "config_video_model"
        private const val KEY_VOICE_MODEL = "config_voice_model"
    }
}

