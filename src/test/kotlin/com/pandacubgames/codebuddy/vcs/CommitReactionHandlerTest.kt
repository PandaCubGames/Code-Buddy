// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy.vcs

import com.intellij.openapi.vcs.VcsException
import org.junit.Assert.assertEquals
import org.junit.Test

class CommitReactionHandlerTest {
    private var reactions = 0

    private val handler = CommitReactionHandler { reactions++ }

    @Test
    fun `successful check-in triggers the committed reaction`() {
        handler.checkinSuccessful()
        assertEquals(1, reactions)
    }

    @Test
    fun `failed check-in does not trigger it`() {
        handler.checkinFailed(mutableListOf(VcsException("rejected by hook")))
        assertEquals(0, reactions)
    }

    @Test
    fun `a handler that never checks in does not trigger it`() {
        assertEquals(0, reactions)
    }
}
