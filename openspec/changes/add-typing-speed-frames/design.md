## Context

`TypingListener` (application listener on `AnActionListener`) calls `BuddyOverlay.tap()` for each typed character (`beforeEditorTyping`) and for backspace, delete, enter, tab and paste (`afterActionPerformed`). `BuddyOverlay` flips `tapToggle` and shows `tap1`/`tap2` for `TAP_HOLD_MS` (1500 ms) after the last keystroke, then returns to the mood frame. Frames are loaded with `IconLoader.getIcon(skin.framePath(frame))` and cached per frame name. `ALL_FRAMES` lists the frames every skin must ship, and `BuddySkinTest` checks them.

Issue #4: measure words per minute; a skin may ship speed frames; play the frame for the highest speed the user has reached; skins without them keep `tap1`/`tap2`.

Owner decisions (Dec 15, 2026): ship code only, with no new artwork; each speed step has two frames that alternate, like `tap1`/`tap2`; keep the 10-second window.

## Public API check (JetBrains feasibility)

Everything needed is public IntelliJ Platform or JDK API available in every IDE that depends on `com.intellij.modules.platform`:

- Keystrokes: `com.intellij.openapi.actionSystem.ex.AnActionListener` (`beforeEditorTyping`, `afterActionPerformed`), already registered in `plugin.xml`.
- Clock and timers: `System.currentTimeMillis()`, `javax.swing.Timer` (already used for the tap hold).
- Frames: `Class.getResource` / `IconLoader.getIcon` on bundled resources, already used.

No internal API, no optional dependency and no new extension point. Result: feasible with public APIs only.

## Goals / Non-Goals

**Goals:**
- A testable WPM measure that needs no IDE.
- Optional per-skin speed steps found automatically from their file names.
- Zero change in behavior for skins without speed frames.

**Non-Goals:**
- Adding speed artwork to Panda Cub or Pandracula. The owner chose code only; artwork can come in a later change.
- A setting to turn speed frames off, or a WPM readout in the tooltip.
- Net WPM with error correction, or accuracy tracking.

## Decisions

1. **WPM definition: keystrokes / 5 per minute, over a sliding window.** The standard "gross WPM" treats 5 keystrokes as one word. Window: the last 10 seconds (`SPEED_WINDOW_MS = 10_000`). `wpm = keystrokesInWindow / 5 × (60_000 / SPEED_WINDOW_MS)`, so 10 s of window means `wpm = keystrokesInWindow × 1.2`. A fixed divisor (not "time since first keystroke") keeps the number stable and avoids a spike on the first keys; speed ramps up over the first 10 s of typing, which reads naturally. *Alternative considered:* exponential moving average of inter-key intervals; rejected as harder to test and explain.
2. **What counts as a keystroke:** every typed character and backspace, delete, enter and tab. Paste does **not** count toward speed (it still taps), because one paste can insert hundreds of characters with one key press. `TypingListener` already distinguishes these, so it passes a `countsForSpeed` flag.
3. **Where the meter lives:** a pure class `TypingSpeedMeter(clock: () -> Long = System::currentTimeMillis)` in `TypingSpeed.kt`, with `record()`, `wordsPerMinute(): Int` and `reset()`, owned by `BuddyOverlay` (one per project window, like the tap state). It keeps timestamps in an `ArrayDeque<Long>`, dropping those older than the window on each call. Only touched on the UI thread (as `BuddyOverlay` is), so no locking.
4. **Two alternating frames per speed step.** A step at `N` WPM is the pair `<N>_wpm_1.svg` and `<N>_wpm_2.svg`. The `_1`/`_2` suffix mirrors `tap1`/`tap2`, so skin authors see the same pattern. The issue's single-file name `<N>_wpm.svg` is not recognised; one naming scheme keeps the docs and the AI prompt simple.
5. **Fallback when a pair is incomplete:**
   - both files present: the step alternates `_1` and `_2` on each keystroke, driven by the existing `tapToggle`;
   - only one of the two present: the step still counts, and that one frame is shown on every keystroke (no alternation), so an author can start with one drawing;
   - neither present: there is no step at that `N`;
   - no step at or below the current speed, or no steps at all: `tap1`/`tap2` alternate as today.
6. **Finding a skin's speed steps:** resources in a plugin jar cannot be listed reliably, so the skin probes `<n>_wpm_1` and `<n>_wpm_2` for `n` in `1..MAX_SPEED_WPM` (`MAX_SPEED_WPM = 300`, above the typing world record) with a resource lookup, once per skin, and caches the result. Model: `data class SpeedStep(val wpm: Int, val frames: List<String>)`, where `frames` holds the one or two frame names that exist, `_1` first. Implemented as `fun speedSteps(exists: (String) -> Boolean): List<SpeedStep>` on `BuddySkin` (ascending by `wpm`) plus a lazily cached `val speedSteps` that uses `BuddySkin::class.java.getResource`. *Alternative considered:* a per-skin list in the `BuddySkin` enum; rejected because the issue wants frames picked up by file name, and a skin author should only need to drop files in the folder.
7. **Picking the frame:** pure function `pickSpeedStep(wpm: Int, steps: List<SpeedStep>): SpeedStep?` returns the step with the largest `wpm <= wpm`, or `null`. Pure function `chooseFrame(tapping: Boolean, tapToggle: Boolean, mood: BuddyMood, step: SpeedStep?): String` in `BuddyOverlay.kt`: not tapping gives the mood frame; tapping with a step gives `step.frames[0]` when `tapToggle` is true and `step.frames.getOrElse(1) { step.frames[0] }` otherwise; tapping without a step gives `tap1`/`tap2` as today.
8. **Overlay behavior:** `BuddyOverlay.updateIcon()` calls `chooseFrame(tapping, tapToggle, mood, pickSpeedStep(meter.wordsPerMinute(), options.skin.speedSteps))`. When tapping stops (the hold timer fires) the mood frame returns as today. The meter is reset in `detach()` (skin change, hide). Speed frames go through the existing icon cache, so each is loaded once.
9. **`ALL_FRAMES` unchanged.** Speed frames are optional, so they are not added to `ALL_FRAMES`, and `BuddySkinTest` keeps passing untouched.
10. **Custom skins (PR #9).** `load-custom-skins-from-folder` adds folder skins and, on its branch, an `AGENTS.md` rule that any change to frame names or how frames animate updates the AI prompt in `docs/custom-skins.md` in the same branch. If that change has landed when this one is implemented, folder skins detect speed steps from the same file names, and the guide and prompt describe the optional pairs. If it has not landed, nothing is needed here, and PR #9 picks up the new names when it rebases. Task 4.2 covers both cases.

## Risks / Trade-offs

- [600 resource probes per skin on first use] → done once per skin and cached; jar resource lookup is an in-memory index, so this is a few milliseconds. Probe lazily the first time the buddy taps, not at startup.
- [The issue's `10_wpm.svg` example no longer matches] → the owner chose two alternating frames, so the name changes to a pair; the README and guide show the new names.
- [Docs say "every skin ships every frame"] → wording needs "every required frame", with speed frames as optional extras. That sentence is in `AGENTS.md` and mirrored in `README.md`/`CONTRIBUTING.md`; the tasks update all three together, as `AGENTS.md` requires.

## Open Questions

None. The owner settled all three on Dec 15, 2026:

1. Artwork: code only, no new speed art for Panda Cub or Pandracula in this change (Non-Goals).
2. Frames per step: two that alternate, like `tap1`/`tap2` (Decisions 4 and 5).
3. Window: 10 seconds is right (Decision 1).
