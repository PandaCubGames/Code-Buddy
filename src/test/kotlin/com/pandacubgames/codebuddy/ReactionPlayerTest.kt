// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReactionPlayerTest {
    private var now = 0L

    private val player = ReactionPlayer(clock = { now }, frameStepMs = 250, playTimeMs = 2000)

    @Test
    fun `reaction ends after its play time`() {
        player.start(BuddyReaction.COMMITTED)
        now = 1999
        assertEquals(BuddyReaction.COMMITTED, player.current())
        now = 2000
        assertNull(player.current())
        assertEquals(0, player.frameIndex())
    }

    @Test
    fun `frames advance over time`() {
        player.start(BuddyReaction.COMMITTED)
        assertEquals(0, player.frameIndex())
        now = 250
        assertEquals(1, player.frameIndex())
        now = 510
        assertEquals(2, player.frameIndex())
        now = 760
        assertEquals(3, player.frameIndex())
    }

    @Test
    fun `new reaction replaces a playing one and the old one does not resume`() {
        player.start(BuddyReaction.COMMITTED)
        now = 500
        player.start(BuddyReaction.PUSHED)
        assertEquals(BuddyReaction.PUSHED, player.current())
        assertEquals(0, player.frameIndex())
        now = 2499
        assertEquals(BuddyReaction.PUSHED, player.current())
        now = 2500
        assertNull(player.current())
        now = 2600
        assertNull(player.current())
    }

    @Test
    fun `starting the same reaction while it plays does not restart it`() {
        player.start(BuddyReaction.PUSHED)
        now = 1000
        player.start(BuddyReaction.PUSHED)
        assertEquals(4, player.frameIndex())
        now = 2000
        assertNull(player.current())
    }
}
