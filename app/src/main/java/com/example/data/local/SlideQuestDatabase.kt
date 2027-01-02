package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [LevelProgressEntity::class, PlayerSettingsEntity::class],
    version = 6,
    exportSchema = false
)
abstract class SlideQuestDatabase : RoomDatabase() {
    abstract fun slideQuestDao(): SlideQuestDao

    companion object {
        @Volatile
        private var INSTANCE: SlideQuestDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE player_settings ADD COLUMN selectedThemeId TEXT NOT NULL DEFAULT 'royal_gem'"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_settings ADD COLUMN coins INTEGER NOT NULL DEFAULT 30")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN hearts INTEGER NOT NULL DEFAULT 5")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN lastHeartRegenMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN bonusHints INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN extraTimeBoosters INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN purchasedThemeIds TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN musicEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN sfxEnabled INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_settings ADD COLUMN unlimitedHeartsUntilMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN adsRemoved INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN winsSinceInterstitial INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN lastUnlimitedAdMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN piggyBankCoins INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN winStreak INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN lastDailyWheelDay INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN dailyWheelAdSpinsUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN lastClaimedMilestone INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN starterOfferClaimed INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_settings ADD COLUMN lastReplayCoinDay INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN dailyReplayGrantsUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN dailyReplayCoinsEarned INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_settings ADD COLUMN lastPiggyBreakMillis INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_settings ADD COLUMN fiveHeartsUnlocked INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): SlideQuestDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SlideQuestDatabase::class.java,
                    "slide_quest_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
