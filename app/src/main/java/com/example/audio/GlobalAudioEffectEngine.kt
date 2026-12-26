package com.example.audio

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.EnvironmentalReverb
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.media.audiofx.Visualizer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.EqualizerSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.log10
import kotlin.math.sin
import kotlin.random.Random

class GlobalAudioEffectEngine(private val context: Context) {

    private val tag = "GlobalAudioEffectEngine"
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var dynamicsProcessing: DynamicsProcessing? = null
    private var legacyEqualizer: Equalizer? = null
    private var legacyBassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var environmentalReverb: EnvironmentalReverb? = null
    private var visualizer: Visualizer? = null

    private var testToneJob: Job? = null
    private var testAudioTrack: AudioTrack? = null

    private var lastSettings: EqualizerSettings = EqualizerSettings()
    private var initialized = false
    private var receiverRegistered = false

    private val _status = MutableStateFlow(DspEngineStatus())
    val status: StateFlow<DspEngineStatus> = _status.asStateFlow()

    private val _outputDevice = MutableStateFlow(queryActiveOutputDevice())
    val outputDevice: StateFlow<OutputDeviceInfo> = _outputDevice.asStateFlow()

    private val _mediaVolumePercent = MutableStateFlow(readMediaVolumePercent())
    val mediaVolumePercent: StateFlow<Float> = _mediaVolumePercent.asStateFlow()

    private val _spectrumBands = MutableStateFlow(FloatArray(24))
    val spectrumBands: StateFlow<FloatArray> = _spectrumBands.asStateFlow()

    private val _peakLevel = MutableStateFlow(0f)
    val peakLevel: StateFlow<Float> = _peakLevel.asStateFlow()

    // Upper cutoff frequencies in Hz for the 10 ISO octave EQ bands
    private val preEqCutoffs = floatArrayOf(
        44f, 88f, 177f, 355f, 710f,
        1420f, 2840f, 5680f, 11360f, 20000f
    )

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "android.media.VOLUME_CHANGED_ACTION") {
                _mediaVolumePercent.value = readMediaVolumePercent()
            }
        }
    }

    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            _outputDevice.value = queryActiveOutputDevice()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            _outputDevice.value = queryActiveOutputDevice()
        }
    }

    fun initialize() {
        if (initialized) {
            refreshPermissionAndVisualizer()
            return
        }
        initialized = true
        registerSystemObservers()
        attachEffectsToGlobalMix()
        refreshPermissionAndVisualizer()
        applySettings(lastSettings)
    }

    private fun registerSystemObservers() {
        if (!receiverRegistered) {
            try {
                val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.registerReceiver(volumeReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
                } else {
                    context.registerReceiver(volumeReceiver, filter)
                }
                receiverRegistered = true
            } catch (e: Exception) {
                Log.w(tag, "Unable to register volume receiver: ${e.message}")
            }
        }
        try {
            audioManager.registerAudioDeviceCallback(
                audioDeviceCallback,
                Handler(Looper.getMainLooper())
            )
        } catch (e: Exception) {
            Log.w(tag, "Unable to register audio device callback: ${e.message}")
        }
    }

    private fun attachEffectsToGlobalMix() {
        releaseEffects()
        var dpOk = false
        var eqOk = false
        var virtOk = false
        var revOk = false
        var lastError: String? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val config = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    2,
                    true, 10,
                    false, 0,
                    true, 2,
                    true
                ).build()
                dynamicsProcessing = DynamicsProcessing(0, 0, config).apply {
                    enabled = lastSettings.masterEnabled
                }
                dpOk = true
            } catch (e: Exception) {
                Log.w(tag, "DynamicsProcessing global attach failed: ${e.message}")
                lastError = e.message
                dynamicsProcessing = null
            }
        }

        if (!dpOk) {
            try {
                legacyEqualizer = Equalizer(0, 0).apply {
                    enabled = lastSettings.masterEnabled && lastSettings.eqEnabled
                }
                legacyBassBoost = BassBoost(0, 0).apply {
                    enabled = lastSettings.masterEnabled && lastSettings.toneEnabled
                }
                eqOk = true
            } catch (e: Exception) {
                Log.w(tag, "Legacy Equalizer global attach failed: ${e.message}")
                lastError = lastError ?: e.message
                legacyEqualizer = null
                legacyBassBoost = null
            }
        }

        try {
            virtualizer = Virtualizer(0, 0).apply {
                enabled = lastSettings.masterEnabled && !lastSettings.monoEnabled &&
                    lastSettings.stereoExpandPercent > 0f
            }
            virtOk = true
        } catch (e: Exception) {
            Log.w(tag, "Virtualizer global attach failed: ${e.message}")
            virtualizer = null
        }

        try {
            environmentalReverb = EnvironmentalReverb(0, 0).apply {
                enabled = lastSettings.masterEnabled && lastSettings.reverbEnabled
            }
            revOk = true
        } catch (e: Exception) {
            Log.w(tag, "EnvironmentalReverb global attach failed: ${e.message}")
            environmentalReverb = null
        }

        val modeLabel = when {
            dpOk -> "DynamicsProcessing • 10-Band"
            eqOk -> "Hardware Equalizer • Legacy"
            else -> "Preview Mode (Global DSP Restricted)"
        }

        _status.value = _status.value.copy(
            engineMode = modeLabel,
            attachedToGlobalMix = dpOk || eqOk,
            supportsDynamicsProcessing = dpOk,
            supportsVirtualizer = virtOk,
            supportsReverb = revOk,
            lastError = if (dpOk || eqOk) null else lastError
        )
    }

    fun applySettings(settings: EqualizerSettings) {
        lastSettings = settings
        if (!initialized) return

        val master = settings.masterEnabled

        // 1. Apply API 28+ DynamicsProcessing (Preamp, Balance, 10-Band EQ, Tone Shelves, Limiter)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            dynamicsProcessing?.let { dp ->
                try {
                    dp.enabled = master

                    // Combine Preamp + Balance into true per-channel stereo input gain
                    val leftBalanceAtten = if (settings.balance > 0f) {
                        (settings.balance * -24f)
                    } else {
                        0f
                    }
                    val rightBalanceAtten = if (settings.balance < 0f) {
                        (-settings.balance * -24f)
                    } else {
                        0f
                    }
                    val preamp = settings.preampDb
                    dp.setInputGainbyChannel(0, preamp + leftBalanceAtten)
                    dp.setInputGainbyChannel(1, preamp + rightBalanceAtten)

                    // Pre-EQ: 10-band graphic equalizer
                    val preEq = DynamicsProcessing.Eq(true, settings.eqEnabled, 10)
                    for (i in 0 until 10) {
                        val gain = if (settings.eqEnabled) {
                            settings.bandsDb.getOrElse(i) { 0f }
                        } else {
                            0f
                        }
                        val band = preEq.getBand(i)
                        band.isEnabled = settings.eqEnabled
                        band.cutoffFrequency = preEqCutoffs[i]
                        band.gain = gain
                    }
                    dp.setPreEqAllChannelsTo(preEq)

                    // Post-EQ: Bass (low shelf 120 Hz) and Treble (high shelf 6000 Hz) Tone controls
                    val bassGainDb = (settings.bassPercent / 100f) * 10f
                    val trebleGainDb = (settings.treblePercent / 100f) * 10f
                    val postEq = DynamicsProcessing.Eq(true, settings.toneEnabled, 2)
                    val lowBand = postEq.getBand(0)
                    lowBand.isEnabled = settings.toneEnabled
                    lowBand.cutoffFrequency = 140f
                    lowBand.gain = if (settings.toneEnabled) bassGainDb else 0f
                    val highBand = postEq.getBand(1)
                    highBand.isEnabled = settings.toneEnabled
                    highBand.cutoffFrequency = 20000f
                    highBand.gain = if (settings.toneEnabled) trebleGainDb else 0f
                    dp.setPostEqAllChannelsTo(postEq)

                    // Limiter
                    val strength = settings.limiterStrength.coerceIn(0f, 1f)
                    val thresholdDb = -0.5f - (strength * 5.5f)
                    val ratio = 2f + (strength * 14f)
                    val limiter = DynamicsProcessing.Limiter(
                        true,
                        settings.limiterEnabled,
                        0,
                        1.5f,
                        60f,
                        ratio,
                        thresholdDb,
                        0f
                    )
                    dp.setLimiterAllChannelsTo(limiter)
                } catch (e: Exception) {
                    Log.w(tag, "Error applying DynamicsProcessing settings: ${e.message}")
                }
            }
        }

        // 2. Fallback Legacy Equalizer & BassBoost
        legacyEqualizer?.let { eq ->
            try {
                eq.enabled = master && settings.eqEnabled
                val range = eq.bandLevelRange
                val minMb = range[0].toFloat()
                val maxMb = range[1].toFloat()
                val numBands = eq.numberOfBands.toInt()
                for (b in 0 until numBands) {
                    val mappedIdx = ((b.toFloat() / numBands.coerceAtLeast(1)) * 10f)
                        .toInt().coerceIn(0, 9)
                    val gainDb = settings.bandsDb[mappedIdx] + settings.preampDb * 0.5f
                    val levelMb = (gainDb * 100f).coerceIn(minMb, maxMb).toInt().toShort()
                    eq.setBandLevel(b.toShort(), levelMb)
                }
            } catch (e: Exception) {
                Log.w(tag, "Error applying legacy Equalizer: ${e.message}")
            }
        }

        legacyBassBoost?.let { bb ->
            try {
                bb.enabled = master && settings.toneEnabled && settings.bassPercent > 0f
                if (bb.strengthSupported) {
                    bb.setStrength(((settings.bassPercent / 100f) * 1000f).toInt().toShort())
                }
            } catch (e: Exception) {
                Log.w(tag, "Error applying BassBoost: ${e.message}")
            }
        }

        // 3. Stereo Expand (Virtualizer) & Mono fold-down handling
        virtualizer?.let { virt ->
            try {
                val active = master && !settings.monoEnabled && settings.stereoExpandPercent > 0f
                virt.enabled = active
                if (active && virt.strengthSupported) {
                    val strength = ((settings.stereoExpandPercent / 100f) * 1000f).toInt().toShort()
                    virt.setStrength(strength)
                }
            } catch (e: Exception) {
                Log.w(tag, "Error applying Virtualizer: ${e.message}")
            }
        }

        // 4. Environmental Reverb (7 rotary controls)
        environmentalReverb?.let { rev ->
            try {
                val r = settings.reverb
                val active = master && settings.reverbEnabled && r.mix > 0.001f
                rev.enabled = active
                if (active) {
                    rev.decayHFRatio = (100 + ((1f - r.damp) * 1900f)).toInt().coerceIn(100, 2000).toShort()
                    rev.reflectionsDelay = (r.preDelay * 300f).toInt().coerceIn(0, 300)
                    rev.roomHFLevel = (-r.filter * 5500f).toInt().coerceIn(-9000, 0).toShort()
                    rev.reflectionsLevel = (-3500f + (r.preDelayMix * 4500f)).toInt().coerceIn(-9000, 1000).toShort()
                    rev.decayTime = (200 + (r.fade * 6800f)).toInt().coerceIn(100, 20000)
                    val density = (r.size * 1000f).toInt().coerceIn(0, 1000).toShort()
                    rev.diffusion = density
                    rev.density = density
                    rev.reverbDelay = (r.size * 100f).toInt().coerceIn(0, 100)
                    val roomLevel = (-3200f + (r.mix * 3200f)).toInt().coerceIn(-9000, 0).toShort()
                    val reverbLevel = (-3000f + (r.mix * 3800f)).toInt().coerceIn(-9000, 2000).toShort()
                    rev.roomLevel = roomLevel
                    rev.reverbLevel = reverbLevel
                }
            } catch (e: Exception) {
                Log.w(tag, "Error applying EnvironmentalReverb: ${e.message}")
            }
        }
    }

    fun setMediaVolumePercent(percent: Float) {
        val clamped = percent.coerceIn(0f, 100f)
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val targetStep = ((clamped / 100f) * maxVol).toInt().coerceIn(0, maxVol)
        try {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetStep, 0)
            _mediaVolumePercent.value = clamped
        } catch (e: Exception) {
            Log.w(tag, "Unable to set media volume: ${e.message}")
        }
    }

    fun refreshVolume() {
        _mediaVolumePercent.value = readMediaVolumePercent()
    }

    private fun readMediaVolumePercent(): Float {
        return try {
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            ((current.toFloat() / maxVol.toFloat()) * 100f).coerceIn(0f, 100f)
        } catch (_: Exception) {
            60f
        }
    }

    private fun queryActiveOutputDevice(): OutputDeviceInfo {
        val sampleRate = audioManager.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)
            ?.toIntOrNull() ?: 48000
        return try {
            val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            val preferred = devices.firstOrNull {
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                    it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                    it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_USB_DEVICE
            } ?: devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
            when (preferred?.type) {
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                AudioDeviceInfo.TYPE_BLE_HEADSET -> OutputDeviceInfo(
                    name = preferred.productName?.toString()?.takeIf { it.isNotBlank() } ?: "Bluetooth Audio",
                    typeLabel = "Wireless",
                    isExternal = true,
                    sampleRateHz = sampleRate
                )
                AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                AudioDeviceInfo.TYPE_WIRED_HEADSET -> OutputDeviceInfo(
                    name = "Wired Headphones",
                    typeLabel = "3.5mm Aux",
                    isExternal = true,
                    sampleRateHz = sampleRate
                )
                AudioDeviceInfo.TYPE_USB_HEADSET,
                AudioDeviceInfo.TYPE_USB_DEVICE -> OutputDeviceInfo(
                    name = preferred.productName?.toString()?.takeIf { it.isNotBlank() } ?: "USB Audio DAC",
                    typeLabel = "USB Audio",
                    isExternal = true,
                    sampleRateHz = sampleRate
                )
                else -> OutputDeviceInfo(
                    name = "Phone Speaker",
                    typeLabel = "Internal",
                    isExternal = false,
                    sampleRateHz = sampleRate
                )
            }
        } catch (_: Exception) {
            OutputDeviceInfo(sampleRateHz = sampleRate)
        }
    }

    fun refreshPermissionAndVisualizer() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (granted && visualizer == null) {
            startVisualizer()
        } else {
            _status.value = _status.value.copy(
                hasRecordAudioPermission = granted,
                supportsVisualizer = visualizer != null
            )
        }
    }

    private fun startVisualizer() {
        try {
            val captureRange = Visualizer.getCaptureSizeRange()
            val captureSize = captureRange.lastOrNull()?.coerceAtMost(256) ?: 128
            visualizer = Visualizer(0).apply {
                this.captureSize = captureSize
                setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(
                        vis: Visualizer?,
                        waveform: ByteArray?,
                        samplingRate: Int
                    ) {
                        if (waveform == null || waveform.isEmpty()) return
                        var maxAmp = 0f
                        for (b in waveform) {
                            val amp = kotlin.math.abs((b.toInt() and 0xFF) - 128) / 128f
                            if (amp > maxAmp) maxAmp = amp
                        }
                        _peakLevel.value = maxAmp.coerceIn(0f, 1f)
                    }

                    override fun onFftDataCapture(
                        vis: Visualizer?,
                        fft: ByteArray?,
                        samplingRate: Int
                    ) {
                        if (fft == null || fft.size < 4) return
                        val bins = FloatArray(24)
                        val maxPairs = (fft.size / 2) - 1
                        for (i in 0 until 24) {
                            val idx = 1 + ((i.toFloat() / 24f) * (maxPairs - 1)).toInt().coerceIn(0, maxPairs - 1)
                            val real = fft[idx * 2].toFloat()
                            val imag = fft[idx * 2 + 1].toFloat()
                            val mag = hypot(real, imag)
                            val db = if (mag > 1f) 20f * log10(mag) else 0f
                            bins[i] = (db / 48f).coerceIn(0f, 1f)
                        }
                        _spectrumBands.value = bins
                    }
                }, Visualizer.getMaxCaptureRate() / 2, true, true)
                enabled = true
            }
            _status.value = _status.value.copy(
                hasRecordAudioPermission = true,
                supportsVisualizer = true
            )
        } catch (e: Exception) {
            Log.w(tag, "Visualizer init failed: ${e.message}")
            visualizer = null
            _status.value = _status.value.copy(
                hasRecordAudioPermission = true,
                supportsVisualizer = false
            )
        }
    }

    fun toggleTestAudio() {
        if (testToneJob?.isActive == true) {
            stopTestAudio()
        } else {
            startTestAudio()
        }
    }

    private fun startTestAudio() {
        stopTestAudio()
        _status.value = _status.value.copy(isTestTonePlaying = true)
        testToneJob = scope.launch {
            val sampleRate = 44100
            val bufferSamples = 2048
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufferSamples * 4)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (e: Exception) {
                Log.w(tag, "Test AudioTrack failed: ${e.message}")
                _status.value = _status.value.copy(isTestTonePlaying = false)
                return@launch
            }

            testAudioTrack = track
            val pcm = ShortArray(bufferSamples * 2)
            var phase = 0L
            // Warm broadband studio audition chord (sub bass + mids + sparkle + soft pink-like air)
            val freqs = doubleArrayOf(55.0, 110.0, 220.0, 329.63, 440.0, 659.25, 1318.5, 4200.0)
            val amps = doubleArrayOf(0.22, 0.16, 0.14, 0.10, 0.10, 0.08, 0.05, 0.04)
            var pinkB0 = 0.0
            var pinkB1 = 0.0
            var pinkB2 = 0.0

            try {
                track.play()
                while (isActive) {
                    for (i in 0 until bufferSamples) {
                        val t = phase.toDouble() / sampleRate.toDouble()
                        val env = 0.85 + 0.15 * sin(2.0 * PI * 0.5 * t)
                        var s = 0.0
                        for (f in freqs.indices) {
                            s += amps[f] * sin(2.0 * PI * freqs[f] * t)
                        }
                        val white = Random.nextDouble(-1.0, 1.0)
                        pinkB0 = 0.997 * pinkB0 + white * 0.029
                        pinkB1 = 0.985 * pinkB1 + white * 0.032
                        pinkB2 = 0.950 * pinkB2 + white * 0.048
                        val pink = (pinkB0 + pinkB1 + pinkB2) * 0.18
                        val sample = ((s * env + pink) * 0.45).coerceIn(-0.98, 0.98)
                        val value = (sample * Short.MAX_VALUE).toInt().toShort()
                        pcm[i * 2] = value
                        pcm[i * 2 + 1] = value
                        phase++
                    }
                    track.write(pcm, 0, pcm.size)
                }
            } catch (_: Exception) {
                // Stopped gracefully
            } finally {
                try {
                    track.pause()
                    track.flush()
                    track.release()
                } catch (_: Exception) {
                }
                if (testAudioTrack === track) {
                    testAudioTrack = null
                }
                _status.value = _status.value.copy(isTestTonePlaying = false)
            }
        }
    }

    fun stopTestAudio() {
        testToneJob?.cancel()
        testToneJob = null
        try {
            testAudioTrack?.stop()
        } catch (_: Exception) {
        }
        _status.value = _status.value.copy(isTestTonePlaying = false)
    }

    fun reattachEffects() {
        attachEffectsToGlobalMix()
        applySettings(lastSettings)
    }

    private fun releaseEffects() {
        try { dynamicsProcessing?.release() } catch (_: Exception) {}
        dynamicsProcessing = null
        try { legacyEqualizer?.release() } catch (_: Exception) {}
        legacyEqualizer = null
        try { legacyBassBoost?.release() } catch (_: Exception) {}
        legacyBassBoost = null
        try { virtualizer?.release() } catch (_: Exception) {}
        virtualizer = null
        try { environmentalReverb?.release() } catch (_: Exception) {}
        environmentalReverb = null
    }

    fun releaseAll() {
        stopTestAudio()
        try { visualizer?.release() } catch (_: Exception) {}
        visualizer = null
        releaseEffects()
        if (receiverRegistered) {
            try { context.unregisterReceiver(volumeReceiver) } catch (_: Exception) {}
            receiverRegistered = false
        }
        try { audioManager.unregisterAudioDeviceCallback(audioDeviceCallback) } catch (_: Exception) {}
        initialized = false
    }
}
