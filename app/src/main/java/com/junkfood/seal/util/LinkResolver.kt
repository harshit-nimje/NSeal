package com.junkfood.seal.util

import java.net.URI

enum class LinkType(val label: String) {
    Video("DIRECT VIDEO FILE"),
    Audio("DIRECT AUDIO FILE"),
    Stream("HLS / DASH STREAM"),
    Feed("PODCAST FEED: CHOOSE PLAYLIST"),
    Protected("DRM PROTECTED: CAN'T DOWNLOAD"),
    Website("WEBSITE"),
}

object LinkResolver {
    private val video = setOf("mp4", "webm", "mkv", "mov")
    private val audio = setOf("mp3", "m4a", "wav", "flac", "ogg", "opus")
    private val drmHosts =
        setOf(
            "open.spotify.com", "spotify.link", "music.apple.com", "netflix.com", "primevideo.com", "hotstar.com", "disneyplus.com",
        )

    fun classify(url: String): LinkType {
        val uri = runCatching { URI(url) }.getOrNull() ?: return LinkType.Website
        val host = uri.host.orEmpty().lowercase().removePrefix("www.")
        val path = uri.path.orEmpty().lowercase()
        val ext = path.substringAfterLast('/').substringAfterLast('.', "")
        return when {
            drmHosts.any { host == it || host.endsWith(".$it") } -> LinkType.Protected
            ext in video -> LinkType.Video
            ext in audio -> LinkType.Audio
            ext == "m3u8" || ext == "mpd" -> LinkType.Stream
            ext == "rss" || path.endsWith("/feed") || host.startsWith("feeds.") -> LinkType.Feed
            else -> LinkType.Website
        }
    }
}

const val DRM_MESSAGE =
    "This service is DRM protected, so NSeal can't download it. " +
        "For podcasts, paste the show's public RSS feed instead."

/** Rewrites the common yt-dlp failures; anything else (including cancellation) is untouched. */
fun Throwable.readable(): Throwable {
    val raw = message.orEmpty()
    val text =
        when {
            "Unsupported URL" in raw -> "No downloadable media found on this page."
            "DRM" in raw -> DRM_MESSAGE
            "Sign in" in raw || "login required" in raw.lowercase() ->
                "This link needs a login. Add a cookie profile in Settings > Network."
            "HTTP Error 404" in raw -> "Link not found (404)."
            "Unable to download webpage" in raw -> "Couldn't reach the site. Check your connection."
            else -> return this
        }
    return Exception(text, this)
}
