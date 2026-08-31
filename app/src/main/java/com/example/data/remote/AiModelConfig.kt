package com.example.data.remote

object AiModelConfig {
    // Configurable Models
    const val DEFAULT_TEXT_MODEL = "gemini-2.5-flash"
    const val DEFAULT_IMAGE_MODEL = "gemini-3.1-flash-image"
    const val DEFAULT_IMAGE_LITE_MODEL = "gemini-3.1-flash-lite-image"
    const val DEFAULT_VIDEO_MODEL = "veo-3.1-lite-generate-preview"
    const val DEFAULT_VOICE_MODEL = "gemini-3.1-flash-tts-preview"
    const val PROMPT_ENHANCE_MODEL = "gemini-2.5-flash"
    const val PROJECT_BUILDER_MODEL = "gemini-2.5-flash"

    // AI Service Coin Costs
    const val COST_IMAGE = 30
    const val COST_IMAGE_EDIT = 30
    const val COST_VIDEO = 100
    const val COST_IMAGE_TO_VIDEO = 100
    const val COST_VOICE = 20
    const val COST_PROJECT = 50
    const val COST_PROMPT_ENHANCE = 5
    const val REWARD_WATCH_AD = 10
    const val BONUS_WELCOME = 1000
    const val DEFAULT_DAILY_AD_LIMIT = 5

    // Supported Aspect Ratios
    val IMAGE_ASPECT_RATIOS = listOf("1:1", "16:9", "9:16", "4:3", "3:4")
    val VIDEO_ASPECT_RATIOS = listOf("16:9", "9:16")

    // Image Styles
    val IMAGE_STYLES = listOf(
        "Photorealistic",
        "Cinematic",
        "Portrait",
        "Product Photography",
        "Anime",
        "Digital Art",
        "3D Render",
        "Fantasy Art",
        "Nature Landscape",
        "Food Photography",
        "Movie Poster",
        "Social Media Ad"
    )

    // Video Styles
    val VIDEO_STYLES = listOf(
        "Realistic",
        "Cinematic",
        "Advertisement",
        "Nature",
        "Movie",
        "Drone Shot",
        "Slow Motion",
        "Product Video",
        "Social Reel"
    )

    // Voice Languages
    val VOICE_LANGUAGES = listOf(
        "English (US)",
        "Bengali (বাংলা)",
        "Hindi (हिन्दी)",
        "Urdu (اردو)",
        "Spanish (Español)",
        "French (Français)",
        "German (Deutsch)",
        "Japanese (日本語)",
        "Arabic (العربية)"
    )

    // Voice Prebuilt Names
    val VOICE_SPEAKERS = listOf(
        "Kore" to "Kore (Warm & Clear)",
        "Puck" to "Puck (Energetic & Dynamic)",
        "Charon" to "Charon (Deep & Authoritative)",
        "Fenrir" to "Fenrir (Narrative & Bold)",
        "Zephyr" to "Zephyr (Calm & Soothing)",
        "Aoede" to "Aoede (Melodic & Expressive)"
    )

    // Voice Styles
    val VOICE_STYLES = listOf(
        "Narrator",
        "Professional",
        "Energetic",
        "Calm",
        "Storytelling",
        "Advertisement",
        "News Broadcast",
        "Emotional & Warm"
    )

    // Project Types
    val PROJECT_TYPES = listOf(
        "Single HTML Website",
        "HTML + CSS + JavaScript",
        "React Component & App",
        "Next.js App",
        "Node.js Backend",
        "Full Stack Website",
        "Landing Page",
        "Dashboard",
        "Admin Panel",
        "Portfolio",
        "E-commerce Store",
        "Blog & CMS",
        "Custom Web Application"
    )
}
