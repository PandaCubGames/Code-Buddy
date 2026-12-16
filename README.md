# Code Buddy

A JetBrains IDE plugin: a panda cub that sits on top of your IDE window and reacts to what you
do. It only uses platform APIs, so it works in Rider, IntelliJ IDEA and the other JetBrains
IDEs from 2024.3 on.

> **Status: early development.** The plugin builds and its unit tests pass, but it has not
> been published yet.

## Reactions

| What happens | Frame in each skin folder |
|---|---|
| Nothing | `idle.svg` |
| Typing, backspace, delete, enter, tab, paste | `tap1.svg` / `tap2.svg`, alternating |
| Typing fast (optional, per skin) | `<N>_wpm_1.svg` / `<N>_wpm_2.svg`, alternating |
| A process started from the IDE is running | `running.svg` |
| A debug session is active | `debugging.svg` |
| The debugger is paused on a breakpoint | `paused.svg` |

The tooltip also says whether the project is a Unity or Godot project.

## Skins

| Skin | Folder |
|---|---|
| Panda Cub (default) | `src/main/resources/buddy/panda/` |
| Pandracula, the vampire panda of the [pandracula theme](https://github.com/PandaCubGames/jetbrains) | `src/main/resources/buddy/pandracula/` |

Pick one under **Settings | Appearance & Behavior | Code Buddy**. To add a skin, add a value to
`BuddySkin` and a folder with the six required frame names, plus optional speed steps.

A skin may also ship speed steps: a pair `<N>_wpm_1.svg` / `<N>_wpm_2.svg` shows while you type
at `N` words per minute or more (gross WPM over the last 10 seconds). The step with the highest
`N` at or below your speed wins; with only one of the two files, that frame shows on every
keystroke instead of alternating; without any step, `tap1`/`tap2` alternate as usual. The
built-in skins ship no speed steps yet.

Drag the cub to move it, toggle it with **View | Show Code Buddy**, and resize it under
**Settings | Appearance & Behavior | Code Buddy**.

## Building from source

You need JDK 21. Gradle downloads everything else.

```sh
./gradlew runIde        # sandbox IDE with the plugin installed
./gradlew test          # unit tests
./gradlew buildPlugin   # installable zip in build/distributions/
./gradlew ktlintCheck   # formatting and lint (ktlintFormat fixes most of it)
./gradlew verifyPlugin  # API compatibility check against IDEA and Rider
```

To try the zip in your own IDE: **Settings | Plugins | gear icon | Install Plugin from Disk**.

## Where things are

| File | Role |
|---|---|
| `Listeners.kt` | Turns IDE events (typing, run, debug) into buddy events |
| `BuddyMoodService.kt` | Per-project state; decides the current mood |
| `BuddyMood.kt` | The list of moods and their frames |
| `BuddySkin.kt` | The list of skins |
| `BuddyOverlay.kt` | Draws the cub on the IDE window; dragging |
| `BuddySettings.kt`, `BuddyConfigurable.kt` | Saved settings and their settings page |
| `ProjectKind.kt` | Unity / Godot project detection |

To add a reaction: add a value to `BuddyMood`, add its SVG to every skin, feed the state into
`BuddyMoodService` from a new listener, and register that listener in `plugin.xml`.

## Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) first. It covers the branch workflow, the commit message format, the automatic checks, and the licensing rules.

For now, only the owner changes the version manually. Release tags and Marketplace uploads require explicit owner approval; see [the release rules](CONTRIBUTING.md#versioning-and-releases).

## License

Copyright (C) 2026 PandaCubGames

This program is free software: you can redistribute it and/or modify it under the terms of the **GNU General Public License** as published by the Free Software Foundation, either **version 3** of the License, or (at your option) any later version. See [LICENSE](LICENSE) for the full text.

The artwork in `src/main/resources/` was made for this project and is under the same license. Third-party artwork, sounds and other bundled content is listed with its own license and attribution in [ATTRIBUTION.md](ATTRIBUTION.md).
