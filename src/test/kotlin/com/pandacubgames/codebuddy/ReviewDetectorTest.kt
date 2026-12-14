// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewDetectorTest {
    @Test
    fun `ghpr file means review`() {
        assertTrue(ReviewDetector.isReviewOpen(listOf("ghpr")))
    }

    @Test
    fun `gitlabmr file means review`() {
        assertTrue(ReviewDetector.isReviewOpen(listOf("gitlabmr")))
    }

    @Test
    fun `ordinary files mean no review`() {
        assertFalse(ReviewDetector.isReviewOpen(listOf("file", "file", "mock")))
    }

    @Test
    fun `nothing selected means no review`() {
        assertFalse(ReviewDetector.isReviewOpen(emptyList()))
    }

    @Test
    fun `review file in one split is enough`() {
        assertTrue(ReviewDetector.isReviewOpen(listOf("file", "ghpr")))
    }
}
