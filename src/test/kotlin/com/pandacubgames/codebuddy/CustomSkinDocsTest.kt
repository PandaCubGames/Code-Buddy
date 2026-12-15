// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files
import java.nio.file.Path

/** Keeps the custom skins guide in step with the code; the test working directory is the project root. */
class CustomSkinDocsTest {
    private fun read(path: String): String = Files.readString(Path.of(path))

    @Test
    fun `custom skins guide names every frame file`() {
        val guide = read("docs/custom-skins.md")
        for (frame in ALL_FRAMES) {
            assertTrue("docs/custom-skins.md does not mention $frame.svg", guide.contains("$frame.svg"))
        }
    }

    @Test
    fun `custom skins guide asks for the 128 viewBox`() {
        assertTrue(read("docs/custom-skins.md").contains("""viewBox="0 0 128 128""""))
    }

    @Test
    fun `readme links the custom skins guide`() {
        assertTrue(read("README.md").contains("docs/custom-skins.md"))
    }
}
