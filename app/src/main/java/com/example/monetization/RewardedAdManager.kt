package com.example.monetization

import android.app.Activity
import android.os.SystemClock
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

class RewardedAdManager(private val activity: Activity) {
    private val consent = UserMessagingPlatform.getConsentInformation(activity)
    private var rewarded: RewardedAd? = null
    private var interstitial: InterstitialAd? = null
    private var initialized = false
    private var loadingRewarded = false
    private var loadingInterstitial = false
    private var rewardedLoadedAt = 0L
    private var interstitialLoadedAt = 0L
    private var lastFullScreenAt: Long? = null
    private var shownInterstitials = 0
    private val _showing = MutableStateFlow(false)
    val showing = _showing.asStateFlow()
    private val _privacyRequired = MutableStateFlow(false)
    val privacyRequired = _privacyRequired.asStateFlow()

    fun prepare() {
        if (!BuildConfig.DEBUG) return
        consent.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                _privacyRequired.value = consent.privacyOptionsRequirementStatus ==
                    ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { refresh() }
            },
            { refresh() }
        )
    }

    fun privacyOptions() {
        if (!_privacyRequired.value || _showing.value) return
        UserMessagingPlatform.showPrivacyOptionsForm(activity) {
            rewarded = null
            interstitial = null
            refresh()
        }
    }

    private fun canLoad() = BuildConfig.DEBUG && consent.canRequestAds() &&
        !activity.isDestroyed && !activity.isFinishing

    private fun refresh() {
        if (!canLoad()) return
        if (initialized) {
            loadRewarded()
            loadInterstitial()
        } else {
            MobileAds.initialize(activity) {
                activity.runOnUiThread {
                    initialized = true
                    if (canLoad()) refresh()
                }
            }
        }
    }

    fun showRewarded(onResult: (Boolean) -> Unit): Boolean {
        if (!canLoad() || _showing.value) return false
        if (SystemClock.elapsedRealtime() - rewardedLoadedAt >= AD_MAX_AGE_MS) rewarded = null
        val ad = rewarded
        if (ad == null) {
            refresh()
            return false
        }
        rewarded = null
        _showing.value = true
        var earned = false
        ad.fullScreenContentCallback = completion { displayed ->
            onResult(earned && displayed)
        }
        ad.show(activity) { earned = true }
        return true
    }

    fun showBetweenLevels(level: Int, followedRewardedAd: Boolean, onDone: () -> Unit) {
        val now = SystemClock.elapsedRealtime()
        if (now - interstitialLoadedAt >= AD_MAX_AGE_MS) interstitial = null
        val ad = interstitial
        val last = lastFullScreenAt
        if (!canLoad() || level <= 3 || followedRewardedAd || _showing.value || ad == null ||
            shownInterstitials >= 3 || (last != null && now - last < 90_000L) ||
            Random.nextInt(3) != 0
        ) {
            if (initialized && ad == null) loadInterstitial()
            onDone()
            return
        }
        interstitial = null
        _showing.value = true
        ad.fullScreenContentCallback = completion { displayed ->
            if (displayed) shownInterstitials++
            onDone()
        }
        ad.show(activity)
    }

    private fun completion(finish: (Boolean) -> Unit) = object : FullScreenContentCallback() {
        private var finished = false

        override fun onAdDismissedFullScreenContent() = done(true)
        override fun onAdFailedToShowFullScreenContent(error: AdError) = done(false)

        private fun done(displayed: Boolean) {
            if (finished) return
            finished = true
            _showing.value = false
            if (displayed) lastFullScreenAt = SystemClock.elapsedRealtime()
            finish(displayed)
            if (canLoad()) refresh()
        }
    }

    private fun loadRewarded() {
        if (!canLoad() || loadingRewarded || rewarded != null) return
        loadingRewarded = true
        RewardedAd.load(activity, TEST_REWARDED, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    loadingRewarded = false
                    if (canLoad()) {
                        rewarded = ad
                        rewardedLoadedAt = SystemClock.elapsedRealtime()
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loadingRewarded = false
                }
            }
        )
    }

    private fun loadInterstitial() {
        if (!canLoad() || loadingInterstitial || interstitial != null) return
        loadingInterstitial = true
        InterstitialAd.load(activity, TEST_INTERSTITIAL, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    loadingInterstitial = false
                    if (canLoad()) {
                        interstitial = ad
                        interstitialLoadedAt = SystemClock.elapsedRealtime()
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loadingInterstitial = false
                }
            }
        )
    }

    private companion object {
        const val AD_MAX_AGE_MS = 3_600_000L
        const val TEST_REWARDED = "ca-app-pub-3940256099942544/5224354917"
        const val TEST_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    }
}
