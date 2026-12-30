package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [LevelProgressEntity::class, PlayerSettingsEntity::class],
    version = 2,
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

        fun getInstance(context: Context): SlideQuestDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SlideQuestDatabase::class.java,
                    "slide_quest_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
