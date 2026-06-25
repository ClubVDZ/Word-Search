package com.clubvdz.wordsearch.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

/**
 * Thin wrapper around AdMob that enforces the app's ad-UX rules (spec §2, §4):
 *
 *  - Rewarded video is **opt-in, user-initiated only** — never auto-played.
 *  - Audio is muted by default so a loud creative can never blast a senior user.
 *  - Interstitials are capped to at most once per ~3 minutes and only at pack
 *    completion. (Disabled entirely in v1 via [interstitialsEnabled] — the clean
 *    reputation is worth more than the pennies; flip it on cautiously later.)
 *
 * If an ad fails to load (e.g. offline), callers simply fall back to the free
 * hint — the game is never gated behind an ad.
 */
class AdManager(private val appContext: Context) {

    companion object {
        private const val TAG = "AdManager"
        private const val INTERSTITIAL_MIN_GAP_MS = 3 * 60 * 1000L
        /** Ship v1 without interstitials; turn on later while watching reviews. */
        const val interstitialsEnabled = false
    }

    private val consentInformation: ConsentInformation =
        UserMessagingPlatform.getConsentInformation(appContext)

    private var initialized = false
    private var adsRemoved = false

    private var rewardedAd: RewardedAd? = null
    private var rewardedLoading = false

    private var interstitialAd: InterstitialAd? = null
    private var lastInterstitialAt = 0L

    /** Reflects the user's "remove ads" purchase (future IAP, spec §7). */
    fun setAdsRemoved(removed: Boolean) {
        adsRemoved = removed
    }

    /**
     * Gather consent (UMP) then initialise the Mobile Ads SDK. Safe to call on
     * every launch; the SDK and UMP both no-op when already satisfied.
     */
    fun initialize(activity: Activity) {
        val params = ConsentRequestParameters.Builder().build()
        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    if (consentInformation.canRequestAds()) startSdk()
                }
            },
            { error -> Log.w(TAG, "Consent update failed: ${error.message}") },
        )
        // If consent was already obtained in a previous session, init right away.
        if (consentInformation.canRequestAds()) startSdk()
    }

    private fun startSdk() {
        if (initialized) return
        initialized = true
        MobileAds.initialize(appContext) {
            // Mute by default — the core promise: no loud, auto-playing ads.
            MobileAds.setAppMuted(true)
            MobileAds.setAppVolume(0f)
            preloadRewarded()
            if (interstitialsEnabled) preloadInterstitial()
        }
    }

    // ---- Rewarded video (the only ads users ever see, by their own choice) ----

    fun preloadRewarded() {
        if (adsRemoved || !initialized || rewardedAd != null || rewardedLoading) return
        rewardedLoading = true
        RewardedAd.load(
            appContext,
            AdUnits.rewarded,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    rewardedLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Rewarded load failed: ${error.message}")
                    rewardedAd = null
                    rewardedLoading = false
                }
            },
        )
    }

    fun isRewardedReady(): Boolean = !adsRemoved && rewardedAd != null

    /**
     * Show the rewarded ad. [onReward] runs only if the user earns the reward;
     * [onUnavailable] runs if no ad is ready (caller should fall back to a free
     * hint or a friendly "try again" message). Returns exactly to the puzzle
     * state afterward — no surprise second ad (spec §4).
     */
    fun showRewarded(
        activity: Activity,
        onReward: () -> Unit,
        onUnavailable: () -> Unit,
    ) {
        val ad = rewardedAd
        if (adsRemoved || ad == null) {
            onUnavailable()
            preloadRewarded()
            return
        }
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                preloadRewarded()
                if (earned) onReward()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                preloadRewarded()
                onUnavailable()
            }
        }
        ad.show(activity, OnUserEarnedRewardListener { earned = true })
    }

    // ---- Interstitial (off in v1; capped + muted when enabled) ----

    private fun preloadInterstitial() {
        if (adsRemoved || !interstitialsEnabled || interstitialAd != null) return
        InterstitialAd.load(
            appContext,
            AdUnits.interstitial,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                }
            },
        )
    }

    /** Show an interstitial only if enabled, not capped, and one is ready. */
    fun maybeShowInterstitialAtPackComplete(activity: Activity) {
        if (adsRemoved || !interstitialsEnabled) return
        val now = System.currentTimeMillis()
        if (now - lastInterstitialAt < INTERSTITIAL_MIN_GAP_MS) return
        val ad = interstitialAd ?: return
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                preloadInterstitial()
            }
        }
        lastInterstitialAt = now
        ad.show(activity)
    }
}
