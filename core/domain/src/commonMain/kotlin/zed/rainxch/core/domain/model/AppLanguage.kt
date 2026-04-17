package zed.rainxch.core.domain.model

/**
 * Supported app languages.
 * null means "follow system" (default).
 */
enum class AppLanguage(
    val displayName: String,
    /** Language tag like "en", "zh-CN", "zh-TW", "ja", etc. Null = system default */
    val languageTag: String?,
) {
    SYSTEM("跟随系统", null),
    ENGLISH("English", "en"),
    SIMPLIFIED_CHINESE("简体中文", "zh-CN"),
    TRADITIONAL_CHINESE("繁體中文", "zh-TW"),
    JAPANESE("日本語", "ja"),
    KOREAN("한국어", "ko"),
    FRENçais("Français", "fr"),
    ESPAÑOL("Español", "es"),
    RUSSIAN("Русский", "ru"),
    ARABIC("العربية", "ar"),
    BENGALI("বাংলা", "bn"),
    HINDI("हिन्दी", "hi"),
    ITALIANO("Italiano", "it"),
    POLSKI("Polski", "pl"),
    TÜRKÇE("Türkçe", "tr");

    companion object {
        fun fromName(name: String?): AppLanguage =
            entries.firstOrNull { it.name == name }
                ?: SYSTEM
    }
}
