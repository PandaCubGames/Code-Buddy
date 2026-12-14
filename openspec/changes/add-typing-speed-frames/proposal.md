## Why

Today every keystroke plays the same two tap frames, whether the user is pecking slowly or typing fast. Issue #4 asks the buddy to react to typing speed: skins can ship extra frames for faster typing, so the character visibly speeds up with the user.

## What Changes

- Measure the user's typing speed in words per minute (WPM), per project window, from the keystrokes the plugin already listens to.
- A skin may ship optional speed frames named `<N>_wpm.svg` (for example `10_wpm.svg`, `15_wpm.svg`) next to its other frames.
- While the buddy is tapping, it shows the speed frame with the highest `N` that the current speed has reached. Example: at 12 WPM a skin with `10_wpm` and `15_wpm` shows `10_wpm`; at 15 WPM or more it shows `15_wpm`.
- Below the lowest speed frame, and in skins with no speed frames at all, the buddy keeps alternating `tap1` and `tap2` exactly as today.
- Speed frames are not part of the frames every skin must ship. The two existing skins (Panda Cub, Pandracula) need no change and keep working as they do now.
- Docs (README skin table, CONTRIBUTING) explain how a skin adds speed frames.

## Capabilities

### New Capabilities
- `typing-speed-animation`: measuring typing speed and choosing a skin's optional speed frame while the buddy taps.

### Modified Capabilities
<!-- None: openspec/specs/ has no main specs yet. -->

## Impact

- Code: `BuddyOverlay.kt` (which frame to show while tapping), `Listeners.kt` (`TypingListener` reports keystrokes), new pure-Kotlin files for the speed meter and the speed-frame lookup, `BuddySkin.kt` (find a skin's speed frames).
- IntelliJ Platform APIs: only public ones already in use (`AnActionListener.beforeEditorTyping`, `afterActionPerformed`, `IconLoader`, `Class.getResource`) plus `javax.swing.Timer`. No new dependency, no IDE-specific API, so it keeps working in Rider, IntelliJ IDEA and the other IDEs from 2024.3 on.
- Resources: none required. Skins may add `<N>_wpm.svg` files later.
- Tests: new unit tests only. No existing test changes; `ALL_FRAMES` and the "every skin ships every frame" test stay as they are.
- No settings, network calls or saved-data migration.
