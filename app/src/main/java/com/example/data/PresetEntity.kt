package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_presets")
data class PresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String = "Custom",
    val preampDb: Float,
    val bandsCsv: String,
    val bassPercent: Float,
    val treblePercent: Float,
    val stereoExpandPercent: Float,
    val reverbEnabled: Boolean,
    val damp: Float,
    val preDelay: Float,
    val filter: Float,
    val preDelayMix: Float,
    val fade: Float,
    val size: Float,
    val mix: Float,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toModel(): EqPresetModel {
        val parsed = bandsCsv.split(",").mapNotNull { it.trim().toFloatOrNull() }
        val normalizedBands = List(10) { index -> parsed.getOrElse(index) { 0f } }
        return EqPresetModel(
            id = id,
            name = name,
            category = category,
            preampDb = preampDb,
            bandsDb = normalizedBands,
            bassPercent = bassPercent,
            treblePercent = treblePercent,
            stereoExpandPercent = stereoExpandPercent,
            reverbEnabled = reverbEnabled,
            reverb = ReverbSettings(
                damp = damp,
                preDelay = preDelay,
                filter = filter,
                preDelayMix = preDelayMix,
                fade = fade,
                size = size,
                mix = mix
            ),
            isBuiltIn = false
        )
    }

    companion object {
        fun fromSettings(name: String, settings: EqualizerSettings): PresetEntity {
            return PresetEntity(
                name = name.trim(),
                category = "Custom",
                preampDb = settings.preampDb,
                bandsCsv = settings.bandsDb.joinToString(",") { "%.2f".format(it) },
                bassPercent = settings.bassPercent,
                treblePercent = settings.treblePercent,
                stereoExpandPercent = settings.stereoExpandPercent,
                reverbEnabled = settings.reverbEnabled,
                damp = settings.reverb.damp,
                preDelay = settings.reverb.preDelay,
                filter = settings.reverb.filter,
                preDelayMix = settings.reverb.preDelayMix,
                fade = settings.reverb.fade,
                size = settings.reverb.size,
                mix = settings.reverb.mix
            )
        }
    }
}
