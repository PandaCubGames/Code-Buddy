// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 PandaCubGames

package com.pandacubgames.codebuddy

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.service
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileEditor.FileEditorManagerEvent
import com.intellij.openapi.fileEditor.FileEditorManagerListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile

/** Recomputes the review state from the selected editor tabs; must run on the UI thread. */
internal fun refreshReview(project: Project) {
    if (project.isDisposed) return
    val protocols = FileEditorManager.getInstance(project).selectedFiles.map { it.fileSystem.protocol }
    project.service<BuddyMoodService>().reviewChanged(ReviewDetector.isReviewOpen(protocols))
}

/**
 * Watches the editor tabs for pull request and merge request files. Every event triggers a
 * full recompute on the UI thread, after the editor state has settled, so missed or
 * duplicated events cannot make the state drift.
 */
class ReviewEditorListener(
    private val project: Project,
) : FileEditorManagerListener {
    override fun selectionChanged(event: FileEditorManagerEvent) = refresh()

    override fun fileOpened(
        source: FileEditorManager,
        file: VirtualFile,
    ) = refresh()

    override fun fileClosed(
        source: FileEditorManager,
        file: VirtualFile,
    ) = refresh()

    private fun refresh() {
        ApplicationManager.getApplication().invokeLater({ refreshReview(project) }, project.disposed)
    }
}
