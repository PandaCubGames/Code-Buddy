// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Test

class ChooseFrameTest {
    private val pair = SpeedStep(10, listOf("10_wpm_1", "10_wpm_2"))
    private val single = SpeedStep(20, listOf("20_wpm_2"))

    @Test
    fun `not tapping shows the mood frame even with a step`() {
        assertEquals("running", chooseFrame(tapping = false, tapToggle = true, mood = BuddyMood.RUNNING, step = pair))
    }

    @Test
    fun `tapping with a two-frame step alternates its frames`() {
        assertEquals("10_wpm_1", chooseFrame(tapping = true, tapToggle = true, mood = BuddyMood.IDLE, step = pair))
        assertEquals("10_wpm_2", chooseFrame(tapping = true, tapToggle = false, mood = BuddyMood.IDLE, step = pair))
    }

    @Test
    fun `tapping with a one-frame step shows that frame on both beats`() {
        assertEquals("20_wpm_2", chooseFrame(tapping = true, tapToggle = true, mood = BuddyMood.IDLE, step = single))
        assertEquals("20_wpm_2", chooseFrame(tapping = true, tapToggle = false, mood = BuddyMood.IDLE, step = single))
    }

    @Test
    fun `tapping without a step alternates the tap frames`() {
        assertEquals(TAP_FRAME_1, chooseFrame(tapping = true, tapToggle = true, mood = BuddyMood.IDLE, step = null))
        assertEquals(TAP_FRAME_2, chooseFrame(tapping = true, tapToggle = false, mood = BuddyMood.IDLE, step = null))
    }
}
