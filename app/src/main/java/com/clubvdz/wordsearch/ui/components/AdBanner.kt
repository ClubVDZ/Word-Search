package com.clubvdz.wordsearch.ui.components

import android.app.Activity
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView
import com.clubvdz.wordsearch.ads.AdUnits
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

/**
 * A single static, anchored banner for menu/results screens only — never over
 * the play grid (spec §2). Kept deliberately simple; if testing shows removing
 * it lifts retention, delete the call sites and lean on rewarded video.
 */
@Composable
fun AdBanner(activity: Activity, modifier: Modifier = Modifier) {
    val widthDp = LocalConfiguration.current.screenWidthDp
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            val adView = AdView(context).apply {
                adUnitId = AdUnits.banner
                val size = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, widthDp)
                setAdSize(size)
                loadAd(AdRequest.Builder().build())
            }
            FrameLayout(context).apply { addView(adView) }
        },
    )
}
