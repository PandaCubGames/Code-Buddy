## Context

`TypingListener` (application listener on `AnActionListener`) calls `BuddyOverlay.tap()` for each typed character (`beforeEditorTyping`) and for backspace, delete, enter, tab and paste (`afterActionPerformed`). `BuddyOverlay` flips `tapToggle` and shows `tap1`/`tap2` for `TAP_HOLD_MS` (1500 ms) after the last keystroke, then returns to the mood frame. Frames are loaded with `IconLoader.getIcon(skin.framePath(frame))` and cached per frame name. `ALL_FRAMES` lists the frames every skin must ship, and `BuddySkinTest` checks them.

Issue #4: measure words per minute; a skin may ship `N_wpm.svg` frames; play the frame with the highest `N` the current speed has reached; skins without them keep `tap1`/`tap2`.

## Public API check (JetBrains feasibility)

Everything needed is public IntelliJ Platform or JDK API available in every IDE that depends on `com.intellij.modules.platform`:

- Keystrokes: `com.intellij.openapi.actionSystem.ex.AnActionListener` (`beforeEditorTyping`, `afterActionPerformed`), already registered in `plugin.xml`.
- Clock and timers: `System.nanoTime()`, `javax.swing.Timer` (already used for the tap hold).
- Frames: `Class.getResource` / `IconLoader.getIcon` on bundled resources, already used.

No internal API, no optional dependency and no new extension point. Result: feasible with public APIs only.

## Goals / Non-Goals

**Goals:**
- A testable WPM measure that needs no IDE.
- Optional per-skin speed frames found automatically from their file names.
- Zero change in behavior for skins without speed frames.

**Non-Goals:**
- Adding speed artwork to the existing skins (separate change; see Open Questions).
- A setting to turn speed frames off, or a WPM readout in the tooltip.
- Net WPM with error correction, or accuracy tracking.

## Decisions

1. **WPM definition: keystrokes / 5 per minute, over a sliding window.** The standard "gross WPM" treats 5 keystrokes as one word. Window: the last 10 seconds (`SPEED_WINDOW_MS = 10_000`). `wpm = keystrokesInWindow / 5 × (60_000 / SPEED_WINDOW_MS)`, so 10 s of window means `wpm = keystrokesInWindow × 1.2`. A fixed divisor (not "time since first keystroke") keeps the number stable and avoids a spike on the first keys; speed ramps up over the first 10 s of typing, which reads naturally. *Alternative considered:* exponential moving average of inter-key intervals; rejected as harder to test and explain.
2. **What counts as a keystroke:** every typed character and backspace, delete, enter and tab. Paste does **not** count toward speed (it still taps), because one paste can insert hundreds of characters with one key press, and it is one key press anyway. `TypingListener` already distinguishes these, so it passes a `countsForSpeed` flag.
3. **Where the meter lives:** a pure class `TypingSpeedMeter(clock: () -> Long = System::currentTimeMillis)` in `TypingSpeed.kt`, with `record()` and `wordsPerMinute(): Int`, owned by `BuddyOverlay` (one per project window, like the tap state). It keeps timestamps in an `ArrayDeque<Long>`, dropping those older than the window on each call. Only touched on the UI thread (as `BuddyOverlay` is), so no locking.
4. **Finding a skin's speed frames:** resources in a plugin jar cannot be listed reliably, so the skin probes candidate names `"${n}_wpm"` for `n` in `1..MAX_SPEED_WPM` (`MAX_SPEED_WPM = 300`, above the typing world record) with a resource lookup, once per skin, and caches the sorted list of thresholds. Implemented as `fun speedThresholds(lookup: (String) -> Boolean): List<Int>` on `BuddySkin` (the lookup checks `framePath(name)` exists) plus a cached `val speedThresholds` that uses `BuddySkin::class.java.getResource`. *Alternative considered:* a per-skin list in the `BuddySkin` enum; rejected because the issue wants frames picked up by file name, and a skin author should only need to drop files in the folder.
5. **Picking the frame:** pure function `pickSpeedFrame(wpm: Int, thresholds: List<Int>): String?` returns `"${t}_wpm"` for the largest `t <= wpm`, or `null` if none (or the list is empty). File names that are not exactly `<positive integer>_wpm.svg` are ignored.
6. **Overlay behavior:** in `BuddyOverlay.updateIcon()`, when `tapping`, first ask `pickSpeedFrame(meter.wordsPerMinute(), options.skin.speedThresholds)`; if non-null, show that frame, else keep the `tap1`/`tap2` alternation. When tapping stops (the hold timer fires) the mood frame returns as today. The meter is reset in `detach()` (skin change, hide). Speed frames go through the existing icon cache, so each is loaded once.
7. **`ALL_FRAMES` unchanged.** Speed frames are optional, so they are not added to `ALL_FRAMES`, and `BuddySkinTest` keeps passing untouched.

## Risks / Trade-offs

- [300 resource probes per skin on first use] → done once per skin and cached; jar resource lookup is an in-memory index, so this is a few milliseconds. Probe lazily the first time the buddy taps, not at startup.
- [A single speed frame looks static while typing fast] → by design of the issue (one frame per speed). If Otavio wants motion, a follow-up can alternate `N_wpm_1`/`N_wpm_2`; see Open Questions.
- [Docs say "every skin ships every frame"] → wording needs "every required frame", with speed frames as optional extras. That sentence is in `AGENTS.md` and mirrored in `README.md`/`CONTRIBUTING.md`; the tasks update all three together, as `AGENTS.md` requires.

## Open Questions

1. Should this change also draw speed frames for Panda Cub and/or Pandracula (and at which WPM steps), or ship the code only and add artwork later?
2. One static frame per speed step, or should each step alternate two frames (for example `15_wpm_1`/`15_wpm_2`) like `tap1`/`tap2`?
3. Is a 10-second window right for how quickly the buddy should react to speeding up or slowing down?
