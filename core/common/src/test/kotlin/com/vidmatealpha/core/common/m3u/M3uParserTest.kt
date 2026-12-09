package com.vidmatealpha.core.common.m3u

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class M3uParserTest {

    @Test
    fun `parses channels with attributes`() {
        val playlist = """
            #EXTM3U
            #EXTINF:-1 tvg-id="one" tvg-logo="https://example.com/one.png" group-title="News",One News
            https://example.com/one.m3u8
            #EXTINF:-1 group-title="Sports",Two Sports
            https://example.com/two.m3u8
        """.trimIndent()

        val channels = M3uParser.parse(playlist)

        assertEquals(2, channels.size)
        assertEquals("One News", channels[0].name)
        assertEquals("News", channels[0].group)
        assertEquals("https://example.com/one.png", channels[0].logoUrl)
        assertEquals("https://example.com/one.m3u8", channels[0].url)
        assertEquals("Two Sports", channels[1].name)
        assertEquals("Sports", channels[1].group)
        assertNull(channels[1].logoUrl)
    }

    @Test
    fun `falls back to last path segment when name is missing`() {
        val channels = M3uParser.parse(
            """
                #EXTM3U
                https://example.com/live/channel-9.m3u8
            """.trimIndent(),
        )

        assertEquals(1, channels.size)
        assertEquals("channel-9.m3u8", channels[0].name)
    }

    @Test
    fun `ignores comments and blank lines`() {
        val channels = M3uParser.parse(
            """
                #EXTM3U
                # a plain comment

                #EXTINF:-1,Channel
                #EXTVLCOPT:network-caching=1000
                https://example.com/stream.m3u8
            """.trimIndent(),
        )

        assertEquals(1, channels.size)
        assertEquals("Channel", channels[0].name)
    }

    @Test
    fun `empty content yields empty list`() {
        assertTrue(M3uParser.parse("").isEmpty())
        assertTrue(M3uParser.parse("#EXTM3U").isEmpty())
    }
}
