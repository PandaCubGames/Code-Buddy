// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Test

class FrameChoiceTest {
    @Test
    fun `reaction overrides mood and typing`() {
        assertEquals(
            "commit1",
            chooseFrame(BuddyMood.RUNNING, tapping = true, tapToggle = true, reaction = BuddyReaction.COMMITTED, reactionFrameIndex = 0),
        )
        assertEquals(
            "push2",
            chooseFrame(BuddyMood.PAUSED, tapping = false, tapToggle = false, reaction = BuddyReaction.PUSHED, reactionFrameIndex = 1),
        )
        assertEquals(
            "commit1",
            chooseFrame(BuddyMood.IDLE, tapping = false, tapToggle = false, reaction = BuddyReaction.COMMITTED, reactionFrameIndex = 2),
        )
    }

    @Test
    fun `tap frames show when no reaction plays`() {
        assertEquals(
            TAP_FRAME_1,
            chooseFrame(BuddyMood.RUNNING, tapping = true, tapToggle = true, reaction = null, reactionFrameIndex = 0),
        )
        assertEquals(
            TAP_FRAME_2,
            chooseFrame(BuddyMood.RUNNING, tapping = true, tapToggle = false, reaction = null, reactionFrameIndex = 0),
        )
    }

    @Test
    fun `mood frame shows when neither plays`() {
        for (mood in BuddyMood.entries) {
            assertEquals(
                mood.frame,
                chooseFrame(mood, tapping = false, tapToggle = false, reaction = null, reactionFrameIndex = 0),
            )
        }
    }
}
