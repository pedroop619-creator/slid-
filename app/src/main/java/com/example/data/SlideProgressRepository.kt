package com.example.data

import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerSettingsEntity
import com.example.data.local.SlideQuestDao
import com.example.engine.SlidePuzzleLevels
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SlideProgressRepository(
    private val dao: SlideQuestDao
) {
    fun observeSettings(): Flow<PlayerSettingsEntity> =
        dao.observeSettings().map { it ?: PlayerSettingsEntity() }

    fun observeLevelProgress(): Flow<Map<Int, LevelProgressEntity>> =
        dao.observeAllLevelProgress().map { list ->
            list.associateBy { it.levelNumber }
        }

    suspend fun updatePreferredLanguage(language: AppLanguage) {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        dao.upsertSettings(
            current.copy(
                preferredLanguage = language.code,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateSelectedTheme(themeId: String) {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        dao.upsertSettings(
            current.copy(
                selectedThemeId = themeId,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordLevelCompletion(
        levelNumber: Int,
        moves: Int,
        stars: Int
    ) {
        val boundedLevel = levelNumber.coerceIn(1, SlidePuzzleLevels.TOTAL_LEVELS)
        val boundedMoves = moves.coerceIn(1, 999)
        val boundedStars = stars.coerceIn(1, 3)
        val now = System.currentTimeMillis()

        val prev = dao.getLevelProgress(boundedLevel)
        val bestMoves = if (prev != null && prev.bestMoves > 0) {
            minOf(prev.bestMoves, boundedMoves)
        } else {
            boundedMoves
        }
        val bestStars = maxOf(prev?.stars ?: 0, boundedStars).coerceIn(1, 3)
        val solveCount = (prev?.solveCount ?: 0) + 1

        dao.upsertLevelProgress(
            LevelProgressEntity(
                levelNumber = boundedLevel,
                bestMoves = bestMoves,
                stars = bestStars,
                solveCount = solveCount,
                updatedAtMillis = now
            )
        )

        val settings = dao.getSettings() ?: PlayerSettingsEntity()
        val nextUnlocked = maxOf(
            settings.highestUnlockedLevel,
            (boundedLevel + 1).coerceAtMost(SlidePuzzleLevels.TOTAL_LEVELS)
        ).coerceIn(1, SlidePuzzleLevels.TOTAL_LEVELS)

        dao.upsertSettings(
            settings.copy(
                highestUnlockedLevel = nextUnlocked,
                totalMovesPlayed = settings.totalMovesPlayed + boundedMoves,
                updatedAtMillis = now
            )
        )
    }
}
