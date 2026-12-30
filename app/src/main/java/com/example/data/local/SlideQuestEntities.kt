package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelNumber: Int,
    val bestMoves: Int,
    val stars: Int,
    val solveCount: Int,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "player_settings")
data class PlayerSettingsEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val preferredLanguage: String = "ar",
    val highestUnlockedLevel: Int = 1,
    val totalMovesPlayed: Int = 0,
    val selectedThemeId: String = "royal_gem",
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
