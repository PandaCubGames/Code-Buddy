Prerequisite: `react-to-commits-and-pushes` (issue #3) is implemented on the base branch. Do not start these tasks before it is.

## 1. Commit failed reaction

- [ ] 1.1 Add `COMMIT_FAILED` with frames `commitfail1`, `commitfail2` to `BuddyReaction`. New tests in `CommitFailedReactionTest`: `commit failed has at least two frames`, `commit failed frames are distinct from every other reaction, mood and tap frame`.
- [ ] 1.2 Add `commitfail1.svg` and `commitfail2.svg` to every skin folder (`panda`, `pandracula`), drawn for this project with the SPDX header comment. The existing `every skin ships every frame` test now covers them and must pass unchanged.

## 2. Failure detection

- [ ] 2.1 Add the pure `commitOutcome(errors)` function and `CommitOutcome` (`FAILED`, `CANCELLED`) in package `com.pandacubgames.codebuddy.vcs`. New tests in `CommitOutcomeTest`: `a check-in with errors is a failure`, `a check-in with no errors is a cancellation`.
- [ ] 2.2 Add the `onFailure` parameter (default does nothing) to `CommitReactionHandler`, override `checkinFailed` to call it only when `commitOutcome` is `FAILED`, and wire it in `CommitReactionFactory` to `COMMIT_FAILED`. Do not edit `CommitReactionHandlerTest`. New tests in `CommitFailureHandlerTest`: `failed check-in with errors triggers the failure callback`, `cancelled check-in triggers neither callback`, `successful check-in triggers only the success callback`, `a handler that never checks in triggers neither callback`.
- [ ] 2.3 New test in `ReactionPlayerFailureTest` with a fake clock: `commit failed replaces a playing committed reaction and the committed reaction does not resume`. New test next to #3's hidden-buddy test: `commit failed requested while hidden is dropped and does not play when shown`.

## 3. Docs and checks

- [ ] 3.1 Update the plugin description in `plugin.xml` to mention failed commits, and add an entry under `[Unreleased]` → `Added` in `CHANGELOG.md`. Do not change the project version.
- [ ] 3.2 Run `./gradlew ktlintCheck`, `./gradlew buildPlugin`, `./gradlew test` and `./gradlew verifyPlugin`, then record a manual check in a sandbox IDE (`./gradlew runIde`): a commit stopped by a Git `pre-commit` hook that exits with an error plays Commit failed, a normal commit plays Committed, cancelling a running commit plays nothing, a commit stopped by the IDE's code analysis check plays nothing, and a terminal commit plays nothing.
