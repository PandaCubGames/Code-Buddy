## Why

With issue #3, the buddy celebrates a commit made from the IDE. When a commit fails, for example because a Git pre-commit hook rejects it, the buddy stays still, so the two outcomes look the same until the user reads the error. Issue #5 asks for one animation when an IDE commit succeeds and a different one when it fails.

## What Changes

- **Depends on `react-to-commits-and-pushes` (issue #3).** This change is stacked on that change's branch and reuses its reaction model (`BuddyReaction`, `ReactionPlayer`, `chooseFrame`, `BuddyOverlay.react`) and its commit handler (`CommitReactionFactory`, `CommitReactionHandler`).
- **Success:** a successful IDE commit keeps playing #3's Committed reaction. Nothing changes there.
- **Failure:** add a new **Commit failed** reaction with its own animation. It plays when a commit started from the IDE's commit flow reports at least one error, for example when a Git `pre-commit` or `commit-msg` hook stops it, or Git refuses the commit.
- A commit that is cancelled plays the same **Commit failed** reaction (owner decision on PR #12, 2026-12-16): either way the commit the user set out to make did not happen, and the IDE reports both through the same callback.
- Every skin ships the new frames `commitfail1` and `commitfail2`, drawn for this project.
- Out of scope:
  - commits made from a terminal or another Git client, as in #3;
  - the IDE's own before-commit checks (code analysis, tests, TODO check and similar) stopping a commit. The platform tells plugins nothing public when those checks fail, because the commit never starts. The owner accepted leaving this out (see the design);
  - failed pushes.

## Capabilities

### New Capabilities
<!-- None. -->

### Modified Capabilities
- `vcs-reactions` (added by #3, not yet archived): adds the requirement for a reaction to a failed IDE commit. Existing requirements are unchanged.

## Impact

- **Code:** one new `BuddyReaction` value, `COMMIT_FAILED`. `CommitReactionHandler` gains an `onFailure` callback with a default that does nothing, so #3's constructor calls and tests keep working unchanged. `CommitReactionFactory` wires `onFailure` to the new reaction. A cancelled check-in plays the same reaction as a failed one, so nothing tells them apart.
- **Plugin descriptor:** no change. The commit handler is already registered in `codebuddy-vcs.xml` behind the optional `com.intellij.modules.vcs` dependency.
- **Build:** no change. No new dependency.
- **Assets:** two new SVG frames in every skin folder under `src/main/resources/buddy/`.
- **Docs:** `CHANGELOG.md` (Unreleased) and the plugin description in `plugin.xml`.
- **Compatibility:** same as #3. Works from 2024.3 in IntelliJ IDEA, Rider and the other IDEs that bundle VCS support.
