## Context

Code Buddy draws a character over the IDE window. Today its frame comes from two sources in `BuddyOverlay.updateIcon()`: the `BuddyMood` derived by `BuddyMoodService` from long-lived state (processes, debug sessions, pauses), and a short "tapping" override set by `TypingListener` and cleared by a Swing `Timer`. A commit or a push is neither: it is a one-off event with no lasting state, so it fits the tap pattern better than the mood pattern.

The project rules require public IntelliJ Platform APIs only, a single required dependency on `com.intellij.modules.platform`, and anything IDE-specific behind an optional dependency. Issue #5 (react to commit success or failure) will extend this change, so the event shape has to leave room for more reactions.

### Public API check (done for this proposal)

Checked against the `243` branch of `JetBrains/intellij-community`, which matches the plugin's `sinceBuild`.

| Event | API | Where it lives | Public? |
|---|---|---|---|
| Commit succeeded / failed | `com.intellij.openapi.vcs.checkin.CheckinHandlerFactory` (EP `com.intellij.checkinHandlerFactory`), `CheckinHandler.checkinSuccessful()` and `checkinFailed(List<VcsException>)` | `platform/vcs-api`; the EP is declared in `VcsExtensionPoints.xml`, included by `intellij.platform.vcs.impl.xml`, which declares the module alias `com.intellij.modules.vcs` | Yes. Long-standing, documented, not `@ApiStatus.Internal` |
| Push completed | `git4idea.push.GitPushListener` with `onCompleted(GitRepository, GitPushRepoResult)` and app-level `TOPIC`; `GitPushRepoResult.getType()` | Bundled Git plugin, id `Git4Idea` | Yes. The interface and the two-argument `onCompleted` are public; only the three-argument overload with push options is `@ApiStatus.Experimental`, and this change does not use it |

`com.intellij.modules.vcs` is not provided by `com.intellij.modules.platform` itself (`PlatformLangPlugin.xml` declares only `platform`, `lang`, `xdebugger` and `externalSystem`), so it is treated as optional like `Git4Idea`. IntelliJ IDEA and Rider both bundle VCS support and the Git plugin.

## Goals / Non-Goals

**Goals:**
- One animation for a successful IDE commit and a different one for a successful IDE push.
- No new required dependency; the plugin still loads and works without VCS or Git support.
- A reaction model that issue #5 can extend with more VCS reactions (for example a failed commit) without changing existing reactions.

**Non-Goals:**
- Commits or pushes from a terminal, an external Git client, or a Git hook.
- Push flows of other VCSs (Mercurial, Perforce and so on).
- Reacting to failures. `checkinFailed` exists and is noted for #5, but this change does not use it.
- A setting to turn the reactions off. Hiding the buddy already silences them.

## Decisions

### 1. Reactions are a new enum, not new moods
Add `enum class BuddyReaction(val frames: List<String>, val label: String)` with `COMMITTED(listOf("commit1", "commit2"))` and `PUSHED(listOf("push1", "push2"))`. Moods describe a lasting state and are derived by priority; a reaction is a timed event, so mixing them would force `BuddyMoodService` to track timers.
- *Alternative:* new `BuddyMood` values with a timer in `BuddyMoodService`. Rejected because the mood priority (`when` in `mood`) would have to know about time, and #5 would grow it further.
- `ALL_FRAMES` in `BuddySkin.kt` becomes moods + tap frames + every `BuddyReaction` frame, so the existing `every skin ships every frame` test covers the new frames without being edited.
- #5 adds values (for example `COMMIT_FAILED`) to this enum, and its own trigger in the same commit handler.

### 2. A pure frame chooser and a pure reaction clock
Move the frame decision into a small pure function, `chooseFrame(mood, tapping, tapToggle, reaction, reactionFrameIndex)`, and the reaction timing into a `ReactionPlayer` class that takes a clock (`() -> Long`) and exposes `start(reaction)`, `current(now)` and `frameIndex(now)`. `BuddyOverlay` keeps one Swing `Timer` that ticks only while a reaction plays (frame step ~250 ms, total ~2 s) and calls `updateIcon()`.
- This keeps the UI code thin and makes every rule in the spec testable without an IDE window, as `AGENTS.md` §7 requires.
- Priority: reaction > tap > mood. A new `start` replaces the playing reaction (so "Commit and Push" shows the push).
- *Alternative:* an animated GIF/APNG per reaction. Rejected: skins are SVG frames and `IconLoader` scaling is already in place.

### 3. Events reach the overlay through a project service
`BuddyOverlay.react(reaction: BuddyReaction)` is the single entry point. Listeners call a helper `project.react(reaction)` that does `invokeLater` to the UI thread, checks `project.isDisposed`, and drops the event when the label is not attached (buddy hidden), matching `tap()`.

### 4. Commit detection: `CheckinHandlerFactory` in `codebuddy-vcs.xml`
`CommitReactionFactory : CheckinHandlerFactory` returns a `CommitReactionHandler(onSuccess: () -> Unit)` whose `checkinSuccessful()` calls `onSuccess`. The factory wires `onSuccess` to `panel.project.react(COMMITTED)`. Taking a lambda keeps the handler unit-testable. Registered as
`<checkinHandlerFactory implementation="com.pandacubgames.codebuddy.vcs.CommitReactionFactory"/>` in `META-INF/codebuddy-vcs.xml`, loaded by `<depends optional="true" config-file="codebuddy-vcs.xml">com.intellij.modules.vcs</depends>`.
- *Alternative:* listening to VCS log refreshes for new commits. Rejected: it also fires for terminal commits, which the issue puts out of scope, and needs internal log APIs.

### 5. Push detection: `GitPushListener` in `codebuddy-git.xml`
`PushReactionListener : GitPushListener` is registered in `<applicationListeners>` of `META-INF/codebuddy-git.xml`, loaded by `<depends optional="true" config-file="codebuddy-git.xml">Git4Idea</depends>`. It is app-level, so it maps `repository.project` to the buddy and ignores disposed projects. A pure `pushSent(type: GitPushRepoResult.Type): Boolean` returns true only for `SUCCESS`, `NEW_BRANCH` and `FORCED`.
- A multi-repository push calls `onCompleted` once per repository. `ReactionPlayer.start` ignores a start of the same reaction that is still playing, so the animation does not stutter.
- Kotlin code that touches `git4idea.*` lives in its own package (`com.pandacubgames.codebuddy.git`) and is only referenced from `codebuddy-git.xml`, so no class from the core plugin loads Git classes.
- `build.gradle.kts` adds `bundledPlugin("Git4Idea")` inside `intellijPlatform { }` for compiling and testing; it does not make the dependency required at runtime.

### 6. Artwork
Each skin gets `commit1.svg`, `commit2.svg`, `push1.svg`, `push2.svg`, drawn for this project from the skin's existing idle frame (GPL-3.0-or-later like the code, so no `ATTRIBUTION.md` entry). Suggested poses: Committed, the character stamps or ticks a box; Pushed, it throws something upward or a rocket launches. These are suggestions; the owner decides the look.

## Risks / Trade-offs

- [`checkinSuccessful` thread is not guaranteed to be the UI thread] → always go through `invokeLater` before touching Swing.
- [Commit flows that bypass `CheckinHandler`, such as cherry-pick, rebase or merge from the Git menu, will not react] → acceptable; the issue asks for commits the user makes, and the spec says "commit flow".
- [`GitPushListener` is not called for pushes started by other plugins' own Git calls] → acceptable; out of scope like terminal pushes.
- [`Git4Idea` or `com.intellij.modules.vcs` APIs change in a later IDE] → `./gradlew verifyPlugin` already runs against IntelliJ IDEA and Rider 2024.3; the implementation must run it.
- [The buddy now shows frames for a short time even when nothing else changed] → reactions are short (~2 s) and stop immediately when the buddy is hidden.

## Migration Plan

None. No settings change and no existing behavior changes. Rolling back means removing the two optional `<depends>` entries.

## Open Questions

- Look and length of the animations: two frames each for about two seconds is assumed. Does the owner want more frames, a different length, or specific poses?
- Should a push that only sends tags (result `NEW_BRANCH` for a tag ref) also play the Pushed reaction? Assumed yes, since something was sent.
- No existing test needs to change for this plan.
