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
        assertEquals(5, status.hearts)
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
            storedHearts = 3,
            lastRegenMillis = start,
            nowMillis = tenMinutesLater
        )
        assertEquals(3, status.hearts)
        assertFalse(status.isFull)
        assertEquals(5 * 60, status.secondsToNextHeart)
        assertEquals(start, status.nextAnchorMillis)
    }

    @Test
    fun singleHeartRegenAdvancesAnchorCleanly() {
        val start = 20_000_000L
        val twentyMinutesLater = start + 20L * 60L * 1000L
        val status = ShopCatalog.computeHeartsStatus(
            storedHearts = 2,
            lastRegenMillis = start,
            nowMillis = twentyMinutesLater
        )
        assertEquals(3, status.hearts)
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
    fun shopCoinPricesStrictlyWithin50To500AndUsdBundles099To199() {
        assertTrue(ShopCatalog.items.isNotEmpty())
        ShopCatalog.items.forEach { item ->
            assertTrue(
                "Shop item ${item.id} price ${item.coinPrice} must be in 50..500",
                item.coinPrice in 50..500
            )
        }
        assertEquals(50, ShopCatalog.items.minOf { it.coinPrice })
        assertEquals(500, ShopCatalog.items.maxOf { it.coinPrice })

        val allUsdPrices = (ShopCatalog.usdBundles + ShopCatalog.starterFlashBundle).map {
            it.priceUsd.removePrefix("$").toDouble()
        }
        allUsdPrices.forEach { usd ->
            assertTrue("USD price $usd must be within 0.99..1.99", usd in 0.99..1.99)
        }
    }

    @Test
    fun themesFollowCumulativeWorldLevelsTimesFivePricing() {
        assertEquals(0, ShopCatalog.themeCoinPrice(BoardThemes.RoyalGem))
        assertEquals(150, ShopCatalog.themeCoinPrice(BoardThemes.ArtisanWood))
        assertEquals(300, ShopCatalog.themeCoinPrice(BoardThemes.NeonPulse))
        assertEquals(450, ShopCatalog.themeCoinPrice(BoardThemes.Cyberpunk2099))
        assertEquals(600, ShopCatalog.themeCoinPrice(BoardThemes.ArcticFrost))
        assertEquals(750, ShopCatalog.themeCoinPrice(BoardThemes.VolcanicForge))

        val neon = BoardThemes.NeonPulse
        assertFalse(ShopCatalog.isThemeUnlocked(neon, totalStars = 0, purchasedIds = emptySet()))
        assertTrue(ShopCatalog.isThemeUnlocked(neon, totalStars = neon.requiredStars, purchasedIds = emptySet()))
        assertTrue(ShopCatalog.isThemeUnlocked(neon, totalStars = 0, purchasedIds = setOf(neon.id)))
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
    fun unifiedRemoveAdsPricingAndPiggyCounterClamping() {
        assertEquals("$0.99", ShopCatalog.REMOVE_ADS_PRICE_USD)
        assertEquals("$0.99", ShopCatalog.PIGGY_BANK_PRICE_USD)

        val ar = com.example.ui.i18n.stringsFor(com.example.ui.i18n.AppLanguage.ARABIC)
        val en = com.example.ui.i18n.stringsFor(com.example.ui.i18n.AppLanguage.ENGLISH)
        assertTrue(ar.bannerRemoveAdsChip.contains("$0.99"))
        assertTrue(en.bannerRemoveAdsChip.contains("$0.99"))
        assertTrue(ar.interstitialRemoveAdsCta.contains("$0.99"))
        assertTrue(en.interstitialRemoveAdsCta.contains("$0.99"))
        assertTrue(ar.piggyBankBreakButton.contains("$0.99"))
        assertTrue(en.piggyBankBreakButton.contains("$0.99"))

        // Piggy bank counter always clamps to 0..400 and stays BiDi-safe
        assertEquals("\u2066400/400\u2069", com.example.ui.components.formatPiggyCounter(406))
        assertEquals("\u20660/400\u2069", com.example.ui.components.formatPiggyCounter(-10))
        assertEquals("\u2066125/400\u2069", com.example.ui.components.formatPiggyCounter(125))
    }
}
