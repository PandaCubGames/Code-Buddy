// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ScanOnceTest {
    private var scans = 0

    private val once =
        ScanOnce {
            scans++
            ScanResult(emptyList(), emptyList(), "scan $scans")
        }

    @Test
    fun `ensure scans only once`() {
        val first = once.ensure()
        val second = once.ensure()
        assertEquals(1, scans)
        assertSame(first, second)
        assertSame(first, once.last)
        assertEquals("scan 1", first.problem)
    }

    @Test
    fun `rerun always scans again and replaces the result`() {
        once.ensure()
        val second = once.rerun()
        val third = once.rerun()
        assertEquals(3, scans)
        assertEquals("scan 2", second.problem)
        assertEquals("scan 3", third.problem)
        assertSame(third, once.last)
        assertSame(third, once.ensure())
        assertEquals(3, scans)
    }
}
