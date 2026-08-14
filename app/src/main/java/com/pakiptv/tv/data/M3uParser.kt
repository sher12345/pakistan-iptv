package com.pakiptv.tv.data

/**
 * Minimal, dependency-free parser for the standard Extended M3U format used by IPTV playlists.
 *
 * Handles the lines that matter for live IPTV:
 *   #EXTM3U
 *   #EXTINF:-1 tvg-id="X" tvg-logo="url" group-title="Category",Channel Name
 *   #EXTVLCOPT:http-referrer=https://example.com/     (optional, some streams need it)
 *   #EXTVLCOPT:http-user-agent=...                     (optional)
 *   https://.../playlist.m3u8
 */
object M3uParser {

    private val attrRegex = Regex("""([a-zA-Z0-9\-]+)="([^"]*)"""")

    fun parse(raw: String): List<Channel> {
        val channels = mutableListOf<Channel>()

        var pendingName: String? = null
        var pendingLogo: String? = null
        var pendingGroup: String? = null
        var pendingReferrer: String? = null
        var pendingUserAgent: String? = null

        raw.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            when {
                line.isEmpty() -> { /* skip */ }

                line.startsWith("#EXTM3U") -> { /* header, skip */ }

                line.startsWith("#EXTINF") -> {
                    // Everything after the last comma on the #EXTINF line is the display name
                    val commaIndex = line.lastIndexOf(',')
                    pendingName = if (commaIndex != -1 && commaIndex < line.length - 1) {
                        line.substring(commaIndex + 1).trim()
                    } else {
                        "Unknown Channel"
                    }

                    val attrs = attrRegex.findAll(line).associate { it.groupValues[1] to it.groupValues[2] }
                    pendingLogo = attrs["tvg-logo"]
                    pendingGroup = attrs["group-title"] ?: attrs["tvg-group"]
                }

                line.startsWith("#EXTVLCOPT:http-referrer=") -> {
                    pendingReferrer = line.substringAfter("#EXTVLCOPT:http-referrer=").trim()
                }

                line.startsWith("#EXTVLCOPT:http-user-agent=") -> {
                    pendingUserAgent = line.substringAfter("#EXTVLCOPT:http-user-agent=").trim()
                }

                line.startsWith("#") -> { /* ignore other tags: #EXTGRP, #KODIPROP, etc. */ }

                // Any non-comment, non-empty line left is treated as the stream URL
                else -> {
                    val name = pendingName ?: "Unknown Channel"
                    channels.add(
                        Channel(
                            name = name,
                            streamUrl = line,
                            logoUrl = pendingLogo,
                            groupTitle = pendingGroup,
                            referrer = pendingReferrer,
                            userAgent = pendingUserAgent
                        )
                    )
                    // reset for next block
                    pendingName = null
                    pendingLogo = null
                    pendingGroup = null
                    pendingReferrer = null
                    pendingUserAgent = null
                }
            }
        }

        return channels
    }
}
