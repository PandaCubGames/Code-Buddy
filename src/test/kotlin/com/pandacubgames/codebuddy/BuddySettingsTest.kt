// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertTrue
import org.junit.Test

class BuddySettingsTest {
    @Test
    fun `custom skins folder is empty by default`() {
        assertTrue(BuddySettings.Options().customSkinsFolder.isNullOrEmpty())
    }
}
