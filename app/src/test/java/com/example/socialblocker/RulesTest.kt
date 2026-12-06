package com.example.socialblocker

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesTest {
    private fun at(h: Int, m: Int) = Rules.blockedUntil(LocalTime.of(h, m))

    @Test fun schedule() {
        assertEquals(LocalTime.of(14, 0), at(0, 0))
        assertEquals(LocalTime.of(14, 0), at(13, 59))
        assertNull(at(14, 0))
        assertNull(at(14, 59))
        assertEquals(LocalTime.of(21, 30), at(15, 0))
        assertEquals(LocalTime.of(21, 30), at(21, 29))
        assertNull(at(21, 30))
        assertNull(at(23, 29))
        // The late block runs through midnight into the 00:00 one.
        assertEquals(LocalTime.of(14, 0), at(23, 30))
        assertEquals(LocalTime.of(14, 0), at(23, 59))
    }

    @Test fun nextStart() {
        assertEquals(LocalTime.of(15, 0), Rules.nextBlockStart(LocalTime.of(14, 10)))
        assertEquals(LocalTime.of(23, 30), Rules.nextBlockStart(LocalTime.of(22, 0)))
    }

    @Test fun format() {
        assertEquals("07:05", Rules.fmt(LocalTime.of(7, 5)))
        assertEquals("24:00", Rules.fmt(LocalTime.MAX))
    }

    @Test fun urls() {
        assertTrue(Rules.isBlockedUrl("instagram.com"))
        assertTrue(Rules.isBlockedUrl("https://www.instagram.com/reels/"))
        assertTrue(Rules.isBlockedUrl("m.youtube.com/watch?v=1"))
        assertTrue(Rules.isBlockedUrl("youtu.be/abc"))
        assertTrue(Rules.isBlockedUrl("X.com"))
        assertTrue(Rules.isBlockedUrl("es.linkedin.com:443/feed"))
        assertFalse(Rules.isBlockedUrl("netflix.com"))
        assertFalse(Rules.isBlockedUrl("box.com"))
        assertFalse(Rules.isBlockedUrl("google.com/search?q=instagram.com"))
        assertFalse(Rules.isBlockedUrl("how to use x.com"))
        assertFalse(Rules.isBlockedUrl(""))
    }
}
