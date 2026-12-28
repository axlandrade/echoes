package com.echoes.music.domain.model

enum class AccentPalette(val requiresSupporter: Boolean) {
    DYNAMIC_ALBUM(requiresSupporter = false),
    ECHO_VIOLET(requiresSupporter = false),
    AURORA_TEAL(requiresSupporter = true),
    AMBER_GLOW(requiresSupporter = true),
    ROSE_NEBULA(requiresSupporter = true)
}

enum class NowPlayingStyle(val requiresSupporter: Boolean) {
    ATMOSPHERIC_CLASSIC(requiresSupporter = false),
    MINIMAL_EDGE(requiresSupporter = true)
}

enum class AppIconVariant(
    val aliasClassName: String,
    val requiresSupporter: Boolean
) {
    DEFAULT_GRAPHITE(
        aliasClassName = "com.echoes.music.MainActivityDefault",
        requiresSupporter = false
    ),
    AMOLED_AMBER(
        aliasClassName = "com.echoes.music.MainActivityAmber",
        requiresSupporter = true
    ),
    AURORA_TEAL(
        aliasClassName = "com.echoes.music.MainActivityAurora",
        requiresSupporter = true
    )
}

enum class AppLanguage(val languageTag: String) {
    ENGLISH(languageTag = "en"),
    PORTUGUESE_BR(languageTag = "pt-BR");

    companion object {
        fun fromTag(tag: String?): AppLanguage? {
            if (tag.isNullOrBlank()) return null
            return if (tag.lowercase().startsWith("pt")) {
                PORTUGUESE_BR
            } else if (tag.lowercase().startsWith("en")) {
                ENGLISH
            } else {
                null
            }
        }
    }
}

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

object LibraryFilterDefaults {
    const val MIN_DURATION_ENABLED = true
    const val MIN_DURATION_SECONDS = 30
    val MIN_DURATION_OPTIONS = listOf(15, 30, 60)
}

data class ThemePreferences(
    val pureBlackAmoled: Boolean = false,
    val accentPalette: AccentPalette = AccentPalette.DYNAMIC_ALBUM,
    val nowPlayingStyle: NowPlayingStyle = NowPlayingStyle.ATMOSPHERIC_CLASSIC,
    val appIconVariant: AppIconVariant = AppIconVariant.DEFAULT_GRAPHITE,
    val sortOrder: SortOrder = SortOrder.TITLE_ASC,
    val supporterUnlocked: Boolean = false,
    val hasSelectedLanguage: Boolean = false,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val excludedFolders: Set<String> = emptySet(),
    val minDurationFilterEnabled: Boolean = LibraryFilterDefaults.MIN_DURATION_ENABLED,
    val minDurationSeconds: Int = LibraryFilterDefaults.MIN_DURATION_SECONDS,
    val hasCompletedLibrarySetup: Boolean = false
) {
    /** Effective minimum duration in milliseconds (0 when the filter is disabled). */
    val minDurationMs: Long
        get() = if (minDurationFilterEnabled) minDurationSeconds * 1_000L else 0L
}
