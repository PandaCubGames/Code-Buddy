// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path

class SkinChoiceTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun customFolder(name: String): Path = tmp.newFolder(name).toPath()

    @Test
    fun `built-in choice uses the resource path`() {
        val choice = SkinChoice.BuiltIn(BuddySkin.PANDA)
        assertEquals("panda", choice.id)
        assertEquals("Panda Cub", choice.displayName)
        assertEquals(FrameSource.Resource("/buddy/panda/idle.svg"), choice.frameSource("idle"))
    }

    @Test
    fun `custom id is the prefix plus the folder name`() {
        val skin = SkinChoice.Custom("robot", customFolder("robot"))
        assertEquals("custom:robot", skin.id)
        assertEquals("robot", skin.displayName)
    }

    @Test
    fun `custom frame source is the file in its folder`() {
        val dir = customFolder("robot")
        Files.writeString(dir.resolve("idle.svg"), """<svg xmlns="http://www.w3.org/2000/svg"/>""")
        assertEquals(
            FrameSource.File(dir.resolve("idle.svg")),
            SkinChoice.Custom("robot", dir).frameSource("idle"),
        )
    }

    @Test
    fun `missing custom frame falls back to the default skin frame`() {
        val dir = customFolder("robot")
        assertEquals(
            FrameSource.Resource(BuddySkin.DEFAULT.framePath("idle")),
            SkinChoice.Custom("robot", dir).frameSource("idle"),
        )
    }

    @Test
    fun `list has built-in skins first then custom skins`() {
        val custom =
            listOf(
                SkinChoice.Custom("cat", customFolder("cat")),
                SkinChoice.Custom("robot", customFolder("robot")),
            )
        assertEquals(BuddySkin.entries.map { SkinChoice.BuiltIn(it) } + custom, SkinChoices.all(custom))
    }

    @Test
    fun `resolve finds a built-in id`() {
        assertEquals(SkinChoice.BuiltIn(BuddySkin.PANDRACULA), SkinChoices.resolve("pandracula", emptyList()))
    }

    @Test
    fun `resolve finds a custom id from the scan`() {
        val robot = SkinChoice.Custom("robot", customFolder("robot"))
        assertEquals(robot, SkinChoices.resolve("custom:robot", listOf(robot)))
    }

    @Test
    fun `resolve falls back to the default for an unknown or removed id`() {
        val fallback = SkinChoice.BuiltIn(BuddySkin.DEFAULT)
        assertEquals(fallback, SkinChoices.resolve(null, emptyList()))
        assertEquals(fallback, SkinChoices.resolve("nope", emptyList()))
        assertEquals(fallback, SkinChoices.resolve("custom:gone", emptyList()))
    }

    @Test
    fun `a custom folder named like a built-in skin does not shadow it`() {
        val panda = SkinChoice.Custom("panda", customFolder("panda"))
        assertEquals("custom:panda", panda.id)
        assertEquals(SkinChoice.BuiltIn(BuddySkin.PANDA), SkinChoices.resolve("panda", listOf(panda)))
        assertTrue(SkinChoices.all(listOf(panda)).contains(panda))
    }
}
