// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

/** How far back keystrokes count toward the typing speed. */
const val SPEED_WINDOW_MS = 10_000L

/**
 * Measures gross words per minute (5 keystrokes = 1 word) over a sliding window.
 * The clock is injected so the math is unit-tested; only used on the UI thread.
 */
class TypingSpeedMeter(
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val timestamps = ArrayDeque<Long>()

    /** Counts one keystroke now. */
    fun record() {
        prune()
        timestamps.addLast(clock())
    }

    /** Keystrokes in the window / 5, per minute, rounded down. */
    fun wordsPerMinute(): Int {
        prune()
        return (timestamps.size * 60_000L / (5L * SPEED_WINDOW_MS)).toInt()
    }

    /** Forgets every keystroke, e.g. when the buddy is detached. */
    fun reset() {
        timestamps.clear()
    }

    private fun prune() {
        val cutoff = clock() - SPEED_WINDOW_MS
        while (timestamps.isNotEmpty() && timestamps.first() <= cutoff) {
            timestamps.removeFirst()
        }
    }
}
