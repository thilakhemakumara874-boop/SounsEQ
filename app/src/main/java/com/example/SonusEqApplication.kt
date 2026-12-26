package com.example

import android.app.Application
import com.example.audio.GlobalAudioEffectEngine
import com.example.data.PresetRepository
import com.example.data.SettingsDataStore
import com.example.data.SonusDatabase

class AppContainer(application: Application) {
    val database: SonusDatabase by lazy { SonusDatabase.getInstance(application) }
    val presetRepository: PresetRepository by lazy { PresetRepository(database.presetDao()) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(application) }
    val audioEngine: GlobalAudioEffectEngine by lazy { GlobalAudioEffectEngine(application) }
}

class SonusEqApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
