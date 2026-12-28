package com.echoes.music.ui.settings

import android.app.Activity
import com.echoes.music.billing.SupporterManager
import com.echoes.music.billing.SupporterState
import com.echoes.music.data.repository.InitialPreferencesRepository
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeSupporterManager(initialSupporter: Boolean) : SupporterManager {
        private val _isSupporter = MutableStateFlow(initialSupporter)
        override val isSupporter: StateFlow<Boolean> = _isSupporter

        private val _state = MutableStateFlow(
            SupporterState(
                isSupporter = initialSupporter,
                formattedPrice = "R$ 14,90",
                isBillingAvailable = true
            )
        )
        override val state: StateFlow<SupporterState> = _state

        override suspend fun refreshStatus() = Unit

        override suspend fun launchSupportFlow(activity: Activity) {
            setUnlocked(true)
        }

        override suspend fun restorePurchases() {
            setUnlocked(true)
        }

        override fun clearStatusMessage() {
            _state.value = _state.value.copy(statusMessage = null)
        }

        private fun setUnlocked(unlocked: Boolean) {
            _isSupporter.value = unlocked
            _state.value = _state.value.copy(isSupporter = unlocked)
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when isSupporter is false, free cosmetics persist while supporter cosmetics remain locked`() = runTest {
        val prefsRepo = InitialPreferencesRepository()
        val supporterManager = FakeSupporterManager(initialSupporter = false)
        var appliedIcon: AppIconVariant? = null

        val viewModel = SettingsViewModel(
            preferencesRepository = prefsRepo,
            supporterManager = supporterManager,
            onApplyLauncherIcon = { appliedIcon = it }
        )

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        assertFalse(viewModel.uiState.value.isSupporter)

        // Free palette and Light/System theme modes persist immediately
        viewModel.selectAccentPalette(AccentPalette.ECHO_VIOLET)
        viewModel.selectThemeMode(ThemeMode.LIGHT)
        assertEquals(AccentPalette.ECHO_VIOLET, prefsRepo.themePreferences.first().accentPalette)
        assertEquals(ThemeMode.LIGHT, prefsRepo.themePreferences.first().themeMode)

        // Supporter-only cosmetics are strictly ignored while locked
        viewModel.selectPureBlackAmoled(true)
        viewModel.selectAccentPalette(AccentPalette.AURORA_TEAL)
        viewModel.selectNowPlayingStyle(NowPlayingStyle.MINIMAL_EDGE)
        viewModel.selectAppIconVariant(AppIconVariant.AMOLED_AMBER)

        val saved = prefsRepo.themePreferences.first()
        assertFalse(saved.pureBlackAmoled)
        assertEquals(AccentPalette.ECHO_VIOLET, saved.accentPalette)
        assertEquals(NowPlayingStyle.ATMOSPHERIC_CLASSIC, saved.nowPlayingStyle)
        assertEquals(AppIconVariant.DEFAULT_GRAPHITE, saved.appIconVariant)
        assertNull(appliedIcon)
    }

    @Test
    fun `when isSupporter is true, all cosmetic extras persist and launcher icon callback fires`() = runTest {
        val prefsRepo = InitialPreferencesRepository()
        val supporterManager = FakeSupporterManager(initialSupporter = false)
        var appliedIcon: AppIconVariant? = null

        val viewModel = SettingsViewModel(
            preferencesRepository = prefsRepo,
            supporterManager = supporterManager,
            onApplyLauncherIcon = { appliedIcon = it }
        )

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.restorePurchases()
        assertTrue(viewModel.uiState.value.isSupporter)

        viewModel.selectPureBlackAmoled(true)
        viewModel.selectAccentPalette(AccentPalette.AMBER_GLOW)
        viewModel.selectNowPlayingStyle(NowPlayingStyle.MINIMAL_EDGE)
        viewModel.selectAppIconVariant(AppIconVariant.AURORA_TEAL)

        val saved = prefsRepo.themePreferences.first()
        assertTrue(saved.pureBlackAmoled)
        assertEquals(AccentPalette.AMBER_GLOW, saved.accentPalette)
        assertEquals(NowPlayingStyle.MINIMAL_EDGE, saved.nowPlayingStyle)
        assertEquals(AppIconVariant.AURORA_TEAL, saved.appIconVariant)
        assertEquals(AppIconVariant.AURORA_TEAL, appliedIcon)
    }
}
