// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

/**
 * What the buddy is currently doing. [frame] is the SVG file name (without extension) inside
 * each skin folder under `resources/buddy/`. Typing is not a mood: it briefly overrides the mood with the tap frames.
 *
 * To add a reaction: add a value here, add `<frame>.svg` to every skin folder,
 * and make [BuddyMoodService.mood] return it.
 */
enum class BuddyMood(
    val frame: String,
    val label: String,
) {
    IDLE("idle", "idle"),
    RUNNING("running", "app running"),
    DEBUGGING("debugging", "debugging"),
    REVIEWING("reviewing", "reviewing code"),
    PAUSED("paused", "paused on a breakpoint"),
}

const val TAP_FRAME_1 = "tap1"
const val TAP_FRAME_2 = "tap2"

/** The most urgent mood that applies: paused, debugging, reviewing, running, else idle. */
fun moodFor(
    paused: Boolean,
    debugging: Boolean,
    reviewing: Boolean,
    running: Boolean,
): BuddyMood =
    when {
        paused -> BuddyMood.PAUSED
        debugging -> BuddyMood.DEBUGGING
        reviewing -> BuddyMood.REVIEWING
        running -> BuddyMood.RUNNING
        else -> BuddyMood.IDLE
    }
