package com.example.data

import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerSettingsEntity
import com.example.data.local.SlideQuestDao
import com.example.engine.DifficultyTier
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.InterstitialReason
import com.example.monetization.ShopCatalog
import com.example.monetization.ShopItemId
import com.example.monetization.SmartAdOfferEngine
import com.example.monetization.UsdBundleId
import com.example.monetization.WheelRewardType
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.BoardTheme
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

    suspend fun updateAudioSettings(musicEnabled: Boolean, sfxEnabled: Boolean) {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        dao.upsertSettings(
            current.copy(
                musicEnabled = musicEnabled,
                sfxEnabled = sfxEnabled,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun syncRegeneratedHearts(nowMillis: Long = System.currentTimeMillis()): PlayerSettingsEntity {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val status = ShopCatalog.computeHeartsStatus(
            storedHearts = current.hearts,
            lastRegenMillis = current.lastHeartRegenMillis,
            nowMillis = nowMillis,
            unlimitedUntilMillis = current.unlimitedHeartsUntilMillis
        )
        if (!status.isUnlimited && (status.hearts != current.hearts || status.nextAnchorMillis != current.lastHeartRegenMillis)) {
            val updated = current.copy(
                hearts = status.hearts,
                lastHeartRegenMillis = status.nextAnchorMillis,
                updatedAtMillis = nowMillis
            )
            dao.upsertSettings(updated)
            return updated
        }
        return current
    }

    suspend fun consumeHeart(nowMillis: Long = System.currentTimeMillis()): PlayerSettingsEntity {
        val synced = syncRegeneratedHearts(nowMillis)
        // Unlimited hearts protect player from losing hearts
        if (synced.unlimitedHeartsUntilMillis > nowMillis) {
            return synced
        }
        val nextHearts = (synced.hearts - 1).coerceAtLeast(0)
        val nextAnchor = when {
            nextHearts >= PlayerSettingsEntity.MAX_HEARTS -> 0L
            synced.hearts >= PlayerSettingsEntity.MAX_HEARTS -> nowMillis
            synced.lastHeartRegenMillis > 0L -> synced.lastHeartRegenMillis
            else -> nowMillis
        }
        val updated = synced.copy(
            hearts = nextHearts,
            lastHeartRegenMillis = nextAnchor,
            updatedAtMillis = nowMillis
        )
        dao.upsertSettings(updated)
        return updated
    }

    suspend fun grantHearts(amount: Int, nowMillis: Long = System.currentTimeMillis()): PlayerSettingsEntity {
        val synced = syncRegeneratedHearts(nowMillis)
        val nextHearts = (synced.hearts + amount).coerceIn(0, PlayerSettingsEntity.MAX_HEARTS)
        val nextAnchor = if (nextHearts >= PlayerSettingsEntity.MAX_HEARTS) 0L else synced.lastHeartRegenMillis
        val updated = synced.copy(
            hearts = nextHearts,
            lastHeartRegenMillis = nextAnchor,
            updatedAtMillis = nowMillis
        )
        dao.upsertSettings(updated)
        return updated
    }

    suspend fun grantUnlimitedHeartsMinutes(
        minutes: Int,
        markAdWatched: Boolean = false,
        nowMillis: Long = System.currentTimeMillis()
    ): PlayerSettingsEntity {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val baseStart = maxOf(nowMillis, current.unlimitedHeartsUntilMillis)
        val nextUntil = baseStart + minutes.toLong() * 60L * 1000L
        val updated = current.copy(
            unlimitedHeartsUntilMillis = nextUntil,
            lastUnlimitedAdMillis = if (markAdWatched) nowMillis else current.lastUnlimitedAdMillis,
            hearts = PlayerSettingsEntity.MAX_HEARTS,
            lastHeartRegenMillis = 0L,
            updatedAtMillis = nowMillis
        )
        dao.upsertSettings(updated)
        return updated
    }

    suspend fun grantCoins(amount: Int): PlayerSettingsEntity {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val updated = current.copy(
            coins = (current.coins + amount).coerceAtLeast(0),
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertSettings(updated)
        return updated
    }

    suspend fun grantBonusHints(amount: Int): PlayerSettingsEntity {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val updated = current.copy(
            bonusHints = (current.bonusHints + amount).coerceAtLeast(0),
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertSettings(updated)
        return updated
    }

    suspend fun grantExtraTimeBoosters(amount: Int): PlayerSettingsEntity {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val updated = current.copy(
            extraTimeBoosters = (current.extraTimeBoosters + amount).coerceAtLeast(0),
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertSettings(updated)
        return updated
    }

    suspend fun consumeBonusHint(): Boolean {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        if (current.bonusHints <= 0) return false
        dao.upsertSettings(
            current.copy(
                bonusHints = current.bonusHints - 1,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun consumeExtraTimeBooster(): Boolean {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        if (current.extraTimeBoosters <= 0) return false
        dao.upsertSettings(
            current.copy(
                extraTimeBoosters = current.extraTimeBoosters - 1,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun resetWinStreak() {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        if (current.winStreak == 0) return
        dao.upsertSettings(
            current.copy(
                winStreak = 0,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordInterstitialShown() {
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
    ): Boolean {
        val item = ShopCatalog.items.firstOrNull { it.id == itemId } ?: return false
        val synced = syncRegeneratedHearts(nowMillis)
        if (synced.coins < item.coinPrice) return false

        val isUnlimited = synced.unlimitedHeartsUntilMillis > nowMillis
        val updated = when (itemId) {
            ShopItemId.HEART_SPEEDUP_5M -> {
                if (isUnlimited || synced.hearts >= PlayerSettingsEntity.MAX_HEARTS) return false
                val shiftMs = ShopCatalog.HEART_SPEEDUP_MINUTES.toLong() * 60L * 1000L
                val baseAnchor = if (synced.lastHeartRegenMillis > 0L) synced.lastHeartRegenMillis else nowMillis
                val shiftedAnchor = (baseAnchor - shiftMs).coerceAtLeast(1L)
                val recomputed = ShopCatalog.computeHeartsStatus(
                    storedHearts = synced.hearts,
                    lastRegenMillis = shiftedAnchor,
                    nowMillis = nowMillis
                )
                synced.copy(
                    coins = synced.coins - item.coinPrice,
                    hearts = recomputed.hearts,
                    lastHeartRegenMillis = recomputed.nextAnchorMillis,
                    updatedAtMillis = nowMillis
                )
            }

            ShopItemId.HEART_ONE -> {
                if (isUnlimited || synced.hearts >= PlayerSettingsEntity.MAX_HEARTS) return false
                val nextH = (synced.hearts + 1).coerceAtMost(PlayerSettingsEntity.MAX_HEARTS)
                synced.copy(
                    coins = synced.coins - item.coinPrice,
                    hearts = nextH,
                    lastHeartRegenMillis = if (nextH >= PlayerSettingsEntity.MAX_HEARTS) 0L else synced.lastHeartRegenMillis,
                    updatedAtMillis = nowMillis
                )
            }

            ShopItemId.HEART_FULL -> {
                if (isUnlimited || synced.hearts >= PlayerSettingsEntity.MAX_HEARTS) return false
                synced.copy(
                    coins = synced.coins - item.coinPrice,
                    hearts = PlayerSettingsEntity.MAX_HEARTS,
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
                    hearts = PlayerSettingsEntity.MAX_HEARTS,
                    lastHeartRegenMillis = 0L,
                    updatedAtMillis = nowMillis
                )
            }
        }
        dao.upsertSettings(updated)
        return true
    }

    suspend fun purchaseUsdBundle(
        bundleId: UsdBundleId,
        nowMillis: Long = System.currentTimeMillis()
    ): Int {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        if (bundleId == UsdBundleId.PIGGY_BANK) {
            val cooldownLeft = ShopCatalog.piggyCooldownRemainingMillis(current.lastPiggyBreakMillis, nowMillis)
            val clampedPiggy = current.piggyBankCoins.coerceIn(0, PlayerSettingsEntity.PIGGY_BANK_CAPACITY)
            if (clampedPiggy < PlayerSettingsEntity.PIGGY_BANK_CAPACITY || cooldownLeft > 0L) return 0
            val payout = clampedPiggy
            dao.upsertSettings(
                current.copy(
                    coins = current.coins + payout,
                    piggyBankCoins = 0,
                    lastPiggyBreakMillis = nowMillis,
                    updatedAtMillis = nowMillis
                )
            )
            return payout
        }

        val bundle = if (bundleId == UsdBundleId.STARTER_FLASH) {
            if (current.starterOfferClaimed) return 0
            ShopCatalog.starterFlashBundle
        } else {
            ShopCatalog.usdBundles.firstOrNull { it.id == bundleId } ?: return 0
        }

        val nextUnlimited = if (bundle.unlimitedHeartsMinutes > 0) {
            maxOf(nowMillis, current.unlimitedHeartsUntilMillis) +
                bundle.unlimitedHeartsMinutes.toLong() * 60L * 1000L
        } else {
            current.unlimitedHeartsUntilMillis
        }

        dao.upsertSettings(
            current.copy(
                adsRemoved = current.adsRemoved || bundle.removesAds,
                unlimitedHeartsUntilMillis = nextUnlimited,
                hearts = if (bundle.unlimitedHeartsMinutes > 0) PlayerSettingsEntity.MAX_HEARTS else current.hearts,
                lastHeartRegenMillis = if (bundle.unlimitedHeartsMinutes > 0) 0L else current.lastHeartRegenMillis,
                coins = current.coins + bundle.coins,
                bonusHints = current.bonusHints + bundle.hints,
                extraTimeBoosters = current.extraTimeBoosters + bundle.extraTime,
                starterOfferClaimed = current.starterOfferClaimed || (bundleId == UsdBundleId.STARTER_FLASH),
                updatedAtMillis = nowMillis
            )
        )
        return bundle.coins
    }

    suspend fun purchaseThemeWithCoins(theme: BoardTheme): Boolean {
        val price = ShopCatalog.themeCoinPrice(theme)
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val purchased = current.purchasedThemesSet()
        if (purchased.contains(theme.id)) {
            updateSelectedTheme(theme.id)
            return true
        }
        if (current.coins < price) return false

        val nextPurchased = (purchased + theme.id).joinToString(",")
        dao.upsertSettings(
            current.copy(
                coins = current.coins - price,
                purchasedThemeIds = nextPurchased,
                selectedThemeId = theme.id,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun applyDailyWheelSpin(
        reward: WheelRewardType,
        usedAd: Boolean,
        dayEpoch: Long,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
        val sameDay = current.lastDailyWheelDay == dayEpoch
        val nextAdSpins = when {
            !sameDay && !usedAd -> 0
            !sameDay && usedAd -> 1
            usedAd -> current.dailyWheelAdSpinsUsed + 1
            else -> current.dailyWheelAdSpinsUsed
        }

        var updated = current.copy(
            lastDailyWheelDay = dayEpoch,
            dailyWheelAdSpinsUsed = nextAdSpins,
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
                val nextH = (updated.hearts + 1).coerceAtMost(PlayerSettingsEntity.MAX_HEARTS)
                updated.copy(
                    hearts = nextH,
                    lastHeartRegenMillis = if (nextH >= PlayerSettingsEntity.MAX_HEARTS) 0L else updated.lastHeartRegenMillis
                )
            }
            WheelRewardType.UNLIMITED_10M -> {
                val baseStart = maxOf(nowMillis, updated.unlimitedHeartsUntilMillis)
                updated.copy(
                    unlimitedHeartsUntilMillis = baseStart + 10L * 60L * 1000L,
                    hearts = PlayerSettingsEntity.MAX_HEARTS,
                    lastHeartRegenMillis = 0L
                )
            }
        }
        dao.upsertSettings(updated)
    }

    suspend fun claimMilestoneChest(milestoneLevel: Int, doubled: Boolean) {
        val current = dao.getSettings() ?: PlayerSettingsEntity()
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
    ): LevelCompletionResult {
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

        return LevelCompletionResult(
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
