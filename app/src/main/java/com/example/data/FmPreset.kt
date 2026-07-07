package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fm_presets")
data class FmPreset(
    @PrimaryKey val frequency: Float, // Frequency in MHz (e.g. 101.1f)
    val name: String,
    val timestamp: Long = System.currentTimeMillis()
)
