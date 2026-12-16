// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Test

class BuddySkinSpeedTest {
    private fun existsAmong(vararg names: String): (String) -> Boolean {
        val paths = names.map { "/buddy/panda/$it" }.toSet()
        return { it in paths }
    }

    @Test
    fun `complete pairs become steps in ascending order`() {
        val steps =
            BuddySkin.PANDA.speedSteps(
                existsAmong("10_wpm_1.svg", "10_wpm_2.svg", "15_wpm_1.svg", "15_wpm_2.svg"),
            )
        assertEquals(
            listOf(
                SpeedStep(10, listOf("10_wpm_1", "10_wpm_2")),
                SpeedStep(15, listOf("15_wpm_1", "15_wpm_2")),
            ),
            steps,
        )
    }

    @Test
    fun `a single frame still makes a step`() {
        assertEquals(
            listOf(SpeedStep(20, listOf("20_wpm_2"))),
            BuddySkin.PANDA.speedSteps(existsAmong("20_wpm_2.svg")),
        )
    }

    @Test
    fun `names outside the scheme make no steps`() {
        assertEquals(
            emptyList<SpeedStep>(),
            BuddySkin.PANDA.speedSteps(existsAmong("10_wpm.svg", "0_wpm_1.svg", "fast_wpm_1.svg")),
        )
    }

    @Test
    fun `no files make no steps`() {
        assertEquals(emptyList<SpeedStep>(), BuddySkin.PANDA.speedSteps { false })
    }
}
