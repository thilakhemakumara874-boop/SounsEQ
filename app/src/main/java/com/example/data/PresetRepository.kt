package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PresetRepository(private val presetDao: PresetDao) {
    val customPresets: Flow<List<EqPresetModel>> =
        presetDao.observeAll().map { entities -> entities.map { it.toModel() } }

    suspend fun savePreset(name: String, settings: EqualizerSettings): Long {
        val cleanName = name.trim().ifEmpty { "Custom Preset" }
        return presetDao.insert(PresetEntity.fromSettings(cleanName, settings))
    }

    suspend fun deletePreset(id: Long) {
        if (id > 0L) {
            presetDao.deleteById(id)
        }
    }
}
