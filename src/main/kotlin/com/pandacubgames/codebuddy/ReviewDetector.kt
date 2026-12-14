// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

/**
 * Decides whether a code review is open, from the file system protocols of the selected
 * editor tabs. The protocols come from the bundled GitHub and GitLab plugins' review tabs;
 * no class of those plugins is used, so both stay truly optional.
 */
object ReviewDetector {
    /** Protocol of a GitHub pull request tab (diff, timeline). */
    const val GITHUB_PROTOCOL = "ghpr"

    /** Protocol of a GitLab merge request tab. */
    const val GITLAB_PROTOCOL = "gitlabmr"

    fun isReviewOpen(selectedFileProtocols: Collection<String>): Boolean =
        selectedFileProtocols.any { it == GITHUB_PROTOCOL || it == GITLAB_PROTOCOL }
}
