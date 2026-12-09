package com.vidmatealpha.core.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class PinHasherTest {

    @Test
    fun `hash produces 256-bit digest with distinct salt`() {
        val first = PinHasher.hash("1234".toCharArray())
        val second = PinHasher.hash("1234".toCharArray())

        assertTrue(first.hash.size == 32)
        assertFalse(first.salt.contentEquals(second.salt))
        assertFalse(first.hash.contentEquals(second.hash))
    }

    @Test
    fun `verify accepts correct pin`() {
        val stored = PinHasher.hash("9876".toCharArray(), iterations = 1_000)
        assertTrue(PinHasher.verify("9876".toCharArray(), stored))
    }

    @Test
    fun `verify rejects wrong pin`() {
        val stored = PinHasher.hash("9876".toCharArray(), iterations = 1_000)
        assertFalse(PinHasher.verify("0000".toCharArray(), stored))
    }

    @Test
    fun `empty pin is rejected`() {
        try {
            PinHasher.hash(CharArray(0))
            fail("Expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) {
            assertNotEquals("", expected.message)
        }
    }
}
