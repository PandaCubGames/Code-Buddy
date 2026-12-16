## 1. Reaction model

- [x] 1.1 Add `BuddyReaction` (`COMMITTED` with frames `commit1`, `commit2`; `PUSHED` with frames `push1`, `push2`) and include every reaction frame in `ALL_FRAMES`. New tests in `BuddyReactionTest`: `each reaction has at least two frames`, `reaction frames are distinct from each other, from mood frames and from tap frames`.
- [x] 1.2 Add `commit1.svg`, `commit2.svg`, `push1.svg`, `push2.svg` to every skin folder (`panda`, `pandracula`), drawn for this project with the SPDX header comment. The existing `every skin ships every frame` test now covers them and must pass unchanged.

## 2. Frame choice and timing

- [x] 2.1 Add the pure `chooseFrame(mood, tapping, tapToggle, reaction, reactionFrameIndex)` function (reaction > tap > mood). New tests in `FrameChoiceTest`: `reaction overrides mood and typing`, `tap frames show when no reaction plays`, `mood frame shows when neither plays`.
- [x] 2.2 Add `ReactionPlayer` with an injected clock: `start`, `current`, `frameIndex`. New tests in `ReactionPlayerTest` with a fake clock: `reaction ends after its play time`, `frames advance over time`, `new reaction replaces a playing one and the old one does not resume`, `starting the same reaction while it plays does not restart it`.
- [x] 2.3 Use `chooseFrame` and `ReactionPlayer` in `BuddyOverlay`, add `react(reaction)` and a Swing `Timer` that ticks only while a reaction plays, drop reactions while the buddy is hidden, and include the reaction in the tooltip. New test in `ReactionPlayerTest` or a new `OverlayReactionTest` that does not need a window: `reaction requested while hidden is dropped and does not play when shown`. Check that existing tap and mood behavior is unchanged by running the existing tests.

## 3. Commit detection (optional VCS dependency)

- [ ] 3.1 Add `CommitReactionHandler(onSuccess)` and `CommitReactionFactory` in package `com.pandacubgames.codebuddy.vcs`, register the factory in `META-INF/codebuddy-vcs.xml`, and add `<depends optional="true" config-file="codebuddy-vcs.xml">com.intellij.modules.vcs</depends>` to `plugin.xml`. New tests in `CommitReactionHandlerTest`: `successful check-in triggers the committed reaction`, `failed check-in does not trigger it`, `a handler that never checks in does not trigger it`.

## 4. Push detection (optional Git dependency)

- [ ] 4.1 Add `bundledPlugin("Git4Idea")` to the `intellijPlatform` dependencies in `build.gradle.kts`.
- [ ] 4.2 Add `pushSent(type)` and `PushReactionListener : GitPushListener` in package `com.pandacubgames.codebuddy.git`, register the listener under `<applicationListeners>` in `META-INF/codebuddy-git.xml`, and add `<depends optional="true" config-file="codebuddy-git.xml">Git4Idea</depends>` to `plugin.xml`. New tests in `PushReactionTest`: `sent result types trigger the pushed reaction` (`SUCCESS`, `NEW_BRANCH`, `FORCED`), `every other result type does not` (loop over all remaining `GitPushRepoResult.Type` values).

## 5. Descriptor checks

- [ ] 5.1 New tests in `PluginDescriptorTest` that read `META-INF/plugin.xml`, `codebuddy-vcs.xml` and `codebuddy-git.xml` from the classpath: `only the platform module is a required dependency`, `vcs and git are optional with their own config files`, `commit handler is registered only in the vcs config file`, `push listener is registered only in the git config file`.

## 6. Docs and checks

- [ ] 6.1 Update the plugin description in `plugin.xml` to mention commits and pushes, and add an entry under `[Unreleased]` → `Added` in `CHANGELOG.md`. Do not change the project version.
- [ ] 6.2 Run `./gradlew ktlintCheck`, `./gradlew buildPlugin`, `./gradlew test` and `./gradlew verifyPlugin`, then record a manual check in a sandbox IDE (`./gradlew runIde`): commit from the commit tool window plays Committed, Commit and Push plays Committed then Pushed, a push with nothing to send plays nothing, and a terminal commit plays nothing.
