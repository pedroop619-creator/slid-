package com.example.data.local

import androidx.room.ColumnInfo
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
    val coins: Int = STARTING_COINS,
    val hearts: Int = MAX_HEARTS,
    val fiveHeartsUnlocked: Boolean = false,
    val lastHeartRegenMillis: Long = 0L,
    val bonusHints: Int = 1,
    val extraTimeBoosters: Int = 1,
    val purchasedThemeIds: String = "",
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val unlimitedHeartsUntilMillis: Long = 0L,
    val adsRemoved: Boolean = false,
    val winsSinceInterstitial: Int = 0,
    val lastUnlimitedAdMillis: Long = 0L,
    val piggyBankCoins: Int = 0,
    val winStreak: Int = 0,
    @ColumnInfo(name = "lastDailyWheelDay") val wheelWindowStartMillis: Long = 0L,
    val dailyWheelAdSpinsUsed: Int = 0,
    val lastClaimedMilestone: Int = 0,
    val starterOfferClaimed: Boolean = false,
    val lastReplayCoinDay: Long = 0L,
    val dailyReplayGrantsUsed: Int = 0,
    val dailyReplayCoinsEarned: Int = 0,
    val lastPiggyBreakMillis: Long = 0L,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val heartCapacity: Int get() = if (fiveHeartsUnlocked) 5 else MAX_HEARTS

    fun purchasedThemesSet(): Set<String> =
        purchasedThemeIds.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    companion object {
        const val SINGLETON_ID = 1
        const val STARTING_COINS = 30
        const val MAX_HEARTS = 3
        const val HEART_REGEN_INTERVAL_MILLIS = 15L * 60L * 1000L // 15 minutes per heart
        const val PIGGY_BANK_CAPACITY = 400
        const val PIGGY_BREAK_COOLDOWN_MILLIS = 24L * 60L * 60L * 1000L // 24 hours between Piggy breaks
    }
}
