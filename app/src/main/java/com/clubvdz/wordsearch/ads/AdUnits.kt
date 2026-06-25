package com.clubvdz.wordsearch.ads

import com.clubvdz.wordsearch.BuildConfig

/**
 * Ad unit ids. The values below are Google's official **test** unit ids — they
 * always serve safe test ads. Replace [Live] ids with your real AdMob units
 * before publishing, and keep test ids in debug so development never risks an
 * AdMob policy strike for clicking your own live ads.
 */
object AdUnits {

    private object Test {
        const val REWARDED = "ca-app-pub-3940256099942544/5224354917"
        const val INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
        const val BANNER = "ca-app-pub-3940256099942544/6300978111"
    }

    private object Live {
        // TODO: replace with your real AdMob ad unit ids before release.
        const val REWARDED = "ca-app-pub-3940256099942544/5224354917"
        const val INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
        const val BANNER = "ca-app-pub-3940256099942544/6300978111"
    }

    private val useTest = BuildConfig.DEBUG

    val rewarded: String get() = if (useTest) Test.REWARDED else Live.REWARDED
    val interstitial: String get() = if (useTest) Test.INTERSTITIAL else Live.INTERSTITIAL
    val banner: String get() = if (useTest) Test.BANNER else Live.BANNER
}
