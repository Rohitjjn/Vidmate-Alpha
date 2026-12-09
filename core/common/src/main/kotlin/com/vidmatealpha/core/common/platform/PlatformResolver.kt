package com.vidmatealpha.core.common.platform

import java.net.URI

interface MediaSourceProvider {
    val platform: Platform
    fun matches(uri: URI): Boolean
    fun resolve(uri: URI): LinkResolution
}

/**
 * Shared adapter base. Subclasses only declare host matching and the honest
 * capability state for that platform.
 */
abstract class BasePlatformProvider(
    final override val platform: Platform,
    private val hostSuffixes: List<String>,
    private val capability: DownloadCapability,
    private val message: String,
) : MediaSourceProvider {

    override fun matches(uri: URI): Boolean {
        val host = uri.host?.lowercase() ?: return false
        return hostSuffixes.any { suffix -> host == suffix || host.endsWith(".$suffix") }
    }

    override fun resolve(uri: URI): LinkResolution = LinkResolution(
        originalUrl = uri.toString(),
        platform = platform,
        validUrl = true,
        capability = capability,
        message = message,
    )
}

class InstagramProvider : BasePlatformProvider(
    platform = Platform.INSTAGRAM,
    hostSuffixes = listOf("instagram.com"),
    capability = DownloadCapability.RequiresAuthorizedIntegration(
        "Instagram Reels and public posts require an authorized integration or explicit permission. Private accounts are never accessed.",
    ),
    message = "Recognised an Instagram link. No scraping or private-account access is implemented.",
)

class FacebookProvider : BasePlatformProvider(
    platform = Platform.FACEBOOK,
    hostSuffixes = listOf("facebook.com", "fb.watch"),
    capability = DownloadCapability.RequiresAuthorizedIntegration(
        "Eligible public Facebook media requires an authorized integration or permission.",
    ),
    message = "Recognised a Facebook link. Only permitted public media may be supported.",
)

class YouTubeProvider : BasePlatformProvider(
    platform = Platform.YOUTUBE,
    hostSuffixes = listOf("youtube.com", "youtu.be"),
    capability = DownloadCapability.RequiresAuthorizedIntegration(
        "YouTube does not permit stream extraction here. Use YouTube's official APIs and authorized media only.",
    ),
    message = "Recognised a YouTube link. Unauthorized stream extraction is deliberately not implemented.",
)

class XProvider : BasePlatformProvider(
    platform = Platform.X,
    hostSuffixes = listOf("x.com", "twitter.com"),
    capability = DownloadCapability.RequiresAuthorizedIntegration(
        "Eligible X/Twitter media requires an authorized integration or permission.",
    ),
    message = "Recognised an X/Twitter link. Only accessible, permitted media may be supported.",
)

class PinterestProvider : BasePlatformProvider(
    platform = Platform.PINTEREST,
    hostSuffixes = listOf("pinterest.com", "pin.it"),
    capability = DownloadCapability.RequiresAuthorizedIntegration(
        "Eligible public Pinterest media requires an authorized integration or permission.",
    ),
    message = "Recognised a Pinterest link. Only permitted public media may be supported.",
)

class VimeoProvider : BasePlatformProvider(
    platform = Platform.VIMEO,
    hostSuffixes = listOf("vimeo.com"),
    capability = DownloadCapability.RequiresAuthorizedIntegration(
        "Permitted Vimeo media requires an authorized integration or permission.",
    ),
    message = "Recognised a Vimeo link. Respect the uploader's permissions and Vimeo's terms.",
)

class DailymotionProvider : BasePlatformProvider(
    platform = Platform.DAILYMOTION,
    hostSuffixes = listOf("dailymotion.com", "dai.ly"),
    capability = DownloadCapability.RequiresAuthorizedIntegration(
        "Permitted Dailymotion media requires an authorized integration or permission.",
    ),
    message = "Recognised a Dailymotion link. Only permitted media may be supported.",
)

class RedditProvider : BasePlatformProvider(
    platform = Platform.REDDIT,
    hostSuffixes = listOf("reddit.com", "redd.it"),
    capability = DownloadCapability.RequiresAuthorizedIntegration(
        "Eligible public Reddit media requires an authorized integration or permission.",
    ),
    message = "Recognised a Reddit link. Only public, permitted media may be supported.",
)

class SnapchatProvider : BasePlatformProvider(
    platform = Platform.SNAPCHAT,
    hostSuffixes = listOf("snapchat.com"),
    capability = DownloadCapability.RequiresAuthorizedIntegration(
        "Snapchat content may only be used when the creator explicitly makes it available for download.",
    ),
    message = "Recognised a Snapchat link. Downloading is allowed only with explicit creator permission.",
)

class ShareChatProvider : BasePlatformProvider(
    platform = Platform.SHARECHAT,
    hostSuffixes = listOf("sharechat.com"),
    capability = DownloadCapability.RequiresAuthorizedIntegration(
        "Eligible public ShareChat media requires an authorized integration or permission.",
    ),
    message = "Recognised a ShareChat link. Only permitted public media may be supported.",
)

class MojProvider : BasePlatformProvider(
    platform = Platform.MOJ,
    hostSuffixes = listOf("moj.com"),
    capability = DownloadCapability.RequiresAuthorizedIntegration(
        "Eligible public Moj media requires an authorized integration or permission.",
    ),
    message = "Recognised a Moj link. Only permitted public media may be supported.",
)

class PlatformResolver(
    private val providers: List<MediaSourceProvider> = defaultProviders(),
) {

    fun resolve(rawUrl: String): LinkResolution {
        val trimmed = rawUrl.trim()

        val uri = runCatching { URI(trimmed) }.getOrNull()
        val scheme = uri?.scheme?.lowercase()
        if (uri == null || (scheme != "http" && scheme != "https") || uri.host.isNullOrBlank()) {
            return LinkResolution(
                originalUrl = trimmed,
                platform = null,
                validUrl = false,
                capability = DownloadCapability.Unsupported("Enter a valid http(s) media link."),
                message = "That does not look like a valid media link.",
            )
        }

        val provider = providers.firstOrNull { it.matches(uri) }
            ?: return directMedia(trimmed, uri)

        return provider.resolve(uri)
    }

    private fun directMedia(rawUrl: String, uri: URI): LinkResolution {
        val extension = uri.path.orEmpty().substringAfterLast('.', "").lowercase()
        return if (extension in DIRECT_MEDIA_EXTENSIONS) {
            LinkResolution(
                originalUrl = rawUrl,
                platform = null,
                validUrl = true,
                capability = DownloadCapability.Available,
                message = "Direct media link.",
            )
        } else {
            LinkResolution(
                originalUrl = rawUrl,
                platform = null,
                validUrl = true,
                capability = DownloadCapability.Unsupported("No adapter is registered for this host."),
                message = "This link is not from a platform supported by VidMate Alpha yet.",
            )
        }
    }

    companion object {
        private val DIRECT_MEDIA_EXTENSIONS = setOf(
            "mp4", "mkv", "webm", "m4v", "mov", "mp3", "m4a", "aac", "flac", "wav", "ogg", "opus",
        )

        fun defaultProviders(): List<MediaSourceProvider> = listOf(
            InstagramProvider(),
            FacebookProvider(),
            YouTubeProvider(),
            XProvider(),
            PinterestProvider(),
            VimeoProvider(),
            DailymotionProvider(),
            RedditProvider(),
            SnapchatProvider(),
            ShareChatProvider(),
            MojProvider(),
        )
    }
}
