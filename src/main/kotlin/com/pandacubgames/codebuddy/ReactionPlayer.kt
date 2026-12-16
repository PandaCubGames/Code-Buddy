// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

/** How long one reaction frame stays before the next one shows. */
const val REACTION_FRAME_STEP_MS = 250L

/** How long a reaction plays in total. */
const val REACTION_PLAY_TIME_MS = 2000L

/**
 * Times one playing [BuddyReaction]. The clock is injected so every timing rule is a
 * plain unit test. Not thread-safe: the overlay only touches it on the UI thread.
 */
class ReactionPlayer(
    private val clock: () -> Long,
    private val frameStepMs: Long = REACTION_FRAME_STEP_MS,
    private val playTimeMs: Long = REACTION_PLAY_TIME_MS,
) {
    private var playing: BuddyReaction? = null
    private var startedAt = 0L

    /**
     * Starts [reaction] now. A different reaction replaces the playing one and the old
     * one does not resume; starting the one already playing does not restart it.
     */
    fun start(reaction: BuddyReaction) {
        if (current() == reaction) return
        playing = reaction
        startedAt = clock()
    }

    /** The reaction playing right now, or null when none plays or the last one ended. */
    fun current(): BuddyReaction? {
        val reaction = playing ?: return null
        if (clock() - startedAt >= playTimeMs) {
            playing = null
            return null
        }
        return reaction
    }

    /** Which of the playing reaction's frames to show now; 0 when nothing plays. */
    fun frameIndex(): Int {
        if (current() == null) return 0
        return ((clock() - startedAt) / frameStepMs).toInt()
    }

    /** Ends the playing reaction at once, e.g. when the buddy is detached. */
    fun stop() {
        playing = null
    }
}

/**
 * Starts [reaction] on [player] only when the buddy is attached; a hidden buddy drops
 * it, so nothing plays when the buddy is shown again. Returns whether it started.
 */
internal fun startIfAttached(
    attached: Boolean,
    player: ReactionPlayer,
    reaction: BuddyReaction,
): Boolean {
    if (!attached) return false
    player.start(reaction)
    return true
}
