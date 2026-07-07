package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FmPresetDao {
    @Query("SELECT * FROM fm_presets ORDER BY frequency ASC")
    fun getAllPresets(): Flow<List<FmPreset>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: FmPreset)

    @Query("DELETE FROM fm_presets WHERE frequency = :frequency")
    suspend fun deletePreset(frequency: Float)
}
