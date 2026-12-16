// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

/**
 * A set of frames for the buddy. The frames live in `resources/buddy/<id>/` and every skin
 * must provide all of [ALL_FRAMES].
 *
 * To add a skin: add a value here and a folder with the same frame names.
 */
enum class BuddySkin(
    val id: String,
    val displayName: String,
) {
    PANDA("panda", "Panda Cub"),
    PANDRACULA("pandracula", "Pandracula"),
    ;

    fun framePath(frame: String): String = "/buddy/$id/$frame.svg"

    companion object {
        val DEFAULT = PANDA

        fun byId(id: String?): BuddySkin = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/** Every frame name a skin has to ship. */
val ALL_FRAMES: List<String> =
    BuddyMood.entries.map { it.frame } +
        listOf(TAP_FRAME_1, TAP_FRAME_2) +
        BuddyReaction.entries.flatMap { it.frames }
