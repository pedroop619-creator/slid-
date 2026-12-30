package com.example.monetization

/**
 * Decoupled monetization boundary for Rewarded Ads.
 * Core puzzle logic never depends on any specific ad SDK; swap the implementation
 * here to wire Google Mobile Ads (AdMob RewardedAd) when publishing.
 */
interface RewardedAdManager {
    val rewardDurationSeconds: Int
    fun isRewardedAdReady(): Boolean
}

class LocalRewardedAdPreviewManager : RewardedAdManager {
    override val rewardDurationSeconds: Int = 5
    override fun isRewardedAdReady(): Boolean = true
}

data class RewardedAdUiState(
    val isVisible: Boolean = false,
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 5,
    val canClaimReward: Boolean = false
)
