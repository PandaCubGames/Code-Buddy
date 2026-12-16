// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Test

class TypingSpeedMeterTest {
    private var now = 0L

    private val meter = TypingSpeedMeter(clock = { now })

    @Test
    fun `50 keystrokes inside 10 seconds give 60 wpm`() {
        repeat(50) {
            meter.record()
            now += 100
        }
        assertEquals(60, meter.wordsPerMinute())
    }

    @Test
    fun `no keystrokes give 0 wpm`() {
        assertEquals(0, meter.wordsPerMinute())
    }

    @Test
    fun `keystrokes older than 10 seconds give 0 wpm`() {
        repeat(50) { meter.record() }
        now = 15_000
        assertEquals(0, meter.wordsPerMinute())
    }

    @Test
    fun `reset gives 0 wpm`() {
        repeat(50) { meter.record() }
        meter.reset()
        assertEquals(0, meter.wordsPerMinute())
    }
}
