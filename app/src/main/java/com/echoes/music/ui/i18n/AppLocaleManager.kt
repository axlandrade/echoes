package com.echoes.music.ui.i18n

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.echoes.music.domain.model.AppLanguage
import java.util.Locale

object AppLocaleManager {

    /**
     * Applies the chosen application locale via the official AndroidX AppCompat API,
     * delegating to OS LocaleManager on Android 13+ and AppLocalesMetadataHolderService on Android 12 and older.
     */
    fun applyLanguage(language: AppLanguage) {
        val targetLocales = LocaleListCompat.forLanguageTags(language.languageTag)
        if (AppCompatDelegate.getApplicationLocales() != targetLocales) {
            AppCompatDelegate.setApplicationLocales(targetLocales)
        }
    }

    /**
     * Resolves the currently active app language (if set in Android 13+ system settings or AppCompat),
     * falling back to the device's system default language.
     */
    fun resolveCurrentLanguage(): AppLanguage {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        if (!appLocales.isEmpty) {
            val tag = appLocales.toLanguageTags()
            AppLanguage.fromTag(tag)?.let { return it }
        }
        val systemLang = Locale.getDefault().language
        return AppLanguage.fromTag(systemLang) ?: AppLanguage.ENGLISH
    }
}
