package com.example.monetization

import com.example.engine.DifficultyTier

/**
 * Standard Google AdMob Test Unit IDs kept cleanly isolated in one place
 * so production release builds can swap IDs without touching gameplay code.
 */
object AdMobUnitIds {
    const val BANNER_WORLDS = "ca-app-pub-3940256099942544/6300978111"
    const val INTERSTITIAL_LEVEL_WIN = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED_SMART_OFFER = "ca-app-pub-3940256099942544/5224354917"
}

enum class AdRewardType {
    HINT,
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

data class RewardedAdUiState(
    val isVisible: Boolean = false,
    val rewardType: AdRewardType = AdRewardType.HINT,
    val customRewardAmount: Int = 0,
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 3,
    val canClaimReward: Boolean = false
)

enum class InterstitialReason {
    THREE_WINS_MILESTONE,
    LEGENDARY_LEVEL_WIN
}

data class InterstitialAdUiState(
    val isVisible: Boolean = false,
    val reason: InterstitialReason = InterstitialReason.THREE_WINS_MILESTONE,
    val remainingSeconds: Int = 0,
    val canDismiss: Boolean = false
)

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

/**
 * Strictly decoupled monetization contract kept separate from puzzle engine logic.
 * Production builds can bind Google Mobile Ads SDK RewardedAd / InterstitialAd here.
 */
interface RewardedAdManager {
    val rewardDurationSeconds: Int
    val interstitialDurationSeconds: Int
    fun isRewardedAdReady(): Boolean
}

class LocalRewardedAdPreviewManager(
    override val rewardDurationSeconds: Int = 3,
    override val interstitialDurationSeconds: Int = 2
) : RewardedAdManager {
    override fun isRewardedAdReady(): Boolean = true
}
