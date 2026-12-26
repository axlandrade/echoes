package com.echoes.music.ui.settings

import android.app.Activity
import com.echoes.music.billing.SupporterManager
import com.echoes.music.billing.SupporterState
import com.echoes.music.data.repository.InitialPreferencesRepository
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.NowPlayingStyle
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeSupporterManager(initialSupporter: Boolean) : SupporterManager {
        private val _state = MutableStateFlow(
            SupporterState(
                isSupporter = initialSupporter,
                formattedPrice = "R$ 14,90",
                isBillingAvailable = true,
                distributionChannel = "play"
            )
        )
        override val state: StateFlow<SupporterState> = _state

        override suspend fun refreshStatus() = Unit

        override suspend fun launchSupportFlow(activity: Activity) {
            _state.value = _state.value.copy(isSupporter = true)
        }

        override suspend fun restorePurchases() {
            _state.value = _state.value.copy(isSupporter = true)
        }

        override fun clearStatusMessage() {
            _state.value = _state.value.copy(statusMessage = null)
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
    fun `when not supporter, tapping supporter cosmetics enables live preview without persisting`() = runTest {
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

        // Free palette persists immediately
        viewModel.selectAccentPalette(AccentPalette.ECHO_VIOLET)
        assertEquals(AccentPalette.ECHO_VIOLET, prefsRepo.themePreferences.first().accentPalette)
        assertFalse(viewModel.uiState.value.isShowingLockedPreview)

        // Supporter cosmetics enter live preview without mutating saved preferences
        viewModel.selectPureBlackAmoled(true)
        viewModel.selectAccentPalette(AccentPalette.AURORA_TEAL)
        viewModel.selectNowPlayingStyle(NowPlayingStyle.MINIMAL_EDGE)
        viewModel.selectAppIconVariant(AppIconVariant.AMOLED_AMBER)

        assertTrue(viewModel.uiState.value.isShowingLockedPreview)
        assertTrue(viewModel.uiState.value.previewPureBlackAmoled)
        assertEquals(AccentPalette.AURORA_TEAL, viewModel.uiState.value.previewAccentPalette)
        assertEquals(NowPlayingStyle.MINIMAL_EDGE, viewModel.uiState.value.previewNowPlayingStyle)

        // Saved preferences remain untouched
        assertFalse(prefsRepo.themePreferences.first().pureBlackAmoled)
        assertEquals(AccentPalette.ECHO_VIOLET, prefsRepo.themePreferences.first().accentPalette)
        assertEquals(null, appliedIcon)

        // Resetting preview restores clean state
        viewModel.resetLockedPreview()
        assertFalse(viewModel.uiState.value.isShowingLockedPreview)
        assertFalse(viewModel.uiState.value.previewPureBlackAmoled)
    }

    @Test
    fun `when supporter is unlocked, all cosmetics persist and launcher icon callback fires`() = runTest {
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
        assertTrue(viewModel.uiState.value.supporterState.isSupporter)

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
