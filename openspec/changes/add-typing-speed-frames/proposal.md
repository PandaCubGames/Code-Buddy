## Why

Today every keystroke plays the same two tap frames, whether the user is pecking slowly or typing fast. Issue #4 asks the buddy to react to typing speed: skins can ship extra frames for faster typing, so the character visibly speeds up with the user.

## What Changes

- Measure the user's typing speed in words per minute (WPM), per project window, from the keystrokes the plugin already listens to.
- A skin may ship optional speed steps. Each step is a pair of frames that alternate like `tap1`/`tap2`, named `<N>_wpm_1.svg` and `<N>_wpm_2.svg` (for example `10_wpm_1.svg` and `10_wpm_2.svg`). This replaces the single `10_wpm.svg` file named in the issue, as the owner decided.
- While the buddy is tapping, it uses the speed step with the highest `N` that the current speed has reached and alternates its two frames. Example: at 12 WPM a skin with steps 10 and 15 plays step 10; at 15 WPM or more it plays step 15.
- A step with only one of its two files shows that one frame on every keystroke. Below the lowest step, and in skins with no speed steps at all, the buddy keeps alternating `tap1` and `tap2` exactly as today.
- Speed frames are not part of the frames every skin must ship. This change ships code only: no new artwork, and the two existing skins (Panda Cub, Pandracula) keep working as they do now.
- Docs (README skin table, CONTRIBUTING, and the custom characters guide and AI prompt if the custom skins change has landed) explain how a skin adds speed steps.

## Capabilities

### New Capabilities
- `typing-speed-animation`: measuring typing speed and choosing a skin's optional speed frames while the buddy taps.

### Modified Capabilities
<!-- None: openspec/specs/ has no main specs yet. -->

## Impact

- Code: `BuddyOverlay.kt` (which frame to show while tapping), `Listeners.kt` (`TypingListener` reports keystrokes), a new pure-Kotlin file for the speed meter and speed-step lookup, `BuddySkin.kt` (find a skin's speed steps).
- IntelliJ Platform APIs: only public ones already in use (`AnActionListener.beforeEditorTyping`, `afterActionPerformed`, `IconLoader`, `Class.getResource`) plus `javax.swing.Timer`. No new dependency, no IDE-specific API, so it keeps working in Rider, IntelliJ IDEA and the other IDEs from 2024.3 on.
- Resources: none. No artwork is added in this change.
- Custom skins: if the `load-custom-skins-from-folder` change (PR #9) has landed first, folder skins get speed steps the same way, and `docs/custom-skins.md` with its AI prompt is updated in the same branch, as `AGENTS.md` requires on that branch.
- Tests: new unit tests only. No existing test changes; `ALL_FRAMES` and the "every skin ships every frame" test stay as they are.
- No settings, network calls or saved-data migration.
