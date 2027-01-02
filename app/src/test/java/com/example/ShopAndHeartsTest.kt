package com.example

import com.example.data.local.PlayerSettingsEntity
import com.example.engine.DifficultyTier
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.InterstitialReason
import com.example.monetization.ShopCatalog
import com.example.monetization.SmartAdOfferEngine
import com.example.ui.theme.BoardThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopAndHeartsTest {

    private val interval = PlayerSettingsEntity.HEART_REGEN_INTERVAL_MILLIS // 15 min = 900_000 ms

    @Test
    fun fullHeartsHasNoRegenCountdown() {
        val status = ShopCatalog.computeHeartsStatus(
            storedHearts = 5,
            lastRegenMillis = 1_000_000L,
            nowMillis = 1_500_000L
        )
        assertEquals(3, status.hearts)
        assertTrue(status.isFull)
        assertFalse(status.isUnlimited)
        assertNull(status.secondsToNextHeart)
        assertEquals(0L, status.nextAnchorMillis)
    }

    @Test
    fun unlimitedHeartsOverridesCountdownAndReportsRemainingSeconds() {
        val now = 5_000_000L
        val tenMinsAhead = now + 10L * 60L * 1000L
        val status = ShopCatalog.computeHeartsStatus(
            storedHearts = 0,
            lastRegenMillis = now,
            nowMillis = now,
            unlimitedUntilMillis = tenMinsAhead
        )
        assertTrue(status.isUnlimited)
        assertTrue(status.isFull)
        assertEquals(PlayerSettingsEntity.MAX_HEARTS, status.hearts)
        assertEquals(600, status.unlimitedRemainingSeconds)
        assertNull(status.secondsToNextHeart)
    }

    @Test
    fun partialRegenReturnsExactRemainingSeconds() {
        val start = 10_000_000L
        val tenMinutesLater = start + 10L * 60L * 1000L
        val status = ShopCatalog.computeHeartsStatus(
            storedHearts = 1,
            lastRegenMillis = start,
            nowMillis = tenMinutesLater
        )
        assertEquals(1, status.hearts)
        assertFalse(status.isFull)
        assertEquals(5 * 60, status.secondsToNextHeart)
        assertEquals(start, status.nextAnchorMillis)
    }

    @Test
    fun singleHeartRegenAdvancesAnchorCleanly() {
        val start = 20_000_000L
        val twentyMinutesLater = start + 20L * 60L * 1000L
        val status = ShopCatalog.computeHeartsStatus(
            storedHearts = 1,
            lastRegenMillis = start,
            nowMillis = twentyMinutesLater
        )
        assertEquals(2, status.hearts)
        assertEquals(10 * 60, status.secondsToNextHeart)
        assertEquals(start + interval, status.nextAnchorMillis)
    }

    @Test
    fun offlineRegenCapsAtMaxHearts() {
        val start = 30_000_000L
        val twoHoursLater = start + 120L * 60L * 1000L
        val status = ShopCatalog.computeHeartsStatus(
            storedHearts = 1,
            lastRegenMillis = start,
            nowMillis = twoHoursLater
        )
        assertEquals(PlayerSettingsEntity.MAX_HEARTS, status.hearts)
        assertTrue(status.isFull)
        assertNull(status.secondsToNextHeart)
        assertEquals(0L, status.nextAnchorMillis)
    }

    @Test
    fun threeHundredLevelCoinEconomyEquals2400BaseCoins() {
        // 5 for Easy/Medium, 10 for Hard, 15 for Legendary
        assertEquals(5, ShopCatalog.computeBaseLevelCoins(DifficultyTier.EASY, isFirstSolve = true))
        assertEquals(5, ShopCatalog.computeBaseLevelCoins(DifficultyTier.MEDIUM, isFirstSolve = true))
        assertEquals(10, ShopCatalog.computeBaseLevelCoins(DifficultyTier.HARD, isFirstSolve = true))
        assertEquals(15, ShopCatalog.computeBaseLevelCoins(DifficultyTier.LEGENDARY, isFirstSolve = true))

        // Replay coins
        assertEquals(2, ShopCatalog.computeBaseLevelCoins(DifficultyTier.EASY, isFirstSolve = false))
        assertEquals(3, ShopCatalog.computeBaseLevelCoins(DifficultyTier.HARD, isFirstSolve = false))
        assertEquals(5, ShopCatalog.computeBaseLevelCoins(DifficultyTier.LEGENDARY, isFirstSolve = false))

        // Exact 300-level sum check (60 Easy + 120 Medium + 60 Hard + 60 Legendary = 2,400)
        val totalBaseCoins = SlidePuzzleLevels.levels.sumOf { level ->
            ShopCatalog.computeBaseLevelCoins(level.difficulty, isFirstSolve = true)
        }
        assertEquals(2400, totalBaseCoins)
    }

    @Test
    fun shopPricesAndUsdBundles099To199() {
        assertTrue(ShopCatalog.items.isNotEmpty())
        ShopCatalog.items.forEach { item ->
            assertTrue(item.coinPrice > 0)
        }
        assertEquals(50, ShopCatalog.items.minOf { it.coinPrice })
        assertEquals(1500, ShopCatalog.items.maxOf { it.coinPrice })

        val allUsdPrices = (ShopCatalog.usdBundles + ShopCatalog.starterFlashBundle).map {
            it.priceUsd.removePrefix("$").toDouble()
        }
        allUsdPrices.forEach { usd ->
            assertTrue("USD price $usd must be within 0.99..1.99", usd in 0.99..1.99)
        }
    }

    @Test
    fun themesUseStarsAndKeepPreviouslyPurchasedSkins() {
        val neon = BoardThemes.NeonPulse
        assertFalse(ShopCatalog.isThemeUnlocked(neon, totalStars = 0, purchasedIds = emptySet()))
        assertTrue(ShopCatalog.isThemeUnlocked(neon, totalStars = neon.requiredStars, purchasedIds = emptySet()))
        assertTrue(ShopCatalog.isThemeUnlocked(neon, totalStars = 0, purchasedIds = setOf(neon.id)))
    }

    @Test
    fun fiveHeartUpgradeRequiresWorldFiveAndIsPermanent() {
        val upgrade = ShopCatalog.items.single { it.id == com.example.monetization.ShopItemId.FIVE_HEARTS }
        val before = PlayerSettingsEntity(highestUnlockedLevel = 120, coins = 5000)
        val available = before.copy(highestUnlockedLevel = 121)
        assertFalse(ShopCatalog.isAvailable(upgrade, before))
        assertTrue(ShopCatalog.isAvailable(upgrade, available))
        val owned = available.copy(fiveHeartsUnlocked = true)
        assertFalse(ShopCatalog.isAvailable(upgrade, owned))
        assertEquals(5, owned.heartCapacity)
        assertEquals(3, available.heartCapacity)
        val full = ShopCatalog.items.single { it.id == com.example.monetization.ShopItemId.HEART_FULL }
        assertEquals(560, ShopCatalog.itemForHearts(full, 0, 5).coinPrice)
        assertEquals(260, ShopCatalog.itemForHearts(full, 3, 5).coinPrice)
        assertEquals(140, ShopCatalog.itemForHearts(full, 4, 5).coinPrice)
    }

    @Test
    fun smartAdOfferEngineHandlesInterstitialAndShortfallRules() {
        // Every 3 wins or Legendary triggers interstitial
        assertNull(SmartAdOfferEngine.checkInterstitialTrigger(false, DifficultyTier.EASY, winsSinceLastInterstitial = 2))
        assertEquals(
            InterstitialReason.THREE_WINS_MILESTONE,
            SmartAdOfferEngine.checkInterstitialTrigger(false, DifficultyTier.MEDIUM, winsSinceLastInterstitial = 3)
        )
        assertEquals(
            InterstitialReason.LEGENDARY_LEVEL_WIN,
            SmartAdOfferEngine.checkInterstitialTrigger(false, DifficultyTier.LEGENDARY, winsSinceLastInterstitial = 1)
        )
        // Ads removed permanently suppresses interstitials
        assertNull(SmartAdOfferEngine.checkInterstitialTrigger(true, DifficultyTier.LEGENDARY, winsSinceLastInterstitial = 5))

        // Shortfall rewarded ad triggers strictly for 1..100 missing coins
        assertNull(SmartAdOfferEngine.computeShortfallAdCoins(currentCoins = 100, itemPrice = 100))
        assertEquals(1, SmartAdOfferEngine.computeShortfallAdCoins(currentCoins = 99, itemPrice = 100))
        assertEquals(100, SmartAdOfferEngine.computeShortfallAdCoins(currentCoins = 50, itemPrice = 150))
        assertNull(SmartAdOfferEngine.computeShortfallAdCoins(currentCoins = 49, itemPrice = 150))

        // Win Streak bonus scaling
        assertEquals(0, ShopCatalog.computeWinStreakBonus(2))
        assertEquals(2, ShopCatalog.computeWinStreakBonus(3))
        assertEquals(5, ShopCatalog.computeWinStreakBonus(5))
    }

    @Test
    fun economyGuardrailsEnforceReplayCapsPiggyCooldownAndAuditZeroWarnings() {
        // Daily replay cap blocks mindless grinding after 50 coins or 15 replays unless beating personal best
        assertEquals(
            2,
            ShopCatalog.computeCappedLevelCoins(
                difficulty = DifficultyTier.EASY,
                isFirstSolve = false,
                dailyReplayGrantsUsed = 0,
                dailyReplayCoinsEarned = 0,
                improvedPersonalBest = false
            )
        )
        assertEquals(
            0,
            ShopCatalog.computeCappedLevelCoins(
                difficulty = DifficultyTier.LEGENDARY,
                isFirstSolve = false,
                dailyReplayGrantsUsed = ShopCatalog.MAX_DAILY_REPLAY_GRANTS,
                dailyReplayCoinsEarned = 30,
                improvedPersonalBest = false
            )
        )
        assertEquals(
            5,
            ShopCatalog.computeCappedLevelCoins(
                difficulty = DifficultyTier.LEGENDARY,
                isFirstSolve = false,
                dailyReplayGrantsUsed = ShopCatalog.MAX_DAILY_REPLAY_GRANTS,
                dailyReplayCoinsEarned = ShopCatalog.MAX_DAILY_REPLAY_COINS,
                improvedPersonalBest = true
            )
        )

        // 24h Piggy Bank cooldown
        val now = 100_000_000L
        assertEquals(0L, ShopCatalog.piggyCooldownRemainingMillis(0L, now))
        assertTrue(ShopCatalog.piggyCooldownRemainingMillis(now - 1_000L, now) > 0L)
        assertEquals(0L, ShopCatalog.piggyCooldownRemainingMillis(now - ShopCatalog.PIGGY_BREAK_COOLDOWN_MILLIS, now))

        // Full economy audit passes with zero warnings
        assertTrue(ShopCatalog.runEconomyAudit().isEmpty())
    }

    @Test
    fun wheelUsesOneFreeAndOneAdSpinInTheSame24HourWindow() {
        val start = 1_800_000_000_000L + 23 * 3_600_000L
        val saved = PlayerSettingsEntity(wheelWindowStartMillis = start)
        val afterMidnight = ShopCatalog.wheelStatus(saved, start + 2 * 3_600_000L)
        assertFalse(afterMidnight.freeAvailable)
        assertTrue(afterMidnight.adAvailable)
        val used = saved.copy(dailyWheelAdSpinsUsed = 1)
        val lastSecond = ShopCatalog.wheelStatus(used, start + ShopCatalog.WHEEL_WINDOW_MILLIS - 1)
        assertFalse(lastSecond.freeAvailable)
        assertFalse(lastSecond.adAvailable)
        assertEquals("00:00:01", lastSecond.countdown)
        val reset = ShopCatalog.wheelStatus(used, start + ShopCatalog.WHEEL_WINDOW_MILLIS)
        assertTrue(reset.freeAvailable)
        assertFalse(reset.adAvailable)
        assertFalse(ShopCatalog.wheelStatus(used, start - 1).freeAvailable)
    }

    @Test
    fun oldWheelSavesAndPartialHeartRefillsUseCorrectLimits() {
        val day = 20_000L
        val legacy = PlayerSettingsEntity(wheelWindowStartMillis = day, dailyWheelAdSpinsUsed = 2)
        val now = day * ShopCatalog.WHEEL_WINDOW_MILLIS + 1
        assertFalse(ShopCatalog.wheelStatus(legacy, now).adAvailable)
        assertFalse(ShopCatalog.wheelStatus(legacy, now).freeAvailable)
        val full = ShopCatalog.items.first { it.id == com.example.monetization.ShopItemId.HEART_FULL }
        assertEquals(140, ShopCatalog.itemForHearts(full, 2).coinPrice)
        assertEquals(260, ShopCatalog.itemForHearts(full, 1).coinPrice)
        assertEquals(360, ShopCatalog.itemForHearts(full, 0).coinPrice)
    }

    @Test
    fun unifiedRemoveAdsPricingAndPiggyCounterClamping() {
        assertEquals("$0.99", ShopCatalog.REMOVE_ADS_PRICE_USD)
        assertEquals("$0.99", ShopCatalog.PIGGY_BANK_PRICE_USD)

        val prices = ShopCatalog.items.associate { it.id to it.coinPrice }
        val full = prices.getValue(com.example.monetization.ShopItemId.HEART_FULL)
        val single = prices.getValue(com.example.monetization.ShopItemId.HEART_ONE)
        assertTrue(full <= single * PlayerSettingsEntity.MAX_HEARTS)

        // Piggy bank counter always clamps to 0..400 and stays BiDi-safe
        assertEquals("\u2066400/400\u2069", com.example.ui.components.formatPiggyCounter(406))
        assertEquals("\u20660/400\u2069", com.example.ui.components.formatPiggyCounter(-10))
        assertEquals("\u2066125/400\u2069", com.example.ui.components.formatPiggyCounter(125))
    }
}
