package com.clubvdz.wordsearch.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Loads theme packs from bundled JSON assets. Everything ships offline; this is
 * the only place puzzle content enters the app, so adding a "content update" is
 * just dropping another JSON file in assets/packs and listing it in the
 * manifest (spec §5, §9 fast-follows).
 */
class ContentRepository(private val appContext: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private var manifestCache: List<PackEntry>? = null
    private val packCache = HashMap<String, Pack>()

    /** Number of packs unlocked from the very first launch (no friction). */
    val freePackCount = 3

    suspend fun manifest(): List<PackEntry> = withContext(Dispatchers.IO) {
        manifestCache ?: run {
            val text = appContext.assets.open("packs/manifest.json")
                .bufferedReader().use { it.readText() }
            val parsed = json.decodeFromString<PackManifest>(text).packs
            manifestCache = parsed
            parsed
        }
    }

    suspend fun loadPack(id: String): Pack? = withContext(Dispatchers.IO) {
        packCache[id]?.let { return@withContext it }
        val entry = manifest().firstOrNull { it.id == id } ?: return@withContext null
        val text = appContext.assets.open(entry.file)
            .bufferedReader().use { it.readText() }
        val pack = json.decodeFromString<Pack>(text)
        packCache[id] = pack
        pack
    }

    suspend fun firstPackId(): String? = manifest().firstOrNull()?.id

    /** Resolve the word pool for a specific puzzle id. */
    suspend fun wordsFor(packId: String, puzzleId: String): List<String> =
        loadPack(packId)?.puzzles?.firstOrNull { it.id == puzzleId }?.words ?: emptyList()
}
