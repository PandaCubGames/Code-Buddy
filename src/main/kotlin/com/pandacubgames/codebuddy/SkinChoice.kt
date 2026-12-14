// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import java.nio.file.Files
import java.nio.file.Path

/** Prefix of every custom skin id, so a folder can never shadow a built-in [BuddySkin.id]. */
const val CUSTOM_ID_PREFIX = "custom:"

/** Where one frame is loaded from right now. */
sealed interface FrameSource {
    /** A plugin resource, e.g. `/buddy/panda/idle.svg`. */
    data class Resource(
        val path: String,
    ) : FrameSource

    /** A file in the user's custom skins folder. */
    data class File(
        val path: Path,
    ) : FrameSource
}

/** A selectable skin: one of the built-in [BuddySkin]s, or a subfolder of the custom skins folder. */
sealed interface SkinChoice {
    val id: String
    val displayName: String

    /** Where to load [frame] from right now. */
    fun frameSource(frame: String): FrameSource

    data class BuiltIn(
        val skin: BuddySkin,
    ) : SkinChoice {
        override val id: String get() = skin.id
        override val displayName: String get() = skin.displayName

        override fun frameSource(frame: String): FrameSource = FrameSource.Resource(skin.framePath(frame))
    }

    data class Custom(
        val folderName: String,
        val dir: Path,
    ) : SkinChoice {
        override val id: String get() = CUSTOM_ID_PREFIX + folderName
        override val displayName: String get() = folderName

        override fun frameSource(frame: String): FrameSource {
            val file = dir.resolve("$frame.svg")
            return if (Files.isRegularFile(file)) {
                FrameSource.File(file)
            } else {
                BuiltIn(BuddySkin.DEFAULT).frameSource(frame)
            }
        }
    }
}

object SkinChoices {
    /** Every selectable skin: the built-in ones in enum order, then [custom] in scan order. */
    fun all(custom: List<SkinChoice.Custom>): List<SkinChoice> = BuddySkin.entries.map(SkinChoice::BuiltIn) + custom

    /** The skin saved as [id]: a built-in match first, then a custom one, else the default. */
    fun resolve(
        id: String?,
        custom: List<SkinChoice.Custom>,
    ): SkinChoice {
        val builtIn = BuddySkin.entries.firstOrNull { it.id == id }
        if (builtIn != null) return SkinChoice.BuiltIn(builtIn)
        return custom.firstOrNull { it.id == id } ?: SkinChoice.BuiltIn(BuddySkin.DEFAULT)
    }
}
