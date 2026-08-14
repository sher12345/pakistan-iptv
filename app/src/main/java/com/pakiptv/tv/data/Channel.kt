package com.pakiptv.tv.data

/**
 * One entry parsed from an M3U playlist.
 *
 * @param name         Display name, e.g. "PTV News"
 * @param streamUrl    The actual media URL (usually an .m3u8 HLS playlist)
 * @param logoUrl      Optional channel logo (tvg-logo attribute), may be null
 * @param groupTitle   Optional category (tvg-group / group-title attribute)
 * @param referrer     Optional HTTP referrer some streams require (#EXTVLCOPT:http-referrer=...)
 * @param userAgent    Optional custom User-Agent some streams require
 */
data class Channel(
    val name: String,
    val streamUrl: String,
    val logoUrl: String? = null,
    val groupTitle: String? = null,
    val referrer: String? = null,
    val userAgent: String? = null
)
