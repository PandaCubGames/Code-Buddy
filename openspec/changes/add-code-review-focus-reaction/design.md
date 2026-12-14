## Context

Moods today come from `BuddyMoodService`, which tracks run processes and debug sessions per project and picks the most urgent one in its `mood` getter. Listeners are registered in `plugin.xml` under `<projectListeners>` and call mutators on the service. Frames live in `src/main/resources/buddy/<skin>/<frame>.svg`, and `BuddySkinTest` checks that every skin ships every frame in `ALL_FRAMES`, which is derived from `BuddyMood.entries`.

Code review in the IDE happens in two bundled plugins:

| | GitHub plugin | GitLab plugin |
|---|---|---|
| Plugin id | `org.jetbrains.plugins.github` | `org.jetbrains.plugins.gitlab` |
| Review tool window id | `Pull Requests` | `Merge Requests` |
| Virtual file system protocol of review tabs (diff, timeline) | `ghpr` | `gitlabmr` |

These values come from the plugins' own `plugin.xml` / module XML and Kotlin sources in IntelliJ Community (current `master`; both protocols were also checked on the `243` branch). Only the protocols are used; the tool window ids are listed for context. They are not documented API. Neither plugin exposes a public listener or extension point for "a review is open", and their review classes are `internal`.

## Goals / Non-Goals

**Goals:**
- Show a focused `reviewing` frame while a pull request or merge request is being looked at inside the IDE.
- Use only public IntelliJ Platform APIs, never classes from the GitHub or GitLab plugins.
- Keep working, unchanged, in IDEs without those plugins (no errors, other moods as before).
- Keep the decision logic testable without a running IDE.

**Non-Goals:**
- Reviews in a web browser.
- Counting a visible Pull Requests or Merge Requests tool window as a review. The owner chose: only an open pull request or merge request counts (see Decision 2).
- Detached diff windows opened outside the editor tabs. They are not editor tabs, so they are not detected.
- Any network call to GitHub or GitLab.

## Decisions

1. **Observe the platform, not the plugins.** Implement detection with `FileEditorManagerListener`, comparing `VirtualFile.fileSystem.protocol` against string constants. Alternative considered: optional `<depends optional="true" config-file="…">` on each plugin and use their classes. Rejected: their review classes are `internal`, so this would mean internal APIs, which `AGENTS.md` forbids, and it would add nothing the string ids don't already give.

2. **Only an open review tab counts (owner's decision on PR #7).** A review is open when any selected editor tab (`FileEditorManager.selectedFiles`, which covers split editors) has protocol `ghpr` or `gitlabmr`, which is the case for a pull request's or merge request's diff and timeline tabs. A visible `Pull Requests` or `Merge Requests` tool window alone does not count, because it may only show the list of pull requests. So the plugin registers no tool window listener at all.

3. **No `<depends>` on the review plugins, not even optional.** The issue asks to treat them as optional dependencies. With Decision 1 the plugin needs no class from them, so it does not declare them at all: when they are missing, the ids simply never appear. This is the strongest form of "optional": nothing to load, nothing to fail, nothing for the plugin verifier to flag in Rider or IDEs without GitLab.

4. **Pure detector, thin listener.** Put the rule in `ReviewDetector.isReviewOpen(selectedFileProtocols: Collection<String>): Boolean` (an `object` with the two protocol constants). The listener only gathers the current state from the IDE and passes it in. This makes every spec scenario about detection a plain unit test.

5. **Recompute, don't count.** On every relevant event the listener reads the protocols of `FileEditorManager.selectedFiles` and calls `BuddyMoodService.reviewChanged(open)`. This avoids drift from missed or duplicated events. Events used: `selectionChanged(FileEditorManagerEvent)`, `fileOpened(...)` and `fileClosed(...)`, each hopping to the UI thread with `invokeLater`. Editor tabs that the IDE restores when a project opens should fire the same events; the manual check in the tasks confirms it. Deprecated overloads are not overridden, because warnings fail the build.

6. **Priority `PAUSED > DEBUGGING > REVIEWING > RUNNING > IDLE` (confirmed by the owner on PR #7).** Debugging is active, short-lived work and should win. A run process is often a long-lived dev server in the background; if it outranked review, the reaction would rarely show. Extract the ranking into a pure top-level function `moodFor(paused: Boolean, debugging: Boolean, reviewing: Boolean, running: Boolean): BuddyMood` so the priority can be tested without a `Project`; `BuddyMoodService.mood` calls it.

7. **Artwork.** `reviewing.svg` for each skin is the skin's own `idle.svg` with round glasses drawn over the eyes, same 128×128 canvas, made for this project, with the SPDX header. Derived from the project's own GPL artwork, so `ATTRIBUTION.md` needs no new row.

## Risks / Trade-offs

- [JetBrains renames a protocol] → The reaction stops for that plugin, silently and safely. Mitigation: the two strings live only in `ReviewDetector`, a manual check in the tasks covers 2024.3 and the newest IDE, and a rename is a one-line fix.
- [The user reads a pull request only inside the tool window, without opening its diff or timeline tab] → No glasses. Accepted: the owner chose an open pull request tab as the signal.
- [Another plugin registers a file system with the same protocol] → Very unlikely for these names; accepted.

## Migration Plan

None. New mood, no settings change, no stored data.

## Open Questions

None. The owner answered both on PR #7: only an open pull request or merge request tab counts, and `REVIEWING` ranks above `RUNNING`. No existing test needs to change: `BuddySkinTest` already covers the new frame through `ALL_FRAMES`.
