## Why

Code Buddy reacts to typing, running and debugging, but not to code review, which is a big part of a developer's day. When the user reviews a pull request (GitHub) or merge request (GitLab) inside the IDE, the buddy should look focused too, for example the panda putting on glasses. Tracked in issue #6.

## What Changes

- Add a new `REVIEWING` mood with a `reviewing` frame (the buddy wearing glasses) in every skin (`panda`, `pandracula`).
- Detect that a review is open in the IDE: a selected editor tab is a pull request or merge request file (its diff or its timeline) opened by the GitHub or GitLab plugin. A visible Pull Requests or Merge Requests tool window alone does not count; only an open pull request or merge request does.
- Feed that state into `BuddyMoodService`, with a fixed priority against the existing moods.
- Detection uses only public IntelliJ Platform APIs and plain string identifiers. The GitHub and GitLab plugins are never on the classpath, so the plugin keeps working in every IDE whether those plugins are installed, disabled or missing.
- Out of scope: reviews done in a web browser, and any network call to GitHub or GitLab.

## Capabilities

### New Capabilities
- `code-review-reaction`: when the buddy enters and leaves the reviewing mood, and how that mood ranks against the other moods.

### Modified Capabilities
<!-- None. There are no existing specs yet (openspec/specs/ is empty). -->

## Public API check (IntelliJ Platform)

Result: **feasible with public platform APIs, with one caveat.**

- Neither the GitHub plugin (`org.jetbrains.plugins.github`) nor the GitLab plugin (`org.jetbrains.plugins.gitlab`) offers a public, stable listener or extension point that says "a review is open". Their extension points cover AI summaries, title generators and gist collection only. Their review classes (for example `GHPRVirtualFileSystem`, `GHPRToolWindowFactory`) are `internal` Kotlin classes, so the plugin must not reference them.
- What the plugin can observe with public platform APIs: `FileEditorManagerListener` (project topic) with `selectionChanged(FileEditorManagerEvent)` and `fileClosed`, plus `FileEditorManager.selectedFiles` and `VirtualFile.fileSystem.protocol`, tell whether a selected editor tab is a pull request or merge request file.
- The caveat: the identifiers this relies on are declared by the bundled plugins, not promised as API. In the IntelliJ Community sources the GitHub review files use the file system protocol `ghpr` and the GitLab ones use `gitlabmr`, both in the current sources and in the 2024.3 (`243`) branch. If JetBrains renames one, the reaction silently stops firing for that plugin; nothing breaks or throws. The two protocols are kept in one place so a rename is a one-line fix.

## Impact

- Code: `BuddyMood.kt` (new value), `BuddyMoodService.kt` (review state and priority), new `ReviewListeners.kt` and `ReviewDetector.kt`, `plugin.xml` (one project listener).
- Assets: new `reviewing.svg` in `src/main/resources/buddy/panda/` and `src/main/resources/buddy/pandracula/`, original artwork made for this project.
- Tests: new tests for the detector and the mood priority. The existing `every skin ships every frame` test covers the new frame without being changed.
- Dependencies: none added. No `<depends>` on the GitHub or GitLab plugins.
