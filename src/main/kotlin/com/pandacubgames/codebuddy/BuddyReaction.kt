// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

/**
 * A short, timed animation played once over whatever the buddy is doing, unlike a
 * [BuddyMood], which reflects a lasting state. [frames] are SVG file names (without
 * extension) inside each skin folder, shown in turn while the reaction plays.
 *
 * To add a reaction: add a value here, add its frames to every skin folder,
 * and call [BuddyOverlay.react] from a listener.
 */
enum class BuddyReaction(
    val frames: List<String>,
    val label: String,
) {
    COMMITTED(listOf("commit1", "commit2"), "committed"),
    PUSHED(listOf("push1", "push2"), "pushed"),
}
