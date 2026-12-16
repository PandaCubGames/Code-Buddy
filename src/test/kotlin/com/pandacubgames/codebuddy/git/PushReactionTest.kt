// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy.git

import git4idea.push.GitPushRepoResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private val SENT_TYPES =
    setOf(
        GitPushRepoResult.Type.SUCCESS,
        GitPushRepoResult.Type.NEW_BRANCH,
        GitPushRepoResult.Type.FORCED,
    )

class PushReactionTest {
    @Test
    fun `sent result types trigger the pushed reaction`() {
        for (type in SENT_TYPES) {
            assertTrue("$type should count as sent", pushSent(type))
        }
    }

    @Test
    fun `every other result type does not`() {
        for (type in GitPushRepoResult.Type.entries - SENT_TYPES) {
            assertFalse("$type should not count as sent", pushSent(type))
        }
    }
}
