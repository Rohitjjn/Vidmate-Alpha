package com.vidmatealpha.core.common.platform

enum class Platform(val displayName: String) {
    INSTAGRAM("Instagram"),
    FACEBOOK("Facebook"),
    YOUTUBE("YouTube"),
    X("X / Twitter"),
    PINTEREST("Pinterest"),
    VIMEO("Vimeo"),
    DAILYMOTION("Dailymotion"),
    REDDIT("Reddit"),
    SNAPCHAT("Snapchat"),
    SHARECHAT("ShareChat"),
    MOJ("Moj"),
}

data class MediaMetadata(
    val title: String? = null,
    val author: String? = null,
    val durationSeconds: Long? = null,
    val thumbnailUrl: String? = null,
)

/**
 * What an adapter can actually do for a link.
 *
 * None of the bundled adapters claim to download restricted content. They only
 * recognise a platform and report the lawful integration that would be needed.
 */
sealed interface DownloadCapability {
    val label: String

    data object Available : DownloadCapability {
        override val label: String = "Download available"
    }

    data class RequiresAuthorizedIntegration(val reason: String) : DownloadCapability {
        override val label: String = "Authorized integration required"
    }

    data class Limited(val reason: String) : DownloadCapability {
        override val label: String = "Limited support"
    }

    data class Unsupported(val reason: String) : DownloadCapability {
        override val label: String = "Not supported"
    }
}

data class LinkResolution(
    val originalUrl: String,
    val platform: Platform?,
    val validUrl: Boolean,
    val capability: DownloadCapability,
    val message: String,
    val metadata: MediaMetadata? = null,
)
