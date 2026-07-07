package com.example.data

import kotlinx.coroutines.flow.Flow

class FmPresetRepository(private val fmPresetDao: FmPresetDao) {
    val allPresets: Flow<List<FmPreset>> = fmPresetDao.getAllPresets()

    suspend fun insert(preset: FmPreset) {
        fmPresetDao.insertPreset(preset)
    }

    suspend fun delete(frequency: Float) {
        fmPresetDao.deletePreset(frequency)
    }
}
