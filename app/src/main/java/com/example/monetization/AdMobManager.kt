package com.example.monetization

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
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
import java.lang.ref.WeakReference

class AdMobManager(context: Context) {
    private val app = context.applicationContext
    private val consent = UserMessagingPlatform.getConsentInformation(app)
    private var host: WeakReference<Activity>? = null
    private var initialized = false
    private var loadingReward = false
    private var loadingBreak = false
    private var rewarded: RewardedAd? = null
    private var interstitial: InterstitialAd? = null
    private var lastBreak = 0L
    private var showing = false
    var canShowAds by mutableStateOf(false)
        private set
    var privacyOptionsRequired by mutableStateOf(false)
        private set

    fun attach(activity: Activity) {
        host = WeakReference(activity)
        val request = ConsentRequestParameters.Builder().build()
        consent.requestConsentInfoUpdate(activity, request, {
            if (activity.isFinishing || activity.isDestroyed) return@requestConsentInfoUpdate
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { updateConsent() }
        }, { updateConsent() })
    }

    fun showPrivacyOptions() {
        val activity = currentActivity() ?: return
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { updateConsent() }
    }

    private fun currentActivity() = host?.get()?.takeUnless { it.isFinishing || it.isDestroyed }

    private fun updateConsent() {
        privacyOptionsRequired = consent.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        canShowAds = consent.canRequestAds()
        if (!canShowAds) {
            rewarded = null
            interstitial = null
            return
        }
        if (initialized) {
            preload()
            return
        }
        initialized = true
        MobileAds.initialize(app) {
            currentActivity()?.runOnUiThread { preload() }
        }
    }

    private fun preload() {
        if (!canShowAds) return
        if (!loadingReward && rewarded == null) {
            loadingReward = true
            RewardedAd.load(app, BuildConfig.REWARDED_ID, AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        loadingReward = false
                        if (canShowAds) rewarded = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        loadingReward = false
                    }
                })
        }
        if (!loadingBreak && interstitial == null) {
            loadingBreak = true
            InterstitialAd.load(app, BuildConfig.INTERSTITIAL_ID, AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        loadingBreak = false
                        if (canShowAds) interstitial = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        loadingBreak = false
                    }
                })
        }
    }

    fun showRewarded(onEarned: () -> Unit, onFinished: () -> Unit): Boolean {
        val activity = currentActivity() ?: return false
        if (showing || !canShowAds) return false
        val ad = rewarded
        if (ad == null) {
            preload()
            return false
        }
        rewarded = null
        showing = true
        var delivered = false
        ad.fullScreenContentCallback = callbacks(onFinished)
        ad.show(activity) {
            if (!delivered) {
                delivered = true
                onEarned()
            }
        }
        return true
    }

    fun showInterstitial(onShown: () -> Unit, onFinished: () -> Unit): Boolean {
        val activity = currentActivity() ?: return false
        if (showing || !canShowAds) return false
        val ad = interstitial
        if (ad == null) {
            preload()
            return false
        }
        if (lastBreak != 0L && SystemClock.elapsedRealtime() - lastBreak < 60_000L) return false
        interstitial = null
        showing = true
        ad.fullScreenContentCallback = callbacks(onFinished) {
            lastBreak = SystemClock.elapsedRealtime()
            onShown()
        }
        ad.show(activity)
        return true
    }

    private fun callbacks(onFinished: () -> Unit, onShown: () -> Unit = {}): FullScreenContentCallback {
        return object : FullScreenContentCallback() {
            private var finished = false

            override fun onAdShowedFullScreenContent() = onShown()
            override fun onAdDismissedFullScreenContent() = finish()
            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) = finish()

            private fun finish() {
                if (finished) return
                finished = true
                showing = false
                onFinished()
                preload()
            }
        }
    }
}

@Composable
fun WorldMapBanner() {
    BoxWithConstraints(Modifier.fillMaxWidth().navigationBarsPadding()) {
        val width = maxWidth.value.toInt()
        if (width < 320) return@BoxWithConstraints
        androidx.compose.runtime.key(width) {
            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { context ->
                    AdView(context).apply {
                        adUnitId = BuildConfig.WORLD_BANNER_ID
                        setAdSize(AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, width))
                        loadAd(AdRequest.Builder().build())
                    }
                },
                onRelease = { it.destroy() }
            )
        }
    }
}
