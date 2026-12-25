/**
 * Blazify Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 */

package com.blazify.music.ui.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionTileWidthTest {
    private fun width(row: Int, count: Int) = actionTileWidth(row.dp, count).value

    /** Whole tiles in view before the row is swiped, and how many dp of the next one show. */
    private fun inView(row: Int, count: Int): Pair<Int, Float> {
        val tile = width(row, count)
        var whole = 0
        var left = row - 4f // the row starts 4 dp in, and tiles stand 12 dp apart
        while (whole < count && left > tile - 0.01f) {
            whole++
            left -= tile + 12f
        }
        return whole to if (whole < count) left else 0f
    }

    private fun assertInView(whole: Int, peek: Float, row: Int, count: Int) {
        val (tiles, next) = inView(row, count)
        assertEquals("whole tiles of $count in $row dp", whole, tiles)
        assertEquals("the next of $count in $row dp", peek, next, 0.01f)
    }

    @Test
    fun `a phone keeps three whole tiles and shows a piece of the fourth`() {
        assertInView(whole = 3, peek = 20f, row = 344, count = 5) // the player's menu, 384 dp wide phone
        assertEquals(94.67f, width(row = 344, count = 5), 0.01f)
        assertInView(whole = 3, peek = 20f, row = 336, count = 4) // a song's menu on the same phone
        assertEquals(92f, width(row = 336, count = 4), 0.01f)
        assertInView(whole = 3, peek = 20f, row = 320, count = 5) // the player's menu, 360 dp wide phone
    }

    @Test
    fun `one tile fewer rather than tiles too narrow`() {
        assertInView(whole = 2, peek = 20f, row = 312, count = 4) // three would be 84 dp each
        assertEquals(132f, width(row = 312, count = 4), 0.01f)
        assertInView(whole = 2, peek = 20f, row = 280, count = 5)
    }

    @Test
    fun `a wider screen shows more tiles`() {
        assertInView(whole = 4, peek = 20f, row = 460, count = 5)
    }

    @Test
    fun `tiles that nearly fit all show, with no piece of a next one`() {
        assertInView(whole = 3, peek = 0f, row = 336, count = 3) // a file on this phone has three
        assertEquals(101.33f, width(row = 336, count = 3), 0.01f)
        assertInView(whole = 5, peek = 0f, row = 560, count = 5)
    }

    @Test
    fun `tiles that all fit keep their width`() {
        assertEquals(108f, width(row = 344, count = 2), 0f)
        assertEquals(108f, width(row = 596, count = 5), 0f) // exactly enough for five
        assertEquals(108f, width(row = 600, count = 5), 0f)
    }

    @Test
    fun `no tile is narrower than four fifths of its usual width`() {
        for (count in 1..5) {
            for (row in 260..600) {
                val tile = width(row, count)
                assertTrue("$count tiles in $row dp are $tile dp", tile >= 86.39f)
                val (whole, next) = inView(row, count)
                if (whole < count) assertEquals("$count tiles in $row dp", 20f, next, 0.01f)
            }
        }
    }
}
