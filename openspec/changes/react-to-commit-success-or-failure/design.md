## Context

This change is stacked on `react-to-commits-and-pushes` (issue #3). That change adds:
- `BuddyReaction`, a timed one-off animation separate from `BuddyMood`, played by `ReactionPlayer` and chosen by `chooseFrame` (reaction > tap > mood);
- `CommitReactionFactory : CheckinHandlerFactory`, registered in `META-INF/codebuddy-vcs.xml` behind an optional dependency on `com.intellij.modules.vcs`, which creates a `CommitReactionHandler(onSuccess)` whose `checkinSuccessful()` plays the Committed reaction.

Its design already names `checkinFailed` as the hook for this issue. This change only adds the failure side.

### Public API check (done for this proposal)

Checked against the `243` branch of `JetBrains/intellij-community`, which matches the plugin's `sinceBuild`.

| What | API | Public? |
|---|---|---|
| Commit failed | `CheckinHandler.checkinFailed(List<VcsException>)` in `platform/vcs-api` (`com.intellij.openapi.vcs.checkin`). Same handler and extension point (`com.intellij.checkinHandlerFactory`) that #3 uses for success. | Yes. Documented, not `@ApiStatus.Internal` or experimental. |
| Commit succeeded | `CheckinHandler.checkinSuccessful()`, already used by #3. | Yes. |
| IDE before-commit checks failed (code analysis, tests, TODO check) | Only `CommitWorkflowListener.beforeCommitChecksEnded` in `platform/vcs-impl`, reachable only from an `AbstractCommitWorkflow` instance the platform does not hand to plugins. | No public way. Out of scope. |

How the platform calls the handler (from `vcs-impl`, read only to confirm behavior, not used by the plugin):
- After the VCS commit runs, `CheckinHandlersNotifier` calls `checkinSuccessful()` on success, and `checkinFailed(committer.commitErrors)` on failure **and on cancel** (`onCancel()` forwards to `onFailure()`).
- `LocalChangesCommitter` counts a commit as a success only when `commitErrors` is empty. The Git plugin's `GitCheckinEnvironment` adds every `VcsException` from `git commit` to that list, which is where a rejecting `pre-commit` or `commit-msg` hook ends up.
- When the IDE's own before-commit checks fail, the commit never runs and the committer is never created, so neither `checkinSuccessful()` nor `checkinFailed()` is called.

The check passes: the failure case the issue names (a hook stops the commit) is reachable through the same public handler, with no new dependency, and works in IntelliJ IDEA, Rider and the other IDEs that bundle VCS support.

## Goals / Non-Goals

**Goals:**
- A different animation for a failed IDE commit than for a successful one.
- No change to #3's behavior, descriptor, dependencies or tests.

**Non-Goals:**
- Reacting when the IDE's own before-commit checks stop a commit (no public API, see above).
- Terminal or external-client commits.
- Failed pushes. #3 ignores them, and the issue only asks about commits.
- Showing the error text. The IDE already shows it.

## Decisions

### 1. One new reaction value
Add `COMMIT_FAILED(listOf("commitfail1", "commitfail2"), "commit failed")` to `BuddyReaction`. `ALL_FRAMES` already includes every reaction frame (#3), so `every skin ships every frame` covers the new frames without being edited.
- *Alternative:* reuse the Committed frames with a tint. Rejected: skins are plain SVG frames, and a separate pose reads better at the buddy's small size.

### 2. A cancelled commit counts as a failed one
The platform reports both outcomes through `checkinFailed`: a failure with the committer's errors, a cancel with an empty list (`onCancel()` forwards to `onFailure()`, see the Context). The owner decided (PR #12, 2026-12-16) that a cancelled commit plays the same Commit failed animation as a failed one: either way the commit the user set out to make did not happen. So `checkinFailed` always calls `onFailure`, whatever the error list holds, and no function to tell the outcomes apart is needed.
- *Alternative (the earlier plan):* a pure `commitOutcome(errors)` splitting `FAILED` from `CANCELLED`, playing nothing on a cancel. Dropped by the owner's decision; it also leaned on the undocumented detail that a cancel reports an empty error list.
- A multi-repository commit where one repository fails is reported as a failure as a whole, so it plays Commit failed.

### 3. Extend the handler without breaking #3
Change `CommitReactionHandler(onSuccess: () -> Unit)` to `CommitReactionHandler(onSuccess: () -> Unit, onFailure: () -> Unit = {})` and override `checkinFailed(exception)`. #3's tests call the one-argument constructor and assert that a failed check-in does not trigger the Committed reaction; both still hold. `CommitReactionFactory` passes `onFailure = { panel.project.react(BuddyReaction.COMMIT_FAILED) }`.
- No change to `codebuddy-vcs.xml` or `plugin.xml` dependencies.

### 4. Same timing and priority as other reactions
Commit failed uses `ReactionPlayer`'s default play time and frame step, and replaces any playing reaction, as #3 specifies. A failed "Commit and Push" never pushes (the Git plugin skips the push when there are errors), so no Pushed reaction follows it.

### 5. Artwork
Each skin gets `commitfail1.svg` and `commitfail2.svg`, drawn for this project from the skin's idle frame (GPL-3.0-or-later like the code, so no `ATTRIBUTION.md` entry). Suggested pose: the character drops what it holds or shakes its head with a small cross. This is a suggestion; the owner decides the look.

## Risks / Trade-offs

- [A future platform version stops calling `checkinFailed` on cancel] → a cancelled commit then plays nothing, while failures keep working; acceptable. `./gradlew verifyPlugin` runs against IntelliJ IDEA and Rider 2024.3.
- [Users expect a reaction when a code-analysis check stops the commit] → out of scope in the proposal; the owner accepted this (see Decisions by the owner).
- [`checkinFailed` is not guaranteed to run on the UI thread] → it goes through #3's `project.react`, which uses `invokeLater`.
- [#3's design changes before it merges] → this branch is rebased on the updated `feat/3`; the only touch points are `BuddyReaction`, `CommitReactionHandler` and `CommitReactionFactory`.

## Migration Plan

None. No settings, no existing behavior change. Rolling back means removing the new enum value, the `onFailure` wiring and the two frames.

## Decisions by the owner

- Settled (2026-12-15): a commit stopped by the IDE's own before-commit checks (code analysis, tests) does not play Commit failed and stays out of scope. The owner is fine with that, since the platform has no public API for it.
- Settled (2026-12-15): a commit stopped by a failing Git `pre-commit` hook counts as a normal failed commit and plays Commit failed, as planned. No further confirmation needed.
- Settled (2026-12-16, review of PR #12): a cancelled commit plays the same Commit failed animation as a failed commit, instead of nothing (Decision 2).

## Open Questions

- Look and length of the failure animation: two frames for the same play time as the other reactions is assumed.
- No existing test needs to change for this plan, including the tests #3 adds.
