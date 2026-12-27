/*
 * Copyright (c) 2026 NoMercy Labs
 * SPDX-License-Identifier: MIT
 */

package com.nomercylabs.arrowz.cursor

import com.nomercylabs.arrowz.input.RemoteKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EdgeScrollerTest {

    private fun tapAt(x: Float, y: Float, key: RemoteKey): EdgeScroller.Scroll =
        EdgeScroller.scrollForTap(key, CursorPosition(x, y), width = 1920, height = 1080)

    // A tap runs no frame, so the held scroll never starts, and pressing DOWN
    // at the bottom of a long page did nothing at all.
    @Test
    fun aTapAgainstTheEdgeScrollsThePageThatWay() {
        assertTrue(tapAt(960f, 1079f, RemoteKey.Down).dy > 0)
        assertTrue(tapAt(960f, 0f, RemoteKey.Up).dy < 0)
        assertTrue(tapAt(1919f, 540f, RemoteKey.Right).dx > 0)
        assertTrue(tapAt(0f, 540f, RemoteKey.Left).dx < 0)
    }

    @Test
    fun aTapAwayFromTheEdgeOnlyMovesThePointer() {
        val still = EdgeScroller.Scroll(0, 0)
        assertEquals(still, tapAt(960f, 540f, RemoteKey.Down))
        assertEquals(still, tapAt(960f, 1079f, RemoteKey.Up))
        assertEquals(still, tapAt(0f, 540f, RemoteKey.Down))
    }
}
