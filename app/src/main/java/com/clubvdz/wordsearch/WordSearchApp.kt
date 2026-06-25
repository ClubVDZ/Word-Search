package com.clubvdz.wordsearch

import android.app.Application
import com.clubvdz.wordsearch.ads.AdManager
import com.clubvdz.wordsearch.data.AppPreferences
import com.clubvdz.wordsearch.data.ContentRepository

/**
 * Tiny manual dependency graph — no DI framework needed for an app this size,
 * and fewer dependencies keeps the APK small for the cheaper devices this
 * audience often uses (spec §6).
 */
class WordSearchApp : Application() {
    lateinit var contentRepository: ContentRepository
        private set
    lateinit var preferences: AppPreferences
        private set
    lateinit var adManager: AdManager
        private set

    override fun onCreate() {
        super.onCreate()
        contentRepository = ContentRepository(this)
        preferences = AppPreferences(this)
        adManager = AdManager(this)
    }
}
