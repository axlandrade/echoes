package com.echoes.music

import android.app.Application
import android.content.Context
import com.echoes.music.billing.BillingProvider
import com.echoes.music.billing.SupporterManager
import com.echoes.music.data.repository.DataStorePreferencesRepository
import com.echoes.music.data.repository.MediaStoreAudioRepository
import com.echoes.music.domain.repository.AudioLibraryRepository
import com.echoes.music.domain.repository.PreferencesRepository
import com.echoes.music.player.Media3PlayerController
import com.echoes.music.player.PlayerController

class AppContainer(context: Context) {
    val audioLibraryRepository: AudioLibraryRepository = MediaStoreAudioRepository(context)
    val preferencesRepository: PreferencesRepository = DataStorePreferencesRepository(
        context = context,
        defaultSupporterUnlocked = BuildConfig.DISTRIBUTION_CHANNEL == "foss"
    )
    val supporterManager: SupporterManager = BillingProvider.create(
        context = context,
        preferencesRepository = preferencesRepository
    )
    val playerController: PlayerController = Media3PlayerController(context)
}

class EchoesApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
