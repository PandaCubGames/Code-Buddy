// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertTrue
import org.junit.Test

class BuddyReactionTest {
    @Test
    fun `each reaction has at least two frames`() {
        for (reaction in BuddyReaction.entries) {
            assertTrue("$reaction has ${reaction.frames.size} frame(s)", reaction.frames.size >= 2)
        }
    }

    @Test
    fun `reaction frames are distinct from each other, from mood frames and from tap frames`() {
        val reactionFrames = BuddyReaction.entries.flatMap { it.frames }
        assertTrue("duplicate reaction frames", reactionFrames.size == reactionFrames.toSet().size)
        val others = BuddyMood.entries.map { it.frame } + listOf(TAP_FRAME_1, TAP_FRAME_2)
        for (frame in reactionFrames) {
            assertTrue("$frame clashes with a mood or tap frame", frame !in others)
        }
    }
}
