package com.vidmatealpha.core.common.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileNameSanitizerTest {

    @Test
    fun `replaces illegal characters`() {
        assertEquals("a_b_c_d_e", FileNameSanitizer.sanitize("a/b\\c:d*e"))
    }

    @Test
    fun `collapses whitespace`() {
        assertEquals("my video file.mp4", FileNameSanitizer.sanitize("  my   video \t file.mp4  "))
    }

    @Test
    fun `uses fallback for empty input`() {
        assertEquals("download", FileNameSanitizer.sanitize("   "))
        assertEquals("fallback", FileNameSanitizer.sanitize("///", "fallback"))
    }

    @Test
    fun `guards reserved windows names`() {
        assertTrue(FileNameSanitizer.sanitize("CON").startsWith("_"))
        assertTrue(FileNameSanitizer.sanitize("com1.txt").startsWith("_"))
    }

    @Test
    fun `trims trailing dots and bounds length`() {
        val longName = "x".repeat(300) + "..."
        val sanitized = FileNameSanitizer.sanitize(longName)
        assertFalse(sanitized.endsWith("."))
        assertTrue(sanitized.length <= 120)
    }
}
