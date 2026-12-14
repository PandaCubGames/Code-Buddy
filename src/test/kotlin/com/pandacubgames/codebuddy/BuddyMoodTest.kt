// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Test

class BuddyMoodTest {
    @Test
    fun `reviewing mood uses the reviewing frame`() {
        assertEquals("reviewing", BuddyMood.REVIEWING.frame)
    }

    @Test
    fun `review with an app running is reviewing`() {
        assertEquals(BuddyMood.REVIEWING, moodFor(paused = false, debugging = false, reviewing = true, running = true))
    }

    @Test
    fun `review while debugging is debugging`() {
        assertEquals(BuddyMood.DEBUGGING, moodFor(paused = false, debugging = true, reviewing = true, running = false))
    }

    @Test
    fun `review while paused is paused`() {
        assertEquals(BuddyMood.PAUSED, moodFor(paused = true, debugging = true, reviewing = true, running = false))
    }

    @Test
    fun `review alone is reviewing`() {
        assertEquals(BuddyMood.REVIEWING, moodFor(paused = false, debugging = false, reviewing = true, running = false))
    }

    @Test
    fun `nothing happening is idle`() {
        assertEquals(BuddyMood.IDLE, moodFor(paused = false, debugging = false, reviewing = false, running = false))
    }

    @Test
    fun `paused beats debugging`() {
        assertEquals(BuddyMood.PAUSED, moodFor(paused = true, debugging = true, reviewing = false, running = true))
    }

    @Test
    fun `debugging beats running`() {
        assertEquals(BuddyMood.DEBUGGING, moodFor(paused = false, debugging = true, reviewing = false, running = true))
    }
}
