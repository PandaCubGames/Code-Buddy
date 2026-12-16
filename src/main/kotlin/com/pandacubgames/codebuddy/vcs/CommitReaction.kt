// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy.vcs

import com.intellij.openapi.vcs.CheckinProjectPanel
import com.intellij.openapi.vcs.changes.CommitContext
import com.intellij.openapi.vcs.checkin.CheckinHandler
import com.intellij.openapi.vcs.checkin.CheckinHandlerFactory
import com.pandacubgames.codebuddy.BuddyReaction
import com.pandacubgames.codebuddy.react

/**
 * Reports a successful check-in from the IDE commit flow. Takes a lambda so the
 * trigger rule is unit-tested without a project; a cancelled or failed check-in
 * never calls [onSuccess].
 */
class CommitReactionHandler(
    private val onSuccess: () -> Unit,
) : CheckinHandler() {
    override fun checkinSuccessful() {
        onSuccess()
    }
}

/**
 * Creates the commit handler for every commit started in a project. Registered in
 * `codebuddy-vcs.xml`, loaded only when the IDE has VCS support.
 */
class CommitReactionFactory : CheckinHandlerFactory() {
    override fun createHandler(
        panel: CheckinProjectPanel,
        commitContext: CommitContext,
    ): CheckinHandler = CommitReactionHandler { panel.project.react(BuddyReaction.COMMITTED) }
}
