// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class BuddySkinTest {
    @Test
    fun `every skin ships every frame`() {
        for (skin in BuddySkin.entries) {
            for (frame in ALL_FRAMES) {
                val path = skin.framePath(frame)
                assertNotNull("missing $path", BuddySkinTest::class.java.getResource(path))
            }
        }
    }

    @Test
    fun `unknown skin id falls back to the default`() {
        assertEquals(BuddySkin.PANDRACULA, BuddySkin.byId("pandracula"))
        assertEquals(BuddySkin.DEFAULT, BuddySkin.byId("no-such-skin"))
        assertEquals(BuddySkin.DEFAULT, BuddySkin.byId(null))
    }
}
