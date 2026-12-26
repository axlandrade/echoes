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

data class ThemePreferences(
    val pureBlackAmoled: Boolean = false,
    val accentPalette: AccentPalette = AccentPalette.DYNAMIC_ALBUM,
    val nowPlayingStyle: NowPlayingStyle = NowPlayingStyle.ATMOSPHERIC_CLASSIC,
    val appIconVariant: AppIconVariant = AppIconVariant.DEFAULT_GRAPHITE,
    val sortOrder: SortOrder = SortOrder.TITLE_ASC,
    val supporterUnlocked: Boolean = false
)
