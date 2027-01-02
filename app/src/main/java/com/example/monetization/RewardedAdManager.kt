package com.example.monetization

import com.example.engine.DifficultyTier

enum class AdRewardType {
    HINT,
    SHOP_HINT,
    HEART,
    COINS,
    DOUBLE_VICTORY_COINS,
    SHOP_SHORTFALL_COINS,
    LOSS_RESCUE_TWO_MOVES,
    STREAK_SHIELD,
    UNLIMITED_HEARTS_10M,
    DAILY_WHEEL_SPIN,
    MILESTONE_CHEST_DOUBLE
}

enum class InterstitialReason {
    THREE_WINS_MILESTONE,
    LEGENDARY_LEVEL_WIN
}

/**
 * Contextual shortfall prompt shown in Shop when player is 1..100 coins short.
 */
data class ShopShortfallOffer(
    val itemTitleAr: String,
    val itemTitleEn: String,
    val missingCoins: Int
)

/**
 * Decoupled AdMob placement & smart contextual offer rules.
 */
object SmartAdOfferEngine {
    const val MAX_SHORTFALL_AD_COINS = 100
    const val WINS_PER_INTERSTITIAL = 3
    const val UNLIMITED_AD_DURATION_MINUTES = 10
    const val UNLIMITED_AD_COOLDOWN_MILLIS = 25L * 60L * 1000L // 25 minutes

    /**
     * Triggers an automatic AdMob Interstitial after every 3 wins OR after any Legendary win,
     * and stays permanently disabled once adsRemoved == true.
     */
    fun checkInterstitialTrigger(
        adsRemoved: Boolean,
        difficulty: DifficultyTier,
        winsSinceLastInterstitial: Int
    ): InterstitialReason? {
        if (adsRemoved) return null
        if (difficulty == DifficultyTier.LEGENDARY) return InterstitialReason.LEGENDARY_LEVEL_WIN
        if (winsSinceLastInterstitial >= WINS_PER_INTERSTITIAL) return InterstitialReason.THREE_WINS_MILESTONE
        return null
    }

    /**
     * Returns missing coins if 1..100 so Shop can offer an instant targeted Rewarded Ad.
     */
    fun computeShortfallAdCoins(currentCoins: Int, itemPrice: Int): Int? {
        val missing = itemPrice - currentCoins
        return if (missing in 1..MAX_SHORTFALL_AD_COINS) missing else null
    }

    fun isUnlimitedHeartsAdReady(lastWatchedMillis: Long, nowMillis: Long): Boolean {
        if (lastWatchedMillis <= 0L) return true
        return (nowMillis - lastWatchedMillis) >= UNLIMITED_AD_COOLDOWN_MILLIS
    }
}
