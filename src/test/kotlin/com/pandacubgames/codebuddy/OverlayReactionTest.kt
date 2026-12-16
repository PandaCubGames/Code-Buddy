// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OverlayReactionTest {
    private var now = 0L

    private val player = ReactionPlayer(clock = { now }, frameStepMs = 250, playTimeMs = 2000)

    @Test
    fun `reaction requested while hidden is dropped and does not play when shown`() {
        assertFalse(startIfAttached(attached = false, player = player, reaction = BuddyReaction.COMMITTED))
        assertNull(player.current())
        now = 100
        assertNull(player.current())
        assertEquals(0, player.frameIndex())
        assertTrue(startIfAttached(attached = true, player = player, reaction = BuddyReaction.PUSHED))
        assertEquals(BuddyReaction.PUSHED, player.current())
    }
}
