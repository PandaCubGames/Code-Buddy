## Why

Today the only skins are the ones compiled into the plugin (`BuddySkin` enum plus a folder under `src/main/resources/buddy/`). Anyone who wants their own character has to fork and rebuild the plugin. Issue #2 asks for a folder, picked in the settings, whose subfolders become extra skins, so people can add characters without touching the plugin.

## What Changes

- New setting **Custom skins folder** on **Settings | Appearance & Behavior | Code Buddy**, with a folder picker. Empty by default, which keeps today's behavior.
- The plugin scans that folder once when the IDE starts and again whenever the user presses Apply or OK on the settings page.
- Each direct subfolder that holds all six frame files (`idle.svg`, `running.svg`, `debugging.svg`, `paused.svg`, `tap1.svg`, `tap2.svg`) becomes a skin named after the subfolder. Subfolders that miss a frame, or whose frames break the safety limits, are skipped, and the settings page says which ones were skipped and why.
- The **Skin** combo box lists the built-in skins first, then the custom skins in name order.
- A saved custom skin whose folder disappears falls back to the default skin, the same way an unknown built-in id does today.
- If one frame of a custom skin can't be loaded at draw time, that frame falls back to the default skin's frame, so the buddy never disappears.
- A new guide, `docs/custom-skins.md`, linked from the README, explains how to make a custom skin and includes a ready-to-copy prompt that anyone can paste into an AI chat to get the six frames for a new character, already in the right names, size and format. README and CHANGELOG mention the feature.
- No change to the built-in skins, their files or the `BuddySkin` enum. No existing test changes.

## Capabilities

### New Capabilities

- `custom-skins`: user-provided skins loaded from a folder chosen in the settings: the folder setting, the scan rules, how custom skins appear next to built-in ones, and the fallbacks.

### Modified Capabilities

_None. There are no specs in `openspec/specs/` yet, and the built-in skin behavior stays the same._

## Impact

- **Code (new):** `CustomSkinScanner.kt` (pure scan logic), `SkinChoice.kt` (built-in or custom skin, plus resolving a saved id), `CustomSkinService.kt` (application service holding the latest scan).
- **Docs (new):** `docs/custom-skins.md` with the guide and the AI prompt.
- **Code (changed):** `BuddySettings.kt` (new `customSkinsFolder` option), `BuddyConfigurable.kt` (folder field, skin list from `SkinChoice`, scan summary), `BuddyOverlay.kt` (loads frames through `SkinChoice`), `BuddyStartup.kt` (first scan), `plugin.xml` (description text only).
- **Tests (new):** `CustomSkinScannerTest`, `SkinChoiceTest`, `ScanOnceTest`, `BuddySettingsTest`, `CustomSkinDocsTest`. Existing `BuddySkinTest` and `ProjectKindTest` stay as they are.
- **APIs:** only public, stable IntelliJ Platform APIs available in 2024.3 and still public in current builds: `TextFieldWithBrowseButton.addBrowseFolderListener(Project?, FileChooserDescriptor)`, `FileChooserDescriptorFactory.createSingleFolderDescriptor()`, `FileChooserDescriptor.withTitle`, Kotlin UI DSL `cell`, `comboBox(ComboBoxModel, renderer)`, `bindText(getter, setter)`, `bindItem`, `comment`, and `IconLoader.findIcon(URL, Boolean)`. The plugin keeps depending only on `com.intellij.modules.platform`, so Rider, IntelliJ IDEA and the others keep working.
- **Settings file:** `codeBuddy.xml` gains one optional value. Old settings files load unchanged; no migration.
- **Project rules:** `AGENTS.md` §0, `CONTRIBUTING.md`, `README.md` and `openspec/config.yaml` now say that any change affecting custom characters (frame names, animation, frame size or format, folder layout, scan rules) updates the AI prompt in `docs/custom-skins.md` in the same branch. These rule edits are already in this branch.
- **Rules:** artwork bundled with the plugin is unchanged, and the plugin still makes no network calls. Custom skins are the user's own local files, not bundled content.
