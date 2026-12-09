package com.vidmatealpha.core.common.platform

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformResolverTest {

    private val resolver = PlatformResolver()

    @Test
    fun `detects every bundled platform`() {
        val expectations = mapOf(
            "https://www.instagram.com/reel/abc123" to Platform.INSTAGRAM,
            "https://fb.watch/abc123" to Platform.FACEBOOK,
            "https://youtu.be/abc123" to Platform.YOUTUBE,
            "https://x.com/user/status/1" to Platform.X,
            "https://pin.it/abc123" to Platform.PINTEREST,
            "https://vimeo.com/123456" to Platform.VIMEO,
            "https://dai.ly/abc123" to Platform.DAILYMOTION,
            "https://redd.it/abc123" to Platform.REDDIT,
            "https://www.snapchat.com/add/someone" to Platform.SNAPCHAT,
            "https://sharechat.com/post/abc123" to Platform.SHARECHAT,
            "https://moj.com/video/abc123" to Platform.MOJ,
        )

        expectations.forEach { (url, platform) ->
            val result = resolver.resolve(url)
            assertEquals("$url should map to $platform", platform, result.platform)
            assertTrue("$url should be a valid URL", result.validUrl)
        }
    }

    @Test
    fun `adapters do not claim unauthorised downloads`() {
        val result = resolver.resolve("https://www.youtube.com/watch?v=abc123")
        assertEquals(Platform.YOUTUBE, result.platform)
        assertTrue(
            "YouTube must require an authorised integration, not claim availability",
            result.capability is DownloadCapability.RequiresAuthorizedIntegration,
        )
    }

    @Test
    fun `direct media link is available`() {
        val result = resolver.resolve("https://cdn.example.com/videos/clip.mp4")
        assertTrue(result.validUrl)
        assertNull(result.platform)
        assertEquals(DownloadCapability.Available, result.capability)
    }

    @Test
    fun `rejects non http schemes`() {
        val result = resolver.resolve("ftp://example.com/video.mp4")
        assertFalse(result.validUrl)
        assertNull(result.platform)
        assertTrue(result.capability is DownloadCapability.Unsupported)
    }

    @Test
    fun `rejects malformed input`() {
        val result = resolver.resolve("not a url")
        assertFalse(result.validUrl)
        assertTrue(result.capability is DownloadCapability.Unsupported)
    }

    @Test
    fun `unknown host is unsupported but still a valid url`() {
        val result = resolver.resolve("https://example.com/page")
        assertTrue(result.validUrl)
        assertNull(result.platform)
        assertTrue(result.capability is DownloadCapability.Unsupported)
    }

    @Test
    fun `default provider list is complete and unique`() {
        val providers = PlatformResolver.defaultProviders()
        assertEquals(11, providers.size)
        assertEquals(11, providers.map { it.platform }.toSet().size)
    }
}
