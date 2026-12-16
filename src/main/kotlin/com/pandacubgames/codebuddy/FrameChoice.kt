// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

/**
 * The frame to draw right now: a playing reaction wins, then the typing override,
 * then the mood. Pure, so every priority rule is a plain unit test.
 */
fun chooseFrame(
    mood: BuddyMood,
    tapping: Boolean,
    tapToggle: Boolean,
    reaction: BuddyReaction?,
    reactionFrameIndex: Int,
): String =
    when {
        reaction != null -> reaction.frames[reactionFrameIndex.mod(reaction.frames.size)]
        tapping && tapToggle -> TAP_FRAME_1
        tapping -> TAP_FRAME_2
        else -> mood.frame
    }
