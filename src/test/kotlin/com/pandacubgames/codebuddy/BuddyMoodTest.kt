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
}
