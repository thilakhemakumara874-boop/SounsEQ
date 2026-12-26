package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SonusEqApplication
import com.example.audio.DspEngineStatus
import com.example.audio.EqualizerForegroundService
import com.example.audio.OutputDeviceInfo
import com.example.data.BuiltInPresets
import com.example.data.EqPresetModel
import com.example.data.EqualizerSettings
import com.example.data.ReverbPresetModel
import com.example.data.ReverbSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RackPage {
    EQUALIZER,
    TONE_VOLUME,
    REVERB
}

enum class MainDestination {
    RACK,
    PRESETS,
    OUTPUT,
    SETTINGS
}

class EqualizerViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SonusEqApplication
    private val settingsStore = app.container.settingsDataStore
    private val presetRepository = app.container.presetRepository
    private val audioEngine = app.container.audioEngine

    private val _settings = MutableStateFlow(EqualizerSettings())
    val settings: StateFlow<EqualizerSettings> = _settings.asStateFlow()

    private val _activeDestination = MutableStateFlow(MainDestination.RACK)
    val activeDestination: StateFlow<MainDestination> = _activeDestination.asStateFlow()

    private val _activeRackPage = MutableStateFlow(RackPage.EQUALIZER)
    val activeRackPage: StateFlow<RackPage> = _activeRackPage.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val customPresets: StateFlow<List<EqPresetModel>> = presetRepository.customPresets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val builtInEqPresets: List<EqPresetModel> = BuiltInPresets.eqPresets
    val reverbPresets: List<ReverbPresetModel> = BuiltInPresets.reverbPresets

    val dspStatus: StateFlow<DspEngineStatus> = audioEngine.status
    val outputDevice: StateFlow<OutputDeviceInfo> = audioEngine.outputDevice
    val mediaVolumePercent: StateFlow<Float> = audioEngine.mediaVolumePercent
    val spectrumBands: StateFlow<FloatArray> = audioEngine.spectrumBands
    val peakLevel: StateFlow<Float> = audioEngine.peakLevel

    private var persistJob: Job? = null

    init {
        audioEngine.initialize()
        viewModelScope.launch {
            val saved = settingsStore.settingsFlow.first()
            _settings.value = saved
            audioEngine.applySettings(saved)
            if (saved.keepAliveService) {
                EqualizerForegroundService.start(app)
            }
        }
    }

    fun selectDestination(destination: MainDestination) {
        _activeDestination.value = destination
    }

    fun selectRackPage(page: RackPage) {
        _activeRackPage.value = page
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(message: String) {
        _toastMessage.value = message
    }

    private fun updateSettings(
        persistImmediately: Boolean = false,
        transform: (EqualizerSettings) -> EqualizerSettings
    ) {
        val next = transform(_settings.value)
        _settings.value = next
        audioEngine.applySettings(next)

        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            if (!persistImmediately) delay(180)
            settingsStore.saveSettings(next)
        }
    }

    fun toggleMaster() {
        updateSettings(persistImmediately = true) {
            it.copy(masterEnabled = !it.masterEnabled)
        }
    }

    fun toggleEq() {
        updateSettings(persistImmediately = true) {
            it.copy(eqEnabled = !it.eqEnabled)
        }
    }

    fun toggleTone() {
        updateSettings(persistImmediately = true) {
            it.copy(toneEnabled = !it.toneEnabled)
        }
    }

    fun toggleLimiter() {
        updateSettings(persistImmediately = true) {
            it.copy(limiterEnabled = !it.limiterEnabled)
        }
    }

    fun toggleReverb() {
        updateSettings(persistImmediately = true) {
            it.copy(reverbEnabled = !it.reverbEnabled)
        }
    }

    fun toggleMono() {
        updateSettings(persistImmediately = true) {
            it.copy(monoEnabled = !it.monoEnabled)
        }
    }

    fun setPreamp(db: Float) {
        updateSettings { s ->
            s.copy(
                preampDb = db.coerceIn(-s.maxGainDb, s.maxGainDb),
                activePresetName = "Custom"
            )
        }
    }

    fun setBandGain(index: Int, db: Float) {
        if (index !in 0..9) return
        updateSettings { s ->
            val clamped = db.coerceIn(-s.maxGainDb, s.maxGainDb)
            val updatedBands = s.bandsDb.toMutableList().apply { this[index] = clamped }
            s.copy(
                bandsDb = updatedBands,
                activePresetName = "Custom"
            )
        }
    }

    fun setBassPercent(percent: Float) {
        updateSettings { it.copy(bassPercent = percent.coerceIn(0f, 100f)) }
    }

    fun setTreblePercent(percent: Float) {
        updateSettings { it.copy(treblePercent = percent.coerceIn(0f, 100f)) }
    }

    fun setBalance(balance: Float) {
        updateSettings { it.copy(balance = balance.coerceIn(-1f, 1f)) }
    }

    fun setStereoExpand(percent: Float) {
        updateSettings {
            it.copy(
                stereoExpandPercent = percent.coerceIn(0f, 100f),
                monoEnabled = if (percent > 1f) false else it.monoEnabled
            )
        }
    }

    fun setMediaVolume(percent: Float) {
        audioEngine.setMediaVolumePercent(percent)
    }

    fun updateReverb(transform: (ReverbSettings) -> ReverbSettings) {
        updateSettings { s ->
            s.copy(
                reverb = transform(s.reverb),
                activeReverbPresetName = "Custom"
            )
        }
    }

    fun applyEqPreset(preset: EqPresetModel) {
        updateSettings(persistImmediately = true) { s ->
            val clampedBands = preset.bandsDb.map { it.coerceIn(-s.maxGainDb, s.maxGainDb) }
            s.copy(
                preampDb = preset.preampDb.coerceIn(-s.maxGainDb, s.maxGainDb),
                bandsDb = clampedBands,
                bassPercent = preset.bassPercent,
                treblePercent = preset.treblePercent,
                stereoExpandPercent = preset.stereoExpandPercent,
                reverb = if (preset.isBuiltIn) s.reverb else preset.reverb,
                reverbEnabled = if (preset.isBuiltIn) s.reverbEnabled else preset.reverbEnabled,
                eqEnabled = true,
                activePresetName = preset.name
            )
        }
        showToast("Applied ${preset.name}")
    }

    fun applyReverbPreset(preset: ReverbPresetModel) {
        updateSettings(persistImmediately = true) { s ->
            s.copy(
                reverb = preset.settings,
                reverbEnabled = preset.name != "Off",
                activeReverbPresetName = preset.name
            )
        }
        showToast("Reverb: ${preset.name}")
    }

    fun saveCustomPreset(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val snapshot = _settings.value
        viewModelScope.launch {
            presetRepository.savePreset(clean, snapshot)
            updateSettings(persistImmediately = true) { it.copy(activePresetName = clean) }
            showToast("Saved \"$clean\"")
        }
    }

    fun deleteCustomPreset(preset: EqPresetModel) {
        viewModelScope.launch {
            presetRepository.deletePreset(preset.id)
            showToast("Deleted \"${preset.name}\"")
        }
    }

    fun resetEqualizerFlat() {
        updateSettings(persistImmediately = true) {
            it.copy(
                preampDb = 0f,
                bandsDb = List(10) { 0f },
                activePresetName = "Flat"
            )
        }
        showToast("EQ reset to Flat")
    }

    fun resetToneAndOutput() {
        updateSettings(persistImmediately = true) {
            it.copy(
                bassPercent = 0f,
                treblePercent = 0f,
                balance = 0f,
                stereoExpandPercent = 0f,
                monoEnabled = false
            )
        }
        showToast("Tone & stereo reset")
    }

    fun resetReverb() {
        updateSettings(persistImmediately = true) {
            it.copy(
                reverb = ReverbSettings(),
                reverbEnabled = false,
                activeReverbPresetName = "Off"
            )
        }
        showToast("Reverb reset")
    }

    fun setMaxGainDb(maxGain: Float) {
        val normalized = if (maxGain <= 12f) 12f else 15f
        updateSettings(persistImmediately = true) { s ->
            s.copy(
                maxGainDb = normalized,
                preampDb = s.preampDb.coerceIn(-normalized, normalized),
                bandsDb = s.bandsDb.map { it.coerceIn(-normalized, normalized) }
            )
        }
    }

    fun setLimiterStrength(strength: Float) {
        updateSettings { it.copy(limiterStrength = strength.coerceIn(0f, 1f)) }
    }

    fun setKeepAliveService(enabled: Boolean) {
        updateSettings(persistImmediately = true) { it.copy(keepAliveService = enabled) }
        if (enabled) {
            EqualizerForegroundService.start(app)
            showToast("Background DSP service enabled")
        } else {
            EqualizerForegroundService.stop(app)
            showToast("Background DSP service stopped")
        }
    }

    fun toggleTestAudio() {
        audioEngine.toggleTestAudio()
    }

    fun stopTestAudio() {
        audioEngine.stopTestAudio()
    }

    fun refreshAudioState() {
        audioEngine.refreshVolume()
        audioEngine.refreshPermissionAndVisualizer()
    }

    fun reattachDsp() {
        audioEngine.reattachEffects()
        showToast("DSP engine re-attached")
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.stopTestAudio()
    }
}
