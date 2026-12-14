## Context

Moods today come from `BuddyMoodService`, which tracks run processes and debug sessions per project and picks the most urgent one in its `mood` getter. Listeners are registered in `plugin.xml` under `<projectListeners>` and call mutators on the service. Frames live in `src/main/resources/buddy/<skin>/<frame>.svg`, and `BuddySkinTest` checks that every skin ships every frame in `ALL_FRAMES`, which is derived from `BuddyMood.entries`.

Code review in the IDE happens in two bundled plugins:

| | GitHub plugin | GitLab plugin |
|---|---|---|
| Plugin id | `org.jetbrains.plugins.github` | `org.jetbrains.plugins.gitlab` |
| Review tool window id | `Pull Requests` | `Merge Requests` |
| Virtual file system protocol of review tabs (diff, timeline) | `ghpr` | `gitlabmr` |

These values come from the plugins' own `plugin.xml` / module XML and Kotlin sources in IntelliJ Community (current `master`; the GitLab values and the `ghpr` protocol were also checked on the `243` branch). They are not documented API. Neither plugin exposes a public listener or extension point for "a review is open", and their review classes are `internal`.

## Goals / Non-Goals

**Goals:**
- Show a focused `reviewing` frame while a pull request or merge request is being looked at inside the IDE.
- Use only public IntelliJ Platform APIs, never classes from the GitHub or GitLab plugins.
- Keep working, unchanged, in IDEs without those plugins (no errors, other moods as before).
- Keep the decision logic testable without a running IDE.

**Non-Goals:**
- Reviews in a web browser.
- Telling "browsing the PR list" apart from "reading a PR" inside the tool window. Both count as reviewing (see Decision 2).
- Detached diff windows opened outside the editor tabs. They are not editor tabs, so they are not detected; the tool window is usually still visible next to them.
- Any network call to GitHub or GitLab.

## Decisions

1. **Observe the platform, not the plugins.** Implement detection with `ToolWindowManagerListener` and `FileEditorManagerListener`, comparing `ToolWindow.id` and `VirtualFile.fileSystem.protocol` against string constants. Alternative considered: optional `<depends optional="true" config-file="…">` on each plugin and use their classes. Rejected: their review classes are `internal`, so this would mean internal APIs, which `AGENTS.md` forbids, and it would add nothing the string ids don't already give.

2. **Two signals, either is enough.** A review is open when the `Pull Requests` or `Merge Requests` tool window is visible, or when any selected editor tab (`FileEditorManager.selectedFiles`, which covers split editors) has protocol `ghpr` or `gitlabmr`. The tool window is what the issue asked to watch. The editor tab signal keeps the reaction on when the user hides the tool window to read a PR diff full screen.

3. **No `<depends>` on the review plugins, not even optional.** The issue asks to treat them as optional dependencies. With Decision 1 the plugin needs no class from them, so it does not declare them at all: when they are missing, the ids simply never appear. This is the strongest form of "optional": nothing to load, nothing to fail, nothing for the plugin verifier to flag in Rider or IDEs without GitLab.

4. **Pure detector, thin listeners.** Put the rule in `ReviewDetector.isReviewOpen(visibleToolWindowIds: Collection<String>, selectedFileProtocols: Collection<String>): Boolean` (an `object` with the four constants). The listeners only gather the current state from the IDE and pass it in. This makes every spec scenario about detection a plain unit test.

5. **Recompute, don't count.** On every relevant event the listener reads the current state (`ToolWindowManager.getToolWindow(id)?.isVisible` for the two ids, and the protocols of `FileEditorManager.selectedFiles`) and calls `BuddyMoodService.reviewChanged(open)`. This avoids drift from missed or duplicated events. Events used: `toolWindowShown(ToolWindow)`, `stateChanged(ToolWindowManager, ToolWindowManagerEventType)`, `toolWindowsRegistered(...)` (for the state at project open; it may run off the UI thread, so it hops with `invokeLater`), `selectionChanged(FileEditorManagerEvent)` and `fileClosed(...)`. Deprecated overloads are not overridden, because warnings fail the build.

6. **Priority `PAUSED > DEBUGGING > REVIEWING > RUNNING > IDLE`.** Debugging is active, short-lived work and should win. A run process is often a long-lived dev server in the background; if it outranked review, the reaction would rarely show. Extract the ranking into a pure top-level function `moodFor(paused: Boolean, debugging: Boolean, reviewing: Boolean, running: Boolean): BuddyMood` so the priority can be tested without a `Project`; `BuddyMoodService.mood` calls it.

7. **Artwork.** `reviewing.svg` for each skin is the skin's own `idle.svg` with round glasses drawn over the eyes, same 128×128 canvas, made for this project, with the SPDX header. Derived from the project's own GPL artwork, so `ATTRIBUTION.md` needs no new row.

## Risks / Trade-offs

- [JetBrains renames a tool window id or protocol] → The reaction stops for that plugin, silently and safely. Mitigation: the four strings live only in `ReviewDetector`, a manual check in the tasks covers 2024.3 and the newest IDE, and a rename is a one-line fix.
- [The tool window is visible but the user is not really reviewing, for example it stays docked open] → The buddy shows glasses more often than strictly needed. Accepted, as the issue asked to watch the tool windows; see Open Questions.
- [Another plugin registers a tool window with the same id] → Very unlikely for these names; accepted.
- [`ToolWindowManagerListener` lives in an `ex` package] → It is a public interface used by many plugins; the methods used here are not marked internal or experimental. `verifyPlugin` will confirm.

## Migration Plan

None. New mood, no settings change, no stored data.

## Open Questions

- Should a merely visible Pull Requests / Merge Requests tool window count as reviewing, or only an open PR/MR tab (diff or timeline)? This design counts both, as the issue says to watch the tool windows. Dropping the tool window signal is a small change to `ReviewDetector` and its tests.
- Is `REVIEWING` above `RUNNING` the right ranking for the owner's workflow (Decision 6)?
- Changing an existing test is not needed: `BuddySkinTest` already covers the new frame through `ALL_FRAMES`.
