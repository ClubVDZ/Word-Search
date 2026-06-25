package com.clubvdz.wordsearch.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// One DataStore for the whole app. No account, no login — purely local
// persistence (spec §6: friction this audience won't tolerate).
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "word_search")

/** User-facing settings, all with senior-friendly defaults. */
data class Settings(
    val textSize: TextSize = TextSize.DEFAULT,
    val themeMode: ThemeMode = ThemeMode.DEFAULT,
    val soundOn: Boolean = true,
    val difficulty: Difficulty = Difficulty.DEFAULT,
    val removeAds: Boolean = false,
    /** Whether the one-time honest "ads keep this free" line has been shown. */
    val adValueLineShown: Boolean = false,
)

/** A puzzle the player can resume exactly where they left off (spec §2, §3.1). */
@Serializable
data class SavedGame(
    val packId: String,
    val puzzleId: String,
    val difficulty: String,
    val found: List<String> = emptyList(),
    val freeHintUsed: Boolean = false,
)

/** Progress + unlocks. Stored as one JSON blob for simple atomic updates. */
@Serializable
data class Progress(
    val completed: Map<String, List<String>> = emptyMap(),
    val unlockedPacks: List<String> = emptyList(),
    val current: SavedGame? = null,
)

class AppPreferences(private val appContext: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SOUND_ON = booleanPreferencesKey("sound_on")
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val REMOVE_ADS = booleanPreferencesKey("remove_ads")
        val AD_VALUE_LINE_SHOWN = booleanPreferencesKey("ad_value_line_shown")
        val PROGRESS = stringPreferencesKey("progress_json")
    }

    val settings: Flow<Settings> = appContext.dataStore.data.map { p ->
        Settings(
            textSize = TextSize.fromName(p[Keys.TEXT_SIZE]),
            themeMode = ThemeMode.fromName(p[Keys.THEME_MODE]),
            soundOn = p[Keys.SOUND_ON] ?: true,
            difficulty = Difficulty.fromName(p[Keys.DIFFICULTY]),
            removeAds = p[Keys.REMOVE_ADS] ?: false,
            adValueLineShown = p[Keys.AD_VALUE_LINE_SHOWN] ?: false,
        )
    }

    val progress: Flow<Progress> = appContext.dataStore.data.map { p ->
        p[Keys.PROGRESS]?.let { runCatching { json.decodeFromString<Progress>(it) }.getOrNull() }
            ?: Progress()
    }

    suspend fun setTextSize(value: TextSize) = put(Keys.TEXT_SIZE, value.name)
    suspend fun setThemeMode(value: ThemeMode) = put(Keys.THEME_MODE, value.name)
    suspend fun setSoundOn(value: Boolean) = put(Keys.SOUND_ON, value)
    suspend fun setDifficulty(value: Difficulty) = put(Keys.DIFFICULTY, value.name)
    suspend fun setRemoveAds(value: Boolean) = put(Keys.REMOVE_ADS, value)
    suspend fun setAdValueLineShown(value: Boolean) = put(Keys.AD_VALUE_LINE_SHOWN, value)

    suspend fun updateProgress(transform: (Progress) -> Progress) {
        appContext.dataStore.edit { prefs ->
            val current = prefs[Keys.PROGRESS]
                ?.let { runCatching { json.decodeFromString<Progress>(it) }.getOrNull() }
                ?: Progress()
            prefs[Keys.PROGRESS] = json.encodeToString(Progress.serializer(), transform(current))
        }
    }

    private suspend fun <T> put(key: Preferences.Key<T>, value: T) {
        appContext.dataStore.edit { it[key] = value }
    }
}
