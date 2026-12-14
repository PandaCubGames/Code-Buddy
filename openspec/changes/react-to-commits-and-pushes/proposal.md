## Why

The buddy reacts to typing, running and debugging, but stays still at two moments developers care about: finishing a commit and sending work to the remote. Issue #3 asks for a reaction to each, with its own animation, so the buddy celebrates the work as it lands.

## What Changes

- Add two short, one-off reactions, each with its own animation:
  - **Committed:** plays when a commit made from the IDE's commit flow succeeds.
  - **Pushed:** plays when a push made from the IDE's Git push flow sends commits to the remote.
- A reaction plays on top of the current mood and the typing frames for a fixed time, then the buddy returns to what it was showing. A push that follows a commit ("Commit and Push") replaces the commit reaction instead of queueing behind it.
- Commit detection uses the platform VCS API (`com.intellij.modules.vcs`) and push detection uses the bundled Git plugin (`Git4Idea`). Both are **optional dependencies**, each with its own config file, so the plugin still loads in an IDE without them and the existing reactions keep working.
- Every skin ships new frames for both reactions (`commit1`, `commit2`, `push1`, `push2`), drawn for this project.
- Out of scope: commits and pushes made from a terminal or another tool, other VCSs' push flows, and reacting to a failed commit or push (issue #5 builds on this change for commit success and failure).

## Capabilities

### New Capabilities
- `vcs-reactions`: the buddy plays a one-off animation when a commit or a push made from the IDE completes, detected only through optional, public IntelliJ Platform APIs.

### Modified Capabilities
<!-- None: there are no existing specs under openspec/specs/. -->

## Impact

- **Code:** a new transient reaction type next to `BuddyMood` (reactions are events, not states), a frame-selection step in `BuddyOverlay` that lets a reaction override the mood and tap frames, a `CheckinHandlerFactory` for commits and a `GitPushListener` for pushes.
- **Plugin descriptor:** `plugin.xml` gains two optional `<depends>` entries with config files `codebuddy-vcs.xml` and `codebuddy-git.xml`; the required dependency stays `com.intellij.modules.platform` only.
- **Build:** `build.gradle.kts` adds the bundled `Git4Idea` plugin to the compile and test classpath (`bundledPlugin("Git4Idea")`). No third-party library is added.
- **Assets:** four new SVG frames in every skin folder under `src/main/resources/buddy/`.
- **Docs:** `CHANGELOG.md` (Unreleased) and the plugin description in `plugin.xml`.
- **Compatibility:** works from 2024.3 (`sinceBuild` 243) in IntelliJ IDEA, Rider and the other IDEs that bundle VCS and Git support; IDEs without them simply never play these reactions.
