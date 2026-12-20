package app.shilex.android.data

import android.content.Context
import android.content.SharedPreferences
import app.shilex.android.Branding
import app.shilex.android.assistant.Emotion
import app.shilex.android.assistant.Languages
import app.shilex.android.assistant.PersonalityMode

/** Voice options supported by RIN AI. */
enum class VoiceOption(val id: String, val label: String, val detail: String, val isFemale: Boolean) {
    RIN_FEMALE(
        id = "rin_female",
        label = "RIN Female Voice",
        detail = "Natural warm Maya female voice for Bengali & English.",
        isFemale = true,
    ),
    GEMINI_FEMALE(
        id = "gemini_female",
        label = "Gemini Female Voice",
        detail = "Uses Gemini Live soft female voice (Aoede/Kore/Leda/Zephyr).",
        isFemale = true,
    ),
    MALE_VOICE(
        id = "male",
        label = "Gemini / RIN Male Voice",
        detail = "Uses Gemini male voice (Puck/Charon/Fenrir/Orus) or male System TTS.",
        isFemale = false,
    ),
    SYSTEM_TTS(
        id = "system_tts",
        label = "System TTS Voices",
        detail = "Choose any installed Android text-to-speech voice directly.",
        isFemale = true,
    ),
    ;

    companion object {
        fun fromId(id: String?): VoiceOption =
            entries.firstOrNull { it.id == id } ?: GEMINI_FEMALE
    }
}

enum class VoiceSelectionMode(val id: String, val label: String) {
    DEFAULT_MODEL_DRIVEN("default", "Default (Mode-Driven Auto)"),
    CUSTOM("custom", "Custom (User Selected / API)"),
    ;

    companion object {
        fun fromId(id: String?): VoiceSelectionMode =
            entries.firstOrNull { it.id == id } ?: DEFAULT_MODEL_DRIVEN
    }
}

enum class ThemePreference(val id: String, val label: String) {
    DARK("dark", "Dark"),
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    ;

    companion object {
        fun fromId(id: String?): ThemePreference =
            entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class AccentColorOption(val id: String, val label: String, val primaryHex: Long, val secondaryHex: Long) {
    CRIMSON("crimson", "Crimson Pulse", 0xFFFF2E63, 0xFFA855F7),
    PURPLE("purple", "Rabbit Cosmic", 0xFFA855F7, 0xFFEC4899),
    CYAN("cyan", "Aurora Cyan", 0xFF22D3EE, 0xFF8B5CF6),
    EMERALD("emerald", "Emerald Mint", 0xFF10B981, 0xFF06B6D4),
    AMBER("amber", "Solar Amber", 0xFFF59E0B, 0xFFEC4899),
    ;

    companion object {
        fun fromId(id: String?): AccentColorOption =
            entries.firstOrNull { it.id == id } ?: CRIMSON
    }
}

/** Full-app UI Layout Designs switchable in Settings. */
enum class UiLayoutStyle(val id: String, val label: String, val detail: String) {
    COSMIC_STUDIO("cosmic_studio", "Cosmic Studio", "Interactive 3D orb, weather card, quick tiles & bottom navigation."),
    MINIMAL_MONOCHROME("minimal_monochrome", "Minimal Focus", "Clean centered 3D orb, monospace status line & plain settings link."),
    COMPANION_CARD("companion_card", "Companion Dock", "Rotatable 3D orb with emotion bond badge & live quick starters."),
    ;

    companion object {
        fun fromId(id: String?): UiLayoutStyle =
            entries.firstOrNull { it.id == id } ?: COSMIC_STUDIO
    }
}

/** Casual & legible typography styles paired with Noto Sans Bengali. */
enum class FontStyleOption(val id: String, val label: String) {
    CASUAL_ROUNDED("casual_rounded", "Casual Rounded (Nunito)"),
    MODERN_SANS("modern_sans", "Modern Sans (Jakarta)"),
    SYSTEM_CLEAN("system_clean", "System Sans-Serif"),
    MONO_TECH("mono_tech", "Monospace Studio"),
    ;

    companion object {
        fun fromId(id: String?): FontStyleOption =
            entries.firstOrNull { it.id == id } ?: CASUAL_ROUNDED
    }
}

/** High-contrast selectable text/font colors across backgrounds. */
enum class FontColorOption(val id: String, val label: String, val hex: Long) {
    AUTO_CONTRAST("auto", "Auto High-Contrast", 0x00000000L),
    PURE_WHITE("white", "Pure White", 0xFFFFFFFFL),
    WARM_CREAM("cream", "Warm Ivory", 0xFFFFF7EDL),
    COOL_SILVER("silver", "Soft Silver", 0xFFE2E8F0L),
    ROSE_PINK("rose", "Rose Blush", 0xFFFECDD3L),
    CYAN_ICE("cyan", "Cyan Ice", 0xFFA5F3FCL),
    MINT_LEAF("mint", "Mint Fresh", 0xFFA7F3D0L),
    GOLDEN_AMBER("gold", "Warm Gold", 0xFFFDE68AL),
    INK_BLACK("black", "Deep Ink Black", 0xFF0A0A0AL),
    ;

    companion object {
        fun fromId(id: String?): FontColorOption =
            entries.firstOrNull { it.id == id } ?: AUTO_CONTRAST
    }
}

/** Human-like conversational style tuning. */
enum class ConversationStyle(val id: String, val label: String, val bnGuide: String, val promptHint: String) {
    NATURAL_EXPRESSIVE(
        "natural_expressive",
        "Human Expressive",
        "স্বাভাবিক মানুষের মতো আবেগপূর্ণ, মায়াময় ও বাস্তবসম্মত কথা বলার ধরন।",
        "Speak with genuine human warmth, subtle pauses, authentic emotional reactions, and natural everyday phrasing.",
    ),
    SWEET_PLAYFUL(
        "sweet_playful",
        "Sweet & Playful",
        "মিষ্টি, খুনসুটিপূর্ণ ও ভালোবাসাময় কথা বলার স্টাইল।",
        "Be affectionate, lightly playful, warm, and emotionally attentive like someone who truly cares.",
    ),
    CONCISE_DIRECT(
        "concise_direct",
        "Crisp & Direct",
        "অপ্রয়োজনীয় কথা ছাড়া দ্রুত, স্পষ্ট ও কাজের উত্তর।",
        "Reply briskly in 1-2 short natural sentences; prioritize immediate action and clarity.",
    ),
    CALM_THOUGHTFUL(
        "calm_thoughtful",
        "Calm & Deep Listener",
        "ধীর, শান্ত, সহানুভূতিশীল এবং মন দিয়ে শোনার ধরন।",
        "Be deeply calm, soothing, reassuring, and emotionally grounding.",
    ),
    ;

    companion object {
        fun fromId(id: String?): ConversationStyle =
            entries.firstOrNull { it.id == id } ?: NATURAL_EXPRESSIVE
    }
}

/** Compact short-reply control for fast voice/task execution. */
enum class CompactResponseMode(val id: String, val label: String, val promptHint: String) {
    OFF("off", "Off", "Respond with natural conversational warmth and normal detail."),
    LOW("low", "Low", "Keep ordinary answers slightly shorter without dropping warmth."),
    MEDIUM("medium", "Medium", "Answer concisely in 1-2 short sentences; skip filler explanations."),
    HIGH("high", "High", "ULTRA-COMPACT MODE: After completing any action reply in 2-5 words only (e.g., \"YouTube opened.\", \"File renamed.\", \"Weather checked.\"). No extra explanations."),
    ;

    companion object {
        fun fromId(id: String?): CompactResponseMode =
            entries.firstOrNull { it.id == id } ?: OFF
    }
}

/** Independent animation workload tier affecting orb rendering and transitions. */
enum class AnimationQuality(val id: String, val label: String, val bnGuide: String) {
    OFF("off", "Off", "সব অ্যানিমেশন বন্ধ (সর্বোচ্চ ব্যাটারি সাশ্রয়)।"),
    LOW("low", "Low", "কম পার্টিকেল ও হালকা অ্যানিমেশন (ব্যাটারি-বান্ধব)।"),
    MEDIUM("medium", "Medium", "ব্যালেন্সড অরব ও মসৃণ ট্রানজিশন।"),
    HIGH("high", "High", "সম্পূর্ণ ৩ডি পার্টিকেল, গ্লো ও সর্বোচ্চ ভিজ্যুয়াল কোয়ালিটি।"),
    ;

    companion object {
        fun fromId(id: String?): AnimationQuality =
            entries.firstOrNull { it.id == id } ?: HIGH
    }
}

/** 22 full-app UI & Theme Presets applied across every screen, card, navigation bar, and orb. */
enum class AppThemePreset(
    val id: String,
    val label: String,
    val isDark: Boolean,
    val primaryHex: Long,
    val secondaryHex: Long,
    val bgTopHex: Long,
    val bgBottomHex: Long,
    val cardHex: Long,
) {
    COSMIC_CRIMSON("cosmic_crimson", "Cosmic Crimson", true, 0xFFFF2E63, 0xFFA855F7, 0xFF070308, 0xFF190713, 0xFF160B17),
    MONOCHROME_BLACK("monochrome_black", "Midnight Black", true, 0xFFFFFFFF, 0xFF808080, 0xFF000000, 0xFF000000, 0xFF111111),
    MONOCHROME_WHITE("monochrome_white", "Premium White", false, 0xFF000000, 0xFF808080, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFF5F5F5),
    CYBER_BLUE("cyber_blue", "Cyber Blue", true, 0xFF00D4FF, 0xFF2563EB, 0xFF040914, 0xFF0B1F3A, 0xFF0E1D34),
    RABBIT_NEBULA("rabbit_nebula", "Royal Purple", true, 0xFFA855F7, 0xFFEC4899, 0xFF060410, 0xFF16092B, 0xFF140D24),
    MIDNIGHT_CYBER("midnight_cyber", "Neon Galaxy", true, 0xFF22D3EE, 0xFF6366F1, 0xFF050A18, 0xFF0D1B38, 0xFF101F3E),
    OCEAN_DEEP("ocean_deep", "Ocean Deep", true, 0xFF0EA5E9, 0xFF14B8A6, 0xFF030D14, 0xFF072536, 0xFF0A202E),
    OBSIDIAN_GOLD("obsidian_gold", "Golden Luxury", true, 0xFFF59E0B, 0xFFFBBF24, 0xFF09090B, 0xFF1A150D, 0xFF16130E),
    SILVER_TITANIUM("silver_titanium", "Silver Titanium", true, 0xFFE2E8F0, 0xFF94A3B8, 0xFF0A0C10, 0xFF1B2028, 0xFF161A22),
    EMERALD_MATRIX("emerald_matrix", "Emerald Matrix", true, 0xFF10B981, 0xFF2DD4BF, 0xFF04100C, 0xFF0A241C, 0xFF0D201A),
    DEEP_FOREST("deep_forest", "Deep Forest", true, 0xFF22C55E, 0xFF84CC16, 0xFF040D07, 0xFF0C2214, 0xFF0E1E14),
    SAKURA_NIGHT("sakura_night", "Sakura Night", true, 0xFFF472B6, 0xFFC084FC, 0xFF120610, 0xFF240C1F, 0xFF1E0D1D),
    AURORA_BOREALIS("aurora_borealis", "Aurora Borealis", true, 0xFF34D399, 0xFF818CF8, 0xFF050E14, 0xFF0E1D2F, 0xFF101E2E),
    QUANTUM_NEON("quantum_neon", "Quantum Neon", true, 0xFF00F5D4, 0xFF7B2CBF, 0xFF05040F, 0xFF100E2B, 0xFF0F1028),
    ELECTRIC_VIOLET("electric_violet", "Electric Violet", true, 0xFF8B5CF6, 0xFFEC4899, 0xFF070412, 0xFF1B0C36, 0xFF170E2B),
    CYBERPUNK_NIGHT("cyberpunk_night", "Cyberpunk Night", true, 0xFFFF007F, 0xFF00F0FF, 0xFF09020D, 0xFF1F0626, 0xFF180820),
    SOLAR_ECLIPSE("solar_eclipse", "Sunset Glow", true, 0xFFFB7185, 0xFFF59E0B, 0xFF0D0707, 0xFF23110D, 0xFF1D100E),
    ROYAL_INDIGO("royal_indigo", "Royal Indigo", true, 0xFF818CF8, 0xFF38BDF8, 0xFF070817, 0xFF141736, 0xFF131632),
    ROSE_MAYA("rose_maya", "Crimson Energy", true, 0xFFFF477E, 0xFFFB7185, 0xFF11050A, 0xFF260916, 0xFF200A14),
    HOLO_FUTURE("holo_future", "Holographic Future", true, 0xFF38BDF8, 0xFFE879F9, 0xFF070814, 0xFF161333, 0xFF121229),
    ARCTIC_FROST("arctic_frost", "Arctic Ice", false, 0xFF0284C7, 0xFF6366F1, 0xFFF1F5F9, 0xFFE0E7FF, 0xFFFFFFFF),
    PEARL_MINIMAL("pearl_minimal", "Pearl Minimal", false, 0xFFDB2777, 0xFF9333EA, 0xFFFAF8FC, 0xFFF3E8FF, 0xFFFFFFFF),
    ;

    companion object {
        fun fromId(id: String?): AppThemePreset =
            entries.firstOrNull { it.id == id } ?: COSMIC_CRIMSON
    }
}

/** 23 distinct animated & hand-rotatable 3D ORB ball visual designs reacting to voice and emotion. */
enum class OrbDesign(
    val id: String,
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long,
) {
    COSMIC_SPHERE("cosmic_sphere", "Cosmic Sphere", 0xFFFF2E63, 0xFFA855F7),
    MONOCHROME_SPHERE("monochrome_sphere", "Monochrome 700-Dot", 0xFFFFFFFF, 0xFF808080),
    CYBER_PULSE("cyber_pulse", "Cyber Pulse", 0xFF22D3EE, 0xFF3B82F6),
    SOLAR_FLARE("solar_flare", "Solar Flare", 0xFFF59E0B, 0xFFEF4444),
    NEURAL_MATRIX("neural_matrix", "Neural Matrix", 0xFF10B981, 0xFF22D3EE),
    AURORA_VEIL("aurora_veil", "Aurora Veil", 0xFF34D399, 0xFFA855F7),
    GALAXY_VORTEX("galaxy_vortex", "Galaxy Vortex", 0xFFC084FC, 0xFFEC4899),
    CRIMSON_HEART("crimson_heart", "Crimson Heart", 0xFFFF1E56, 0xFFFF8FAB),
    QUANTUM_CUBE("quantum_cube", "Quantum Lattice", 0xFF60A5FA, 0xFF38BDF8),
    CRYSTAL_PRISM("crystal_prism", "Crystal Prism", 0xFFE0F2FE, 0xFF7DD3FC),
    STARDUST_HALO("stardust_halo", "Stardust Halo", 0xFFFDE047, 0xFFA855F7),
    PLASMA_WAVE("plasma_wave", "Plasma Wave", 0xFFF43F5E, 0xFF8B5CF6),
    OCEAN_TIDE("ocean_tide", "Ocean Tide", 0xFF06B6D4, 0xFF2DD4BF),
    SAKURA_ORBIT("sakura_orbit", "Sakura Orbit", 0xFFF472B6, 0xFFFBCFE8),
    OBSIDIAN_ECLIPSE("obsidian_eclipse", "Obsidian Eclipse", 0xFFF97316, 0xFF475569),
    ELECTRIC_ARC("electric_arc", "Electric Arc", 0xFF38BDF8, 0xFFE879F9),
    EMERALD_GUARDIAN("emerald_guardian", "Emerald Guardian", 0xFF059669, 0xFF6EE7B7),
    SUNSET_EMBER("sunset_ember", "Sunset Ember", 0xFFFB7185, 0xFFFBBF24),
    MONOCHROME_ZEN("monochrome_zen", "Monochrome Zen", 0xFFF8FAFC, 0xFF94A3B8),
    HOLOGRAM_GRID("hologram_grid", "Hologram Grid", 0xFF2DD4BF, 0xFF818CF8),
    ROSE_QUARTZ("rose_quartz", "Rose Quartz", 0xFFFB7185, 0xFFF9A8D4),
    HYPER_NOVA("hyper_nova", "Hyper Nova", 0xFFFF5F6D, 0xFFFFC371),
    VELVET_RING("velvet_ring", "Velvet Saturn", 0xFFA855F7, 0xFF22D3EE),
    ;

    companion object {
        fun fromId(id: String?): OrbDesign =
            entries.firstOrNull { it.id == id } ?: COSMIC_SPHERE
    }
}

/** Snapshot used to detect unsaved settings edits and revert cleanly on 'X' / Discard. */
data class SettingsSnapshot(
    val aiName: String,
    val userNickname: String,
    val personalityMode: PersonalityMode,
    val emotionMode: Emotion,
    val adaptiveEmotion: Boolean,
    val voiceSelectionMode: VoiceSelectionMode,
    val voiceOption: VoiceOption,
    val geminiVoice: String,
    val systemTtsVoiceName: String,
    val voiceSpeed: Float,
    val voicePitch: Float,
    val replyLanguage: String,
    val homeCity: String,
    val appThemePreset: AppThemePreset,
    val orbDesign: OrbDesign,
    val animationsEnabled: Boolean,
    val waveformEnabled: Boolean,
    val glassmorphismEnabled: Boolean,
    val lowEndPerformanceMode: Boolean,
    val infiniteMemoryMode: Boolean,
    val postTaskSilentMode: Boolean,
    val conversationalInterrupt: Boolean,
    val oneTimeInstallPermission: Boolean,
    val persistentMasterPermission: Boolean,
    val allowAutoSendMessages: Boolean,
    val centerUpwardScroll: Boolean,
    val continuousListening: Boolean,
    val backgroundServiceEnabled: Boolean,
    val floatingMascotEnabled: Boolean,
    val voiceBiometricsEnabled: Boolean,
    val productivityTrackingEnabled: Boolean,
    val allowAngerSelfClose: Boolean,
    val cloudBackupEnabled: Boolean,
    val uiLayoutStyle: UiLayoutStyle,
    val fontStyleOption: FontStyleOption,
    val fontColorOption: FontColorOption,
    val conversationStyle: ConversationStyle,
    val compactResponseMode: CompactResponseMode,
    val animationQuality: AnimationQuality,
    val backgroundWakeWordEnabled: Boolean,
)

/** Plain preferences (no API secrets). Persists RIN AI configuration cleanly. */
class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE).also { LiveModels.attach(context) }

    var model: String
        get() = prefs.getString("model", null)?.takeIf { it != DEFAULT_MODEL } ?: LiveModels.current()
        set(value) = prefs.edit().putString("model", value).apply()

    var voice: String
        get() = prefs.getString("voice", DEFAULT_FEMALE_GEMINI_VOICE) ?: DEFAULT_FEMALE_GEMINI_VOICE
        set(value) = prefs.edit().putString("voice", value).apply()

    var voiceSelectionMode: VoiceSelectionMode
        get() = VoiceSelectionMode.fromId(prefs.getString("voice_selection_mode", VoiceSelectionMode.DEFAULT_MODEL_DRIVEN.id))
        set(value) = prefs.edit().putString("voice_selection_mode", value.id).apply()

    var voiceOption: VoiceOption
        get() = VoiceOption.fromId(prefs.getString("voice_option", VoiceOption.GEMINI_FEMALE.id))
        set(value) = prefs.edit().putString("voice_option", value.id).apply()

    var systemTtsVoiceName: String
        get() = prefs.getString("system_tts_voice", "") ?: ""
        set(value) = prefs.edit().putString("system_tts_voice", value).apply()

    var voiceSpeed: Float
        get() = prefs.getFloat("voice_speed", 0.98f).coerceIn(0.6f, 1.5f)
        set(value) = prefs.edit().putFloat("voice_speed", value.coerceIn(0.6f, 1.5f)).apply()

    var voicePitch: Float
        get() = prefs.getFloat("voice_pitch", 1.06f).coerceIn(0.7f, 1.4f)
        set(value) = prefs.edit().putFloat("voice_pitch", value.coerceIn(0.7f, 1.4f)).apply()

    var replyLanguage: String
        get() = Languages.normalize(prefs.getString("reply_language", "bn"))
        set(value) = prefs.edit().putString("reply_language", Languages.normalize(value)).apply()

    var personalityMode: PersonalityMode
        get() = PersonalityMode.fromName(prefs.getString("personality_mode", PersonalityMode.GIRLFRIEND_MODE.name))
        set(value) = prefs.edit().putString("personality_mode", value.name).apply()

    var emotionMode: Emotion
        get() = Emotion.fromName(prefs.getString("emotion_mode", Emotion.CARING.name))
        set(value) = prefs.edit().putString("emotion_mode", value.name).apply()

    var adaptiveEmotion: Boolean
        get() = prefs.getBoolean("adaptive_emotion", true)
        set(value) = prefs.edit().putBoolean("adaptive_emotion", value).apply()

    var aiName: String
        get() = prefs.getString("ai_name", Branding.ASSISTANT_NAME)?.takeIf { it.isNotBlank() } ?: Branding.ASSISTANT_NAME
        set(value) = prefs.edit().putString("ai_name", value.trim().ifBlank { Branding.ASSISTANT_NAME }).apply()

    var userNickname: String
        get() = prefs.getString("user_nickname", "") ?: ""
        set(value) = prefs.edit().putString("user_nickname", value.trim().take(24)).apply()

    var aiProviderId: String
        get() = prefs.getString("ai_provider", "gemini") ?: "gemini"
        set(value) = prefs.edit().putString("ai_provider", value).apply()

    var aiChatModel: String
        get() = prefs.getString("ai_chat_model", "") ?: ""
        set(value) = prefs.edit().putString("ai_chat_model", value).apply()

    var geminiLiveMode: Boolean
        get() = prefs.getBoolean("gemini_live_mode", true)
        set(value) = prefs.edit().putBoolean("gemini_live_mode", value).apply()

    var customApiBaseUrl: String
        get() = prefs.getString("custom_api_base_url", DEFAULT_CUSTOM_API_URL) ?: DEFAULT_CUSTOM_API_URL
        set(value) = prefs.edit().putString("custom_api_base_url", value.trim().ifBlank { DEFAULT_CUSTOM_API_URL }).apply()

    var customApiModel: String
        get() = prefs.getString("custom_api_model", DEFAULT_CUSTOM_API_MODEL) ?: DEFAULT_CUSTOM_API_MODEL
        set(value) = prefs.edit().putString("custom_api_model", value.trim().ifBlank { DEFAULT_CUSTOM_API_MODEL }).apply()

    var customApiName: String
        get() = prefs.getString("custom_api_name", "Custom AI API") ?: "Custom AI API"
        set(value) = prefs.edit().putString("custom_api_name", value.trim().ifBlank { "Custom AI API" }).apply()

    var customApiAutoModel: Boolean
        get() = prefs.getBoolean("custom_api_auto_model", true)
        set(value) = prefs.edit().putBoolean("custom_api_auto_model", value).apply()

    /** Coding agent preferred model override (OpenAI/Claude/Custom/Gemini Pro). */
    var codingAgentModel: String
        get() = prefs.getString("coding_agent_model", DEFAULT_CODING_MODEL) ?: DEFAULT_CODING_MODEL
        set(value) = prefs.edit().putString("coding_agent_model", value.trim().ifBlank { DEFAULT_CODING_MODEL }).apply()

    // --- Requested Core & Upgrade Switches (M1 - M8 & Final Revisions) ---

    /** M8: Infinite / Maximum memory capacity & strict directive priority. */
    var infiniteMemoryMode: Boolean
        get() = prefs.getBoolean("infinite_memory_mode", true)
        set(value) = prefs.edit().putBoolean("infinite_memory_mode", value).apply()

    /** Stays silent (does not speak aloud) after completing device/assistant tasks. */
    var postTaskSilentMode: Boolean
        get() = prefs.getBoolean("post_task_silent_mode", false)
        set(value) = prefs.edit().putBoolean("post_task_silent_mode", value).apply()

    /** M1: Conversational interrupt + "Hey Rin" / "Rin stop" wake-word control. */
    var conversationalInterrupt: Boolean
        get() = prefs.getBoolean("conversational_interrupt", true)
        set(value) = prefs.edit().putBoolean("conversational_interrupt", value).apply()

    var wakeGateActive: Boolean
        get() = prefs.getBoolean("wake_gate_active", true)
        set(value) = prefs.edit().putBoolean("wake_gate_active", value).apply()

    /** M2: One-time app install authorization (manual toggle in Settings). */
    var oneTimeInstallPermission: Boolean
        get() = prefs.getBoolean("one_time_install_permission", false)
        set(value) = prefs.edit().putBoolean("one_time_install_permission", value).apply()

    /** Persistent master authorization across app sessions (manual toggle in Settings). */
    var persistentMasterPermission: Boolean
        get() = prefs.getBoolean("persistent_master_permission", false)
        set(value) = prefs.edit().putBoolean("persistent_master_permission", value).apply()

    /** Physics-based bouncing 3D floating mascot with radial quick menu (manual toggle in Settings). */
    var floatingMascotEnabled: Boolean
        get() = prefs.getBoolean("floating_mascot_enabled", false)
        set(value) = prefs.edit().putBoolean("floating_mascot_enabled", value).apply()

    /** Voice biometric verification (manual toggle in Settings). */
    var voiceBiometricsEnabled: Boolean
        get() = prefs.getBoolean("voice_biometrics_enabled", false)
        set(value) = prefs.edit().putBoolean("voice_biometrics_enabled", value).apply()

    var productivityTrackingEnabled: Boolean
        get() = prefs.getBoolean("productivity_tracking_enabled", true)
        set(value) = prefs.edit().putBoolean("productivity_tracking_enabled", value).apply()

    var lowEndPerformanceMode: Boolean
        get() = prefs.getBoolean("low_end_performance_mode", false)
        set(value) = prefs.edit().putBoolean("low_end_performance_mode", value).apply()

    /** Allow Rin to close session if user mistreats/angers AI (manual toggle in Settings). */
    var allowAngerSelfClose: Boolean
        get() = prefs.getBoolean("allow_anger_self_close", false)
        set(value) = prefs.edit().putBoolean("allow_anger_self_close", value).apply()

    var cloudBackupEnabled: Boolean
        get() = prefs.getBoolean("cloud_backup_enabled", false)
        set(value) = prefs.edit().putBoolean("cloud_backup_enabled", value).apply()

    var continuousListening: Boolean
        get() = prefs.getBoolean("continuous_listening", true)
        set(value) = prefs.edit().putBoolean("continuous_listening", value).apply()

    var allowAutoSendMessages: Boolean
        get() = prefs.getBoolean("allow_auto_send_messages", false)
        set(value) = prefs.edit().putBoolean("allow_auto_send_messages", value).apply()

    var centerUpwardScroll: Boolean
        get() = prefs.getBoolean("center_upward_scroll", true)
        set(value) = prefs.edit().putBoolean("center_upward_scroll", value).apply()

    /** M3/M4: 14 App Theme Presets, 23 3D ORB Designs, UI Layout Styles, Casual Fonts & Font Colors. */
    var appThemePreset: AppThemePreset
        get() = AppThemePreset.fromId(prefs.getString("app_theme_preset", AppThemePreset.COSMIC_CRIMSON.id))
        set(value) = prefs.edit().putString("app_theme_preset", value.id).apply()

    var orbDesign: OrbDesign
        get() = OrbDesign.fromId(prefs.getString("orb_design", OrbDesign.COSMIC_SPHERE.id))
        set(value) = prefs.edit().putString("orb_design", value.id).apply()

    var uiLayoutStyle: UiLayoutStyle
        get() = UiLayoutStyle.fromId(prefs.getString("ui_layout_style", UiLayoutStyle.COSMIC_STUDIO.id))
        set(value) = prefs.edit().putString("ui_layout_style", value.id).apply()

    var fontStyleOption: FontStyleOption
        get() = FontStyleOption.fromId(prefs.getString("font_style_option", FontStyleOption.CASUAL_ROUNDED.id))
        set(value) = prefs.edit().putString("font_style_option", value.id).apply()

    var fontColorOption: FontColorOption
        get() = FontColorOption.fromId(prefs.getString("font_color_option", FontColorOption.AUTO_CONTRAST.id))
        set(value) = prefs.edit().putString("font_color_option", value.id).apply()

    var conversationStyle: ConversationStyle
        get() = ConversationStyle.fromId(prefs.getString("conversation_style", ConversationStyle.NATURAL_EXPRESSIVE.id))
        set(value) = prefs.edit().putString("conversation_style", value.id).apply()

    var compactResponseMode: CompactResponseMode
        get() = CompactResponseMode.fromId(prefs.getString("compact_response_mode", CompactResponseMode.OFF.id))
        set(value) = prefs.edit().putString("compact_response_mode", value.id).apply()

    var animationQuality: AnimationQuality
        get() = AnimationQuality.fromId(prefs.getString("animation_quality", AnimationQuality.HIGH.id))
        set(value) {
            prefs.edit().putString("animation_quality", value.id).apply()
            animationsEnabled = value != AnimationQuality.OFF
            lowEndPerformanceMode = value == AnimationQuality.LOW
        }

    var backgroundWakeWordEnabled: Boolean
        get() = prefs.getBoolean("background_wake_word_enabled", false)
        set(value) = prefs.edit().putBoolean("background_wake_word_enabled", value).apply()

    var themePreference: ThemePreference
        get() = ThemePreference.fromId(prefs.getString("theme_preference", ThemePreference.DARK.id))
        set(value) = prefs.edit().putString("theme_preference", value.id).apply()

    var accentColor: AccentColorOption
        get() = AccentColorOption.fromId(prefs.getString("accent_color", AccentColorOption.CRIMSON.id))
        set(value) = prefs.edit().putString("accent_color", value.id).apply()

    var animationsEnabled: Boolean
        get() = prefs.getBoolean("animations_enabled", true)
        set(value) = prefs.edit().putBoolean("animations_enabled", value).apply()

    var waveformEnabled: Boolean
        get() = prefs.getBoolean("waveform_enabled", true)
        set(value) = prefs.edit().putBoolean("waveform_enabled", value).apply()

    var glassmorphismEnabled: Boolean
        get() = prefs.getBoolean("glassmorphism_enabled", true)
        set(value) = prefs.edit().putBoolean("glassmorphism_enabled", value).apply()

    var backgroundServiceEnabled: Boolean
        get() = prefs.getBoolean("background_service_enabled", true)
        set(value) = prefs.edit().putBoolean("background_service_enabled", value).apply()

    var halfDuplex: Boolean
        get() = prefs.getBoolean("half_duplex", true)
        set(value) = prefs.edit().putBoolean("half_duplex", value).apply()

    var analyticsConsent: Boolean?
        get() = if (prefs.contains("analytics_consent")) prefs.getBoolean("analytics_consent", false) else null
        set(value) = prefs.edit().apply { if (value == null) remove("analytics_consent") else putBoolean("analytics_consent", value) }.apply()

    val localCommands: Boolean get() = true

    var networkSpeech: Boolean
        get() = prefs.getBoolean("network_speech", false)
        set(value) = prefs.edit().putBoolean("network_speech", value).apply()

    var listenOnOpen: Boolean
        get() = prefs.getBoolean("listen_on_open", false)
        set(value) = prefs.edit().putBoolean("listen_on_open", value).apply()

    var briefingOn: Boolean
        get() = prefs.getBoolean("briefing_on", false)
        set(value) = prefs.edit().putBoolean("briefing_on", value).apply()

    var briefingApps: Set<String>
        get() = prefs.getStringSet("briefing_apps", emptySet()).orEmpty().toSet()
        set(value) = prefs.edit().putStringSet("briefing_apps", value).apply()

    var briefingPriority: Set<String>
        get() = prefs.getStringSet("briefing_priority", emptySet()).orEmpty().toSet()
        set(value) = prefs.edit().putStringSet("briefing_priority", value).apply()

    val routinesLearning: Boolean get() = false
    val routinesOn: Boolean get() = false

    var listenSeconds: Int
        get() = prefs.getInt("listen_seconds", if (continuousListening) 0 else app.shilex.android.local.ListenWindow.DEFAULT_SECONDS)
        set(value) = prefs.edit().putInt("listen_seconds", value).apply()

    var lockScreenUse: Boolean
        get() = prefs.getBoolean("lock_screen_use", true)
        set(value) = prefs.edit().putBoolean("lock_screen_use", value).apply()

    val learning: Boolean get() = false

    var onboarded: Boolean
        get() = prefs.getBoolean("onboarded", false)
        set(value) = prefs.edit().putBoolean("onboarded", value).apply()

    var listeningSign: String
        get() = SIGN_OFF
        set(_) = Unit

    var homeCity: String
        get() = prefs.getString("home_city", DEFAULT_HOME_CITY)?.takeIf { it.isNotBlank() } ?: DEFAULT_HOME_CITY
        set(value) = prefs.edit().putString("home_city", value.trim().ifBlank { DEFAULT_HOME_CITY }).apply()

    fun snapshot(): SettingsSnapshot = SettingsSnapshot(
        aiName = aiName,
        userNickname = userNickname,
        personalityMode = personalityMode,
        emotionMode = emotionMode,
        adaptiveEmotion = adaptiveEmotion,
        voiceSelectionMode = voiceSelectionMode,
        voiceOption = voiceOption,
        geminiVoice = voice,
        systemTtsVoiceName = systemTtsVoiceName,
        voiceSpeed = voiceSpeed,
        voicePitch = voicePitch,
        replyLanguage = replyLanguage,
        homeCity = homeCity,
        appThemePreset = appThemePreset,
        orbDesign = orbDesign,
        animationsEnabled = animationsEnabled,
        waveformEnabled = waveformEnabled,
        glassmorphismEnabled = glassmorphismEnabled,
        lowEndPerformanceMode = lowEndPerformanceMode,
        infiniteMemoryMode = infiniteMemoryMode,
        postTaskSilentMode = postTaskSilentMode,
        conversationalInterrupt = conversationalInterrupt,
        oneTimeInstallPermission = oneTimeInstallPermission,
        persistentMasterPermission = persistentMasterPermission,
        allowAutoSendMessages = allowAutoSendMessages,
        centerUpwardScroll = centerUpwardScroll,
        continuousListening = continuousListening,
        backgroundServiceEnabled = backgroundServiceEnabled,
        floatingMascotEnabled = floatingMascotEnabled,
        voiceBiometricsEnabled = voiceBiometricsEnabled,
        productivityTrackingEnabled = productivityTrackingEnabled,
        allowAngerSelfClose = allowAngerSelfClose,
        cloudBackupEnabled = cloudBackupEnabled,
        uiLayoutStyle = uiLayoutStyle,
        fontStyleOption = fontStyleOption,
        fontColorOption = fontColorOption,
        conversationStyle = conversationStyle,
        compactResponseMode = compactResponseMode,
        animationQuality = animationQuality,
        backgroundWakeWordEnabled = backgroundWakeWordEnabled,
    )

    fun restore(snap: SettingsSnapshot) {
        aiName = snap.aiName
        userNickname = snap.userNickname
        personalityMode = snap.personalityMode
        emotionMode = snap.emotionMode
        adaptiveEmotion = snap.adaptiveEmotion
        voiceSelectionMode = snap.voiceSelectionMode
        voiceOption = snap.voiceOption
        voice = snap.geminiVoice
        systemTtsVoiceName = snap.systemTtsVoiceName
        voiceSpeed = snap.voiceSpeed
        voicePitch = snap.voicePitch
        replyLanguage = snap.replyLanguage
        homeCity = snap.homeCity
        appThemePreset = snap.appThemePreset
        orbDesign = snap.orbDesign
        animationsEnabled = snap.animationsEnabled
        waveformEnabled = snap.waveformEnabled
        glassmorphismEnabled = snap.glassmorphismEnabled
        lowEndPerformanceMode = snap.lowEndPerformanceMode
        infiniteMemoryMode = snap.infiniteMemoryMode
        postTaskSilentMode = snap.postTaskSilentMode
        conversationalInterrupt = snap.conversationalInterrupt
        oneTimeInstallPermission = snap.oneTimeInstallPermission
        persistentMasterPermission = snap.persistentMasterPermission
        allowAutoSendMessages = snap.allowAutoSendMessages
        centerUpwardScroll = snap.centerUpwardScroll
        continuousListening = snap.continuousListening
        backgroundServiceEnabled = snap.backgroundServiceEnabled
        floatingMascotEnabled = snap.floatingMascotEnabled
        voiceBiometricsEnabled = snap.voiceBiometricsEnabled
        productivityTrackingEnabled = snap.productivityTrackingEnabled
        allowAngerSelfClose = snap.allowAngerSelfClose
        cloudBackupEnabled = snap.cloudBackupEnabled
        uiLayoutStyle = snap.uiLayoutStyle
        fontStyleOption = snap.fontStyleOption
        fontColorOption = snap.fontColorOption
        conversationStyle = snap.conversationStyle
        compactResponseMode = snap.compactResponseMode
        animationQuality = snap.animationQuality
        backgroundWakeWordEnabled = snap.backgroundWakeWordEnabled
    }

    /**
     * M5: Master Reset reverts all themes, UIs, ORB animations, and toggles to factory defaults.
     * Strictly excludes API keys in KeyVault — all 5 Gemini keys and custom/OpenAI/Claude keys stay saved!
     */
    fun masterResetKeepingApiKeys() {
        val keptOnboarded = onboarded
        val keptProvider = aiProviderId
        val keptChatModel = aiChatModel
        val keptCustomUrl = customApiBaseUrl
        val keptCustomModel = customApiModel
        val keptLiveMode = geminiLiveMode
        prefs.edit().clear().apply()
        onboarded = keptOnboarded
        aiProviderId = keptProvider
        aiChatModel = keptChatModel
        customApiBaseUrl = keptCustomUrl
        customApiModel = keptCustomModel
        geminiLiveMode = keptLiveMode
    }

    fun watch(onChange: () -> Unit): SharedPreferences.OnSharedPreferenceChangeListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> onChange() }
            .also(prefs::registerOnSharedPreferenceChangeListener)

    fun unwatch(listener: SharedPreferences.OnSharedPreferenceChangeListener) =
        prefs.unregisterOnSharedPreferenceChangeListener(listener)

    val speechLanguages: List<String> = listOf("bn-BD", "bn-IN", "en-IN", "en-US")

    companion object {
        const val DEFAULT_MODEL = "gemini-3.1-flash-live-preview"
        const val DEFAULT_FEMALE_GEMINI_VOICE = "Kore"
        const val DEFAULT_MALE_GEMINI_VOICE = "Puck"
        const val DEFAULT_HOME_CITY = "Brahmanbaria"
        const val DEFAULT_CUSTOM_API_URL = "https://openrouter.ai/api/v1"
        const val DEFAULT_CUSTOM_API_MODEL = "openai/gpt-4o-mini"
        const val DEFAULT_CODING_MODEL = "gemini-2.5-pro"
        const val SIGN_SMALL = "small"
        const val SIGN_BIG = "big"
        const val SIGN_OFF = "off"
    }
}
