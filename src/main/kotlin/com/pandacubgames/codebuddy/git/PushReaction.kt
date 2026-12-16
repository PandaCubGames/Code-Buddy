// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy.git

import com.pandacubgames.codebuddy.BuddyReaction
import com.pandacubgames.codebuddy.react
import git4idea.push.GitPushListener
import git4idea.push.GitPushRepoResult
import git4idea.repo.GitRepository

/** True when a push result of [type] sent at least one ref to the remote. */
fun pushSent(type: GitPushRepoResult.Type): Boolean =
    type == GitPushRepoResult.Type.SUCCESS ||
        type == GitPushRepoResult.Type.NEW_BRANCH ||
        type == GitPushRepoResult.Type.FORCED

/**
 * Plays the Pushed reaction when an IDE Git push sends something. Registered in
 * `codebuddy-git.xml`, loaded only when the Git plugin is enabled. App-level, so it maps
 * each repository to its project; a multi-repository push starts the same reaction per
 * repository and [com.pandacubgames.codebuddy.ReactionPlayer] ignores the repeats.
 */
class PushReactionListener : GitPushListener {
    override fun onCompleted(
        repository: GitRepository,
        pushResult: GitPushRepoResult,
    ) {
        if (pushSent(pushResult.type)) repository.project.react(BuddyReaction.PUSHED)
    }
}
