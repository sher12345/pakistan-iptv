package com.pakiptv.tv.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Live source: iptv-org's community-maintained, publicly-updated Pakistan channel list.
 * This repo is continuously updated by contributors, so re-fetching it on every app launch
 * gives you current working stream URLs without shipping app updates.
 *
 * Repo: https://github.com/iptv-org/iptv  (streams/pk.m3u)
 * License / usage: publicly listed stream URLs, indexed only (no video hosted by iptv-org).
 * Verify individual channel licensing/authorization for your region before public redistribution.
 */
object PlaylistRepository {

    private const val LIVE_PLAYLIST_URL =
        "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/pk.m3u"

    private const val FALLBACK_ASSET = "pk_fallback.m3u"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    sealed class Result {
        data class Success(val channels: List<Channel>, val fromCache: Boolean) : Result()
        data class Error(val message: String) : Result()
    }

    suspend fun loadPakistaniChannels(context: Context): Result = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(LIVE_PLAYLIST_URL).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) throw IOException("Empty playlist body")
                val channels = M3uParser.parse(body)
                if (channels.isEmpty()) throw IOException("Parsed 0 channels from live playlist")
                return@withContext Result.Success(channels, fromCache = false)
            }
        } catch (e: Exception) {
            // Live fetch failed (no internet, source down, etc.) — fall back to bundled snapshot
            return@withContext try {
                val text = context.assets.open(FALLBACK_ASSET).bufferedReader().use { it.readText() }
                val channels = M3uParser.parse(text)
                Result.Success(channels, fromCache = true)
            } catch (inner: Exception) {
                Result.Error("Could not load channel list: ${e.message ?: inner.message}")
            }
        }
    }
}
