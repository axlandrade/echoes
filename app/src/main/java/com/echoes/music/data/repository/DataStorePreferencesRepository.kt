package com.echoes.music.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.AppLanguage
import com.echoes.music.domain.model.LibraryFilterDefaults
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.SortOrder
import com.echoes.music.domain.model.ThemeMode
import com.echoes.music.domain.model.ThemePreferences
import com.echoes.music.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.echoesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "echoes_preferences"
)

/**
 * Persistent [PreferencesRepository] backed by Jetpack DataStore Preferences.
 */
class DataStorePreferencesRepository(
    private val dataStore: DataStore<Preferences>,
    private val defaultSupporterUnlocked: Boolean = false
) : PreferencesRepository {

    constructor(
        context: Context,
        defaultSupporterUnlocked: Boolean = false
    ) : this(
        dataStore = context.applicationContext.echoesDataStore,
        defaultSupporterUnlocked = defaultSupporterUnlocked
    )

    override val themePreferences: Flow<ThemePreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            ThemePreferences(
                pureBlackAmoled = prefs[KEY_PURE_BLACK_AMOLED] ?: false,
                accentPalette = parseEnumOrDefault(
                    raw = prefs[KEY_ACCENT_PALETTE],
                    default = AccentPalette.DYNAMIC_ALBUM
                ),
                nowPlayingStyle = parseEnumOrDefault(
                    raw = prefs[KEY_NOW_PLAYING_STYLE],
                    default = NowPlayingStyle.ATMOSPHERIC_CLASSIC
                ),
                appIconVariant = parseEnumOrDefault(
                    raw = prefs[KEY_APP_ICON_VARIANT],
                    default = AppIconVariant.DEFAULT_GRAPHITE
                ),
                sortOrder = parseEnumOrDefault(
                    raw = prefs[KEY_SORT_ORDER],
                    default = SortOrder.TITLE_ASC
                ),
                supporterUnlocked = prefs[KEY_SUPPORTER_UNLOCKED] ?: defaultSupporterUnlocked,
                hasSelectedLanguage = prefs[KEY_HAS_SELECTED_LANGUAGE] ?: false,
                appLanguage = parseEnumOrDefault(
                    raw = prefs[KEY_APP_LANGUAGE],
                    default = AppLanguage.ENGLISH
                ),
                themeMode = parseEnumOrDefault(
                    raw = prefs[KEY_THEME_MODE],
                    default = ThemeMode.DARK
                ),
                excludedFolders = prefs[KEY_EXCLUDED_FOLDERS] ?: emptySet(),
                minDurationFilterEnabled = prefs[KEY_MIN_DURATION_ENABLED]
                    ?: LibraryFilterDefaults.MIN_DURATION_ENABLED,
                minDurationSeconds = prefs[KEY_MIN_DURATION_SECONDS]
                    ?: LibraryFilterDefaults.MIN_DURATION_SECONDS,
                hasCompletedLibrarySetup = prefs[KEY_LIBRARY_SETUP_DONE] ?: false
            )
        }

    override suspend fun setPureBlackAmoled(enabled: Boolean) {
        dataStore.edit { it[KEY_PURE_BLACK_AMOLED] = enabled }
    }

    override suspend fun setAccentPalette(palette: AccentPalette) {
        dataStore.edit { it[KEY_ACCENT_PALETTE] = palette.name }
    }

    override suspend fun setNowPlayingStyle(style: NowPlayingStyle) {
        dataStore.edit { it[KEY_NOW_PLAYING_STYLE] = style.name }
    }

    override suspend fun setAppIconVariant(variant: AppIconVariant) {
        dataStore.edit { it[KEY_APP_ICON_VARIANT] = variant.name }
    }

    override suspend fun setSortOrder(sortOrder: SortOrder) {
        dataStore.edit { it[KEY_SORT_ORDER] = sortOrder.name }
    }

    override suspend fun setSupporterUnlocked(unlocked: Boolean) {
        dataStore.edit { it[KEY_SUPPORTER_UNLOCKED] = unlocked }
    }

    override suspend fun setAppLanguage(language: AppLanguage) {
        dataStore.edit {
            it[KEY_APP_LANGUAGE] = language.name
            it[KEY_HAS_SELECTED_LANGUAGE] = true
        }
    }

    override suspend fun completeLanguageOnboarding(language: AppLanguage) {
        dataStore.edit {
            it[KEY_APP_LANGUAGE] = language.name
            it[KEY_HAS_SELECTED_LANGUAGE] = true
        }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[KEY_THEME_MODE] = mode.name }
    }

    override suspend fun setFolderExcluded(folderPath: String, excluded: Boolean) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_EXCLUDED_FOLDERS] ?: emptySet()
            prefs[KEY_EXCLUDED_FOLDERS] = if (excluded) current + folderPath else current - folderPath
        }
    }

    override suspend fun setMinDurationFilterEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_MIN_DURATION_ENABLED] = enabled }
    }

    override suspend fun setMinDurationSeconds(seconds: Int) {
        dataStore.edit { it[KEY_MIN_DURATION_SECONDS] = seconds.coerceAtLeast(0) }
    }

    override suspend fun completeLibrarySetup(useDefaults: Boolean) {
        dataStore.edit { prefs ->
            if (useDefaults) {
                prefs[KEY_EXCLUDED_FOLDERS] = emptySet()
                prefs[KEY_MIN_DURATION_ENABLED] = LibraryFilterDefaults.MIN_DURATION_ENABLED
                prefs[KEY_MIN_DURATION_SECONDS] = LibraryFilterDefaults.MIN_DURATION_SECONDS
            }
            prefs[KEY_LIBRARY_SETUP_DONE] = true
        }
    }

    companion object {
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_EXCLUDED_FOLDERS = stringSetPreferencesKey("excluded_folders")
        private val KEY_MIN_DURATION_ENABLED = booleanPreferencesKey("min_duration_enabled")
        private val KEY_MIN_DURATION_SECONDS = intPreferencesKey("min_duration_seconds")
        private val KEY_LIBRARY_SETUP_DONE = booleanPreferencesKey("library_setup_done")
        private val KEY_PURE_BLACK_AMOLED = booleanPreferencesKey("pure_black_amoled")
        private val KEY_ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        private val KEY_NOW_PLAYING_STYLE = stringPreferencesKey("now_playing_style")
        private val KEY_APP_ICON_VARIANT = stringPreferencesKey("app_icon_variant")
        private val KEY_SORT_ORDER = stringPreferencesKey("sort_order")
        private val KEY_SUPPORTER_UNLOCKED = booleanPreferencesKey("supporter_unlocked")
        private val KEY_HAS_SELECTED_LANGUAGE = booleanPreferencesKey("has_selected_language")
        private val KEY_APP_LANGUAGE = stringPreferencesKey("app_language")

        internal inline fun <reified T : Enum<T>> parseEnumOrDefault(
            raw: String?,
            default: T
        ): T {
            if (raw.isNullOrBlank()) return default
            return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
        }
    }
}
