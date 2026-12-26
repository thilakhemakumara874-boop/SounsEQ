package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sonusDataStore: DataStore<Preferences> by preferencesDataStore(name = "sonus_eq_prefs")

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val MASTER_ENABLED = booleanPreferencesKey("master_enabled")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val TONE_ENABLED = booleanPreferencesKey("tone_enabled")
        val LIMITER_ENABLED = booleanPreferencesKey("limiter_enabled")
        val REVERB_ENABLED = booleanPreferencesKey("reverb_enabled")
        val MONO_ENABLED = booleanPreferencesKey("mono_enabled")
        val PREAMP_DB = floatPreferencesKey("preamp_db")
        val BANDS_CSV = stringPreferencesKey("bands_csv")
        val BASS_PERCENT = floatPreferencesKey("bass_percent")
        val TREBLE_PERCENT = floatPreferencesKey("treble_percent")
        val BALANCE = floatPreferencesKey("balance")
        val STEREO_EXPAND = floatPreferencesKey("stereo_expand")
        val REVERB_DAMP = floatPreferencesKey("reverb_damp")
        val REVERB_PRE_DELAY = floatPreferencesKey("reverb_pre_delay")
        val REVERB_FILTER = floatPreferencesKey("reverb_filter")
        val REVERB_PRE_DELAY_MIX = floatPreferencesKey("reverb_pre_delay_mix")
        val REVERB_FADE = floatPreferencesKey("reverb_fade")
        val REVERB_SIZE = floatPreferencesKey("reverb_size")
        val REVERB_MIX = floatPreferencesKey("reverb_mix")
        val MAX_GAIN_DB = floatPreferencesKey("max_gain_db")
        val KEEP_ALIVE = booleanPreferencesKey("keep_alive_service")
        val LIMITER_STRENGTH = floatPreferencesKey("limiter_strength")
        val ACTIVE_PRESET_NAME = stringPreferencesKey("active_preset_name")
        val ACTIVE_REVERB_PRESET_NAME = stringPreferencesKey("active_reverb_preset_name")
    }

    val settingsFlow: Flow<EqualizerSettings> = context.sonusDataStore.data.map { prefs ->
        val maxGain = prefs[Keys.MAX_GAIN_DB] ?: 15f
        val bandsCsv = prefs[Keys.BANDS_CSV] ?: ""
        val parsed = bandsCsv.split(",").mapNotNull { it.trim().toFloatOrNull() }
        val bands = List(10) { idx -> parsed.getOrElse(idx) { 0f }.coerceIn(-maxGain, maxGain) }

        EqualizerSettings(
            masterEnabled = prefs[Keys.MASTER_ENABLED] ?: true,
            eqEnabled = prefs[Keys.EQ_ENABLED] ?: true,
            toneEnabled = prefs[Keys.TONE_ENABLED] ?: true,
            limiterEnabled = prefs[Keys.LIMITER_ENABLED] ?: true,
            reverbEnabled = prefs[Keys.REVERB_ENABLED] ?: false,
            monoEnabled = prefs[Keys.MONO_ENABLED] ?: false,
            preampDb = (prefs[Keys.PREAMP_DB] ?: 0f).coerceIn(-maxGain, maxGain),
            bandsDb = bands,
            bassPercent = (prefs[Keys.BASS_PERCENT] ?: 0f).coerceIn(0f, 100f),
            treblePercent = (prefs[Keys.TREBLE_PERCENT] ?: 0f).coerceIn(0f, 100f),
            balance = (prefs[Keys.BALANCE] ?: 0f).coerceIn(-1f, 1f),
            stereoExpandPercent = (prefs[Keys.STEREO_EXPAND] ?: 0f).coerceIn(0f, 100f),
            reverb = ReverbSettings(
                damp = (prefs[Keys.REVERB_DAMP] ?: 0f).coerceIn(0f, 1f),
                preDelay = (prefs[Keys.REVERB_PRE_DELAY] ?: 0f).coerceIn(0f, 1f),
                filter = (prefs[Keys.REVERB_FILTER] ?: 0f).coerceIn(0f, 1f),
                preDelayMix = (prefs[Keys.REVERB_PRE_DELAY_MIX] ?: 0f).coerceIn(0f, 1f),
                fade = (prefs[Keys.REVERB_FADE] ?: 0f).coerceIn(0f, 1f),
                size = (prefs[Keys.REVERB_SIZE] ?: 0f).coerceIn(0f, 1f),
                mix = (prefs[Keys.REVERB_MIX] ?: 0f).coerceIn(0f, 1f)
            ),
            maxGainDb = maxGain,
            keepAliveService = prefs[Keys.KEEP_ALIVE] ?: false,
            limiterStrength = (prefs[Keys.LIMITER_STRENGTH] ?: 0.7f).coerceIn(0f, 1f),
            activePresetName = prefs[Keys.ACTIVE_PRESET_NAME] ?: "Flat",
            activeReverbPresetName = prefs[Keys.ACTIVE_REVERB_PRESET_NAME] ?: "Off"
        )
    }

    suspend fun saveSettings(settings: EqualizerSettings) {
        context.sonusDataStore.edit { prefs ->
            prefs[Keys.MASTER_ENABLED] = settings.masterEnabled
            prefs[Keys.EQ_ENABLED] = settings.eqEnabled
            prefs[Keys.TONE_ENABLED] = settings.toneEnabled
            prefs[Keys.LIMITER_ENABLED] = settings.limiterEnabled
            prefs[Keys.REVERB_ENABLED] = settings.reverbEnabled
            prefs[Keys.MONO_ENABLED] = settings.monoEnabled
            prefs[Keys.PREAMP_DB] = settings.preampDb
            prefs[Keys.BANDS_CSV] = settings.bandsDb.joinToString(",") { "%.2f".format(it) }
            prefs[Keys.BASS_PERCENT] = settings.bassPercent
            prefs[Keys.TREBLE_PERCENT] = settings.treblePercent
            prefs[Keys.BALANCE] = settings.balance
            prefs[Keys.STEREO_EXPAND] = settings.stereoExpandPercent
            prefs[Keys.REVERB_DAMP] = settings.reverb.damp
            prefs[Keys.REVERB_PRE_DELAY] = settings.reverb.preDelay
            prefs[Keys.REVERB_FILTER] = settings.reverb.filter
            prefs[Keys.REVERB_PRE_DELAY_MIX] = settings.reverb.preDelayMix
            prefs[Keys.REVERB_FADE] = settings.reverb.fade
            prefs[Keys.REVERB_SIZE] = settings.reverb.size
            prefs[Keys.REVERB_MIX] = settings.reverb.mix
            prefs[Keys.MAX_GAIN_DB] = settings.maxGainDb
            prefs[Keys.KEEP_ALIVE] = settings.keepAliveService
            prefs[Keys.LIMITER_STRENGTH] = settings.limiterStrength
            prefs[Keys.ACTIVE_PRESET_NAME] = settings.activePresetName
            prefs[Keys.ACTIVE_REVERB_PRESET_NAME] = settings.activeReverbPresetName
        }
    }
}
