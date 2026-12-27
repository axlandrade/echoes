package com.echoes.music.ui

import android.app.Activity
import com.echoes.music.billing.SupporterManager
import com.echoes.music.billing.SupporterState
import com.echoes.music.data.repository.InitialPreferencesRepository
import com.echoes.music.domain.model.AppLanguage
import com.echoes.music.domain.model.NowPlayingStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
class MainViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeSupporterManager(initialUnlocked: Boolean) : SupporterManager {
        val unlockedFlow = MutableStateFlow(initialUnlocked)
        override val isSupporter: StateFlow<Boolean> = unlockedFlow
        override val state: StateFlow<SupporterState> = MutableStateFlow(
            SupporterState(isSupporter = initialUnlocked)
        )

        override suspend fun refreshStatus() = Unit
        override suspend fun launchSupportFlow(activity: Activity) = Unit
        override suspend fun restorePurchases() = Unit
        override fun clearStatusMessage() = Unit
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
    fun `completing language onboarding marks hasSelectedLanguage true and invokes locale callback`() = runTest {
        val prefsRepo = InitialPreferencesRepository()
        val supporter = FakeSupporterManager(initialUnlocked = true)
        var appliedLanguage: AppLanguage? = null

        val viewModel = MainViewModel(
            preferencesRepository = prefsRepo,
            supporterManager = supporter,
            onApplyAppLanguage = { appliedLanguage = it }
        )

        assertTrue(viewModel.uiState.value.isPreferencesLoaded)
        assertFalse(viewModel.uiState.value.themePreferences.hasSelectedLanguage)

        viewModel.completeLanguageOnboarding(AppLanguage.PORTUGUESE_BR)

        assertTrue(viewModel.uiState.value.themePreferences.hasSelectedLanguage)
        assertEquals(AppLanguage.PORTUGUESE_BR, viewModel.uiState.value.themePreferences.appLanguage)
        assertEquals(AppLanguage.PORTUGUESE_BR, appliedLanguage)
    }

    @Test
    fun `effectiveNowPlayingStyle updates reactively when toggled in FOSS or unlocked Play`() = runTest {
        val prefsRepo = InitialPreferencesRepository()
        val supporter = FakeSupporterManager(initialUnlocked = true)
        val viewModel = MainViewModel(
            preferencesRepository = prefsRepo,
            supporterManager = supporter
        )

        assertEquals(NowPlayingStyle.ATMOSPHERIC_CLASSIC, viewModel.uiState.value.effectiveNowPlayingStyle)

        prefsRepo.setNowPlayingStyle(NowPlayingStyle.MINIMAL_EDGE)
        assertEquals(NowPlayingStyle.MINIMAL_EDGE, viewModel.uiState.value.effectiveNowPlayingStyle)

        // When locked, falls back safely to ATMOSPHERIC_CLASSIC; when unlocked again, restores MINIMAL_EDGE
        supporter.unlockedFlow.value = false
        assertEquals(NowPlayingStyle.ATMOSPHERIC_CLASSIC, viewModel.uiState.value.effectiveNowPlayingStyle)

        supporter.unlockedFlow.value = true
        assertEquals(NowPlayingStyle.MINIMAL_EDGE, viewModel.uiState.value.effectiveNowPlayingStyle)
    }
}
