package com.example.data

import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerSettingsEntity
import com.example.data.local.SlideQuestDatabase
import androidx.room.withTransaction
import com.example.engine.DifficultyTier
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.InterstitialReason
import com.example.monetization.ShopCatalog
import com.example.monetization.ShopItemId
import com.example.monetization.SmartAdOfferEngine
import com.example.monetization.WheelRewardType
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class LevelCompletionResult(
    val baseCoins: Int,
    val streakBonusCoins: Int,
    val totalCoinsEarned: Int,
    val piggyDeposited: Int,
    val newWinStreak: Int,
    val newTotalCoins: Int,
    val newPiggyBankCoins: Int,
    val interstitialReason: InterstitialReason?,
    val unlockedMilestoneLevel: Int?
)

class SlideProgressRepository(
    private val database: SlideQuestDatabase
) {
    private val dao = database.slideQuestDao()
    fun observeSettings(): Flow<PlayerSettingsEntity> =
        dao.observeSettings().map { it ?: PlayerSettingsEntity() }

    fun observeLevelProgress(): Flow<Map<Int, LevelProgressEntity>> =
        dao.observeAllLevelProgress().map { list ->
            list.associateBy { it.levelNumber }
        }

    suspend fun updatePreferredLanguage(language: AppLanguage) = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        dao.upsertSettings(
            current.copy(
                preferredLanguage = language.code,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateSelectedTheme(themeId: String) = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        dao.upsertSettings(
            current.copy(
                selectedThemeId = themeId,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateAudioSettings(musicEnabled: Boolean, sfxEnabled: Boolean) = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        dao.upsertSettings(
            current.copy(
                musicEnabled = musicEnabled,
                sfxEnabled = sfxEnabled,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun syncRegeneratedHearts(nowMillis: Long = System.currentTimeMillis()): PlayerSettingsEntity = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val status = ShopCatalog.computeHeartsStatus(
            storedHearts = current.hearts,
            lastRegenMillis = current.lastHeartRegenMillis,
            nowMillis = nowMillis,
            unlimitedUntilMillis = current.unlimitedHeartsUntilMillis,
            maxHearts = current.heartCapacity
        )
        if (!status.isUnlimited && (status.hearts != current.hearts || status.nextAnchorMillis != current.lastHeartRegenMillis)) {
            val updated = current.copy(
                hearts = status.hearts,
                lastHeartRegenMillis = status.nextAnchorMillis,
                updatedAtMillis = nowMillis
            )
            dao.upsertSettings(updated)
            return@withTransaction updated
        }
        return@withTransaction current
    }

    suspend fun consumeHeart(nowMillis: Long = System.currentTimeMillis()): PlayerSettingsEntity = database.withTransaction {
        val synced = syncRegeneratedHearts(nowMillis)
        // Unlimited hearts protect player from losing hearts
        if (synced.unlimitedHeartsUntilMillis > nowMillis) {
            return@withTransaction synced
        }
        val nextHearts = (synced.hearts - 1).coerceAtLeast(0)
        val nextAnchor = when {
            nextHearts >= synced.heartCapacity -> 0L
            synced.hearts >= synced.heartCapacity -> nowMillis
            synced.lastHeartRegenMillis > 0L -> synced.lastHeartRegenMillis
            else -> nowMillis
        }
        val updated = synced.copy(
            hearts = nextHearts,
            lastHeartRegenMillis = nextAnchor,
            updatedAtMillis = nowMillis
        )
        dao.upsertSettings(updated)
        return@withTransaction updated
    }

    suspend fun grantHearts(amount: Int, nowMillis: Long = System.currentTimeMillis()): PlayerSettingsEntity = database.withTransaction {
        val synced = syncRegeneratedHearts(nowMillis)
        val nextHearts = (synced.hearts + amount).coerceIn(0, synced.heartCapacity)
        val nextAnchor = if (nextHearts >= synced.heartCapacity) 0L else synced.lastHeartRegenMillis
        val updated = synced.copy(
            hearts = nextHearts,
            lastHeartRegenMillis = nextAnchor,
            updatedAtMillis = nowMillis
        )
        dao.upsertSettings(updated)
        return@withTransaction updated
    }

    suspend fun grantUnlimitedHeartsMinutes(
        minutes: Int,
        markAdWatched: Boolean = false,
        nowMillis: Long = System.currentTimeMillis()
    ): PlayerSettingsEntity = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val baseStart = maxOf(nowMillis, current.unlimitedHeartsUntilMillis)
        val nextUntil = baseStart + minutes.toLong() * 60L * 1000L
        val updated = current.copy(
            unlimitedHeartsUntilMillis = nextUntil,
            lastUnlimitedAdMillis = if (markAdWatched) nowMillis else current.lastUnlimitedAdMillis,
            hearts = current.heartCapacity,
            lastHeartRegenMillis = 0L,
            updatedAtMillis = nowMillis
        )
        dao.upsertSettings(updated)
        return@withTransaction updated
    }

    suspend fun grantCoins(amount: Int): PlayerSettingsEntity = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val updated = current.copy(
            coins = (current.coins + amount).coerceAtLeast(0),
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertSettings(updated)
        return@withTransaction updated
    }

    suspend fun grantBonusHints(amount: Int): PlayerSettingsEntity = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val updated = current.copy(
            bonusHints = (current.bonusHints + amount).coerceAtLeast(0),
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertSettings(updated)
        return@withTransaction updated
    }

    suspend fun grantExtraTimeBoosters(amount: Int): PlayerSettingsEntity = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val updated = current.copy(
            extraTimeBoosters = (current.extraTimeBoosters + amount).coerceAtLeast(0),
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertSettings(updated)
        return@withTransaction updated
    }

    suspend fun consumeBonusHint(): Boolean = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        if (current.bonusHints <= 0) return@withTransaction false
        dao.upsertSettings(
            current.copy(
                bonusHints = current.bonusHints - 1,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        return@withTransaction true
    }

    suspend fun consumeExtraTimeBooster(): Boolean = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        if (current.extraTimeBoosters <= 0) return@withTransaction false
        dao.upsertSettings(
            current.copy(
                extraTimeBoosters = current.extraTimeBoosters - 1,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        return@withTransaction true
    }

    suspend fun resetWinStreak() = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        if (current.winStreak == 0) return@withTransaction
        dao.upsertSettings(
            current.copy(
                winStreak = 0,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordInterstitialShown() = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        dao.upsertSettings(
            current.copy(
                winsSinceInterstitial = 0,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun purchaseShopItem(
        itemId: ShopItemId,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean = database.withTransaction {
        val catalogItem = ShopCatalog.items.firstOrNull { it.id == itemId } ?: return@withTransaction false
        val synced = syncRegeneratedHearts(nowMillis)
        if (!ShopCatalog.isAvailable(catalogItem, synced)) return@withTransaction false
        val item = ShopCatalog.itemForHearts(catalogItem, synced.hearts, synced.heartCapacity)
        if (synced.coins < item.coinPrice) return@withTransaction false

        val isUnlimited = synced.unlimitedHeartsUntilMillis > nowMillis
        val updated = when (itemId) {
            ShopItemId.HEART_SPEEDUP_5M -> {
                if (isUnlimited || synced.hearts >= synced.heartCapacity) return@withTransaction false
                val shiftMs = ShopCatalog.HEART_SPEEDUP_MINUTES.toLong() * 60L * 1000L
                val baseAnchor = if (synced.lastHeartRegenMillis > 0L) synced.lastHeartRegenMillis else nowMillis
                val shiftedAnchor = (baseAnchor - shiftMs).coerceAtLeast(1L)
                val recomputed = ShopCatalog.computeHeartsStatus(
                    storedHearts = synced.hearts,
                    lastRegenMillis = shiftedAnchor,
                    nowMillis = nowMillis,
                    maxHearts = synced.heartCapacity
                )
                synced.copy(
                    coins = synced.coins - item.coinPrice,
                    hearts = recomputed.hearts,
                    lastHeartRegenMillis = recomputed.nextAnchorMillis,
                    updatedAtMillis = nowMillis
                )
            }

            ShopItemId.HEART_ONE -> {
                if (isUnlimited || synced.hearts >= synced.heartCapacity) return@withTransaction false
                val nextH = (synced.hearts + 1).coerceAtMost(synced.heartCapacity)
                synced.copy(
                    coins = synced.coins - item.coinPrice,
                    hearts = nextH,
                    lastHeartRegenMillis = if (nextH >= synced.heartCapacity) 0L else synced.lastHeartRegenMillis,
                    updatedAtMillis = nowMillis
                )
            }

            ShopItemId.FIVE_HEARTS -> {
                val completed = dao.getAllLevelProgressOnce().map { it.levelNumber }.toSet()
                if ((1 until SlidePuzzleLevels.DOUBLE_GATE_START).any { it !in completed }) {
                    return@withTransaction false
                }
                synced.copy(
                    coins = synced.coins - item.coinPrice,
                    fiveHeartsUnlocked = true,
                    hearts = synced.hearts + 2,
                    updatedAtMillis = nowMillis
                )
            }

            ShopItemId.HEART_FULL -> {
                if (isUnlimited || synced.hearts >= synced.heartCapacity) return@withTransaction false
                synced.copy(
                    coins = synced.coins - item.coinPrice,
                    hearts = synced.heartCapacity,
                    lastHeartRegenMillis = 0L,
                    updatedAtMillis = nowMillis
                )
            }

            ShopItemId.HINTS_PACK_3 -> synced.copy(
                coins = synced.coins - item.coinPrice,
                bonusHints = synced.bonusHints + 3,
                updatedAtMillis = nowMillis
            )

            ShopItemId.HINTS_PACK_10 -> synced.copy(
                coins = synced.coins - item.coinPrice,
                bonusHints = synced.bonusHints + 10,
                updatedAtMillis = nowMillis
            )

            ShopItemId.EXTRA_TIME_PACK_3 -> synced.copy(
                coins = synced.coins - item.coinPrice,
                extraTimeBoosters = synced.extraTimeBoosters + 3,
                updatedAtMillis = nowMillis
            )

            ShopItemId.UNLIMITED_HEARTS_15M -> {
                val baseStart = maxOf(nowMillis, synced.unlimitedHeartsUntilMillis)
                synced.copy(
                    coins = synced.coins - item.coinPrice,
                    unlimitedHeartsUntilMillis = baseStart + 15L * 60L * 1000L,
                    hearts = synced.heartCapacity,
                    lastHeartRegenMillis = 0L,
                    updatedAtMillis = nowMillis
                )
            }
        }
        dao.upsertSettings(updated)
        return@withTransaction true
    }

    suspend fun applyDailyWheelSpin(
        reward: WheelRewardType,
        usedAd: Boolean,
        expectedWindowStart: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val status = ShopCatalog.wheelStatus(current, nowMillis)
        val allowed = if (usedAd) {
            status.adAvailable && status.startMillis == expectedWindowStart
        } else {
            status.freeAvailable
        }
        if (!allowed) return@withTransaction false

        var updated = current.copy(
            wheelWindowStartMillis = if (usedAd) status.startMillis else nowMillis,
            dailyWheelAdSpinsUsed = if (usedAd) 1 else 0,
            updatedAtMillis = nowMillis
        )
        updated = when (reward) {
            WheelRewardType.COINS_25 -> updated.copy(coins = updated.coins + 25)
            WheelRewardType.COINS_50 -> updated.copy(coins = updated.coins + 50)
            WheelRewardType.COINS_100 -> updated.copy(coins = updated.coins + 100)
            WheelRewardType.COINS_150 -> updated.copy(coins = updated.coins + 150)
            WheelRewardType.HINT_1 -> updated.copy(bonusHints = updated.bonusHints + 1)
            WheelRewardType.EXTRA_TIME_1 -> updated.copy(extraTimeBoosters = updated.extraTimeBoosters + 1)
            WheelRewardType.HEART_1 -> {
                val nextH = (updated.hearts + 1).coerceAtMost(updated.heartCapacity)
                updated.copy(
                    hearts = nextH,
                    lastHeartRegenMillis = if (nextH >= updated.heartCapacity) 0L else updated.lastHeartRegenMillis
                )
            }
            WheelRewardType.UNLIMITED_10M -> {
                val baseStart = maxOf(nowMillis, updated.unlimitedHeartsUntilMillis)
                updated.copy(
                    unlimitedHeartsUntilMillis = baseStart + 10L * 60L * 1000L,
                    hearts = updated.heartCapacity,
                    lastHeartRegenMillis = 0L
                )
            }
        }
        dao.upsertSettings(updated)
        true
    }

    suspend fun claimMilestoneChest(milestoneLevel: Int, doubled: Boolean) = database.withTransaction {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        if (milestoneLevel <= current.lastClaimedMilestone) return@withTransaction
        val mult = if (doubled) 2 else 1
        dao.upsertSettings(
            current.copy(
                coins = current.coins + ShopCatalog.MILESTONE_CHEST_COINS * mult,
                bonusHints = current.bonusHints + ShopCatalog.MILESTONE_CHEST_HINTS * mult,
                extraTimeBoosters = current.extraTimeBoosters + ShopCatalog.MILESTONE_CHEST_TIME * mult,
                lastClaimedMilestone = maxOf(current.lastClaimedMilestone, milestoneLevel),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordLevelCompletion(
        levelNumber: Int,
        difficulty: DifficultyTier,
        moves: Int,
        stars: Int
    ): LevelCompletionResult = database.withTransaction {
        val boundedLevel = levelNumber.coerceIn(1, SlidePuzzleLevels.TOTAL_LEVELS)
        val boundedMoves = moves.coerceIn(1, 999)
        val boundedStars = stars.coerceIn(1, 3)
        val now = System.currentTimeMillis()

        val prev = dao.getLevelProgress(boundedLevel)
        val isFirstSolve = prev == null

        val settings = dao.getSettings() ?: PlayerSettingsEntity()
        val newStreak = settings.winStreak + 1

        val todayEpoch = now / (24L * 60L * 60L * 1000L)
        val sameReplayDay = settings.lastReplayCoinDay == todayEpoch
        val prevReplayGrants = if (sameReplayDay) settings.dailyReplayGrantsUsed else 0
        val prevReplayCoins = if (sameReplayDay) settings.dailyReplayCoinsEarned else 0
        val improvedBest = prev == null ||
            (prev.bestMoves > 0 && boundedMoves < prev.bestMoves) ||
            boundedStars > prev.stars

        val baseCoins = ShopCatalog.computeCappedLevelCoins(
            difficulty = difficulty,
            isFirstSolve = isFirstSolve,
            dailyReplayGrantsUsed = prevReplayGrants,
            dailyReplayCoinsEarned = prevReplayCoins,
            improvedPersonalBest = improvedBest
        )
        val streakBonus = if (baseCoins > 0) ShopCatalog.computeWinStreakBonus(newStreak) else 0
        val totalEarned = baseCoins + streakBonus

        // Deposit a bonus copy into the 3D Golden Piggy Bank without deducting from player coins!
        val piggyRoom = (PlayerSettingsEntity.PIGGY_BANK_CAPACITY - settings.piggyBankCoins).coerceAtLeast(0)
        val piggyDeposit = baseCoins.coerceAtMost(piggyRoom)

        val nextReplayGrants = if (!isFirstSolve && baseCoins > 0) prevReplayGrants + 1 else prevReplayGrants
        val nextReplayCoins = if (!isFirstSolve && baseCoins > 0) prevReplayCoins + baseCoins else prevReplayCoins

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

        val nextUnlocked = maxOf(
            settings.highestUnlockedLevel,
            (boundedLevel + 1).coerceAtMost(SlidePuzzleLevels.TOTAL_LEVELS)
        ).coerceIn(1, SlidePuzzleLevels.TOTAL_LEVELS)

        val nextWinsSinceAd = settings.winsSinceInterstitial + 1
        val interstitialReason = SmartAdOfferEngine.checkInterstitialTrigger(
            adsRemoved = settings.adsRemoved,
            difficulty = difficulty,
            winsSinceLastInterstitial = nextWinsSinceAd
        )

        val completedTotalCount = dao.getAllLevelProgressOnce().size
        val milestoneTarget = (completedTotalCount / ShopCatalog.MILESTONE_INTERVAL_LEVELS) * ShopCatalog.MILESTONE_INTERVAL_LEVELS
        val unlockedMilestone = if (milestoneTarget > 0 && milestoneTarget > settings.lastClaimedMilestone) {
            milestoneTarget
        } else {
            null
        }

        val finalTotalCoins = settings.coins + totalEarned
        val finalPiggyCoins = (settings.piggyBankCoins.coerceIn(0, PlayerSettingsEntity.PIGGY_BANK_CAPACITY) + piggyDeposit)
            .coerceAtMost(PlayerSettingsEntity.PIGGY_BANK_CAPACITY)

        dao.upsertSettings(
            settings.copy(
                highestUnlockedLevel = nextUnlocked,
                totalMovesPlayed = settings.totalMovesPlayed + boundedMoves,
                coins = finalTotalCoins,
                piggyBankCoins = finalPiggyCoins,
                winStreak = newStreak,
                winsSinceInterstitial = if (interstitialReason != null) 0 else nextWinsSinceAd,
                lastReplayCoinDay = todayEpoch,
                dailyReplayGrantsUsed = nextReplayGrants,
                dailyReplayCoinsEarned = nextReplayCoins,
                updatedAtMillis = now
            )
        )

        return@withTransaction LevelCompletionResult(
            baseCoins = baseCoins,
            streakBonusCoins = streakBonus,
            totalCoinsEarned = totalEarned,
            piggyDeposited = piggyDeposit,
            newWinStreak = newStreak,
            newTotalCoins = finalTotalCoins,
            newPiggyBankCoins = finalPiggyCoins,
            interstitialReason = interstitialReason,
            unlockedMilestoneLevel = unlockedMilestone
        )
    }
}
