// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PickSpeedStepTest {
    private val ten = SpeedStep(10, listOf("10_wpm_1", "10_wpm_2"))
    private val fifteen = SpeedStep(15, listOf("15_wpm_1", "15_wpm_2"))
    private val steps = listOf(ten, fifteen)

    @Test
    fun `speed between steps picks the lower step`() {
        assertEquals(ten, pickSpeedStep(12, steps))
    }

    @Test
    fun `speed on a step picks that step`() {
        assertEquals(fifteen, pickSpeedStep(15, steps))
    }

    @Test
    fun `speed above every step picks the highest step`() {
        assertEquals(fifteen, pickSpeedStep(40, steps))
    }

    @Test
    fun `speed below every step picks none`() {
        assertNull(pickSpeedStep(9, steps))
    }

    @Test
    fun `no steps pick none`() {
        assertNull(pickSpeedStep(100, emptyList()))
    }
}
