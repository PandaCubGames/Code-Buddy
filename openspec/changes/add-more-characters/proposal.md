## Why

Issue #1 asks for more built-in characters, naming Bongo Cat and Nyan Cat as examples, and says each character's license must be checked before it ships. Today the plugin has two skins (Panda Cub and Pandracula), and nothing in the build checks where a skin's artwork came from or under which license. AGENTS.md §6 only allows bundled content whose license is GPL-3.0-compatible and forbids copying characters from other games or websites, so the license check needs to be part of the change, not an afterthought.

## License check of the characters named in the issue

Findings from public sources on 2026-12-14. Neither is a legal opinion; both are marked unverified where no primary source confirmed them.

| Character | Creator and rights holder | License found | Can it ship? |
|---|---|---|---|
| Nyan Cat | Christopher Torres ("prguitarman"), 2011. Wikipedia reports registered copyrights on the character, a 2013 lawsuit over its use in Scribblenauts that was settled with payment, and paid "officially licensed" uses. | None. All rights reserved; commercial licensing only. | No. Not GPL-3.0-compatible, and a redrawing would still copy the character. |
| Bongo Cat | Original drawing by the artist StrayRogue, made into the 2018 GIF by @DitzyFlama (Wikipedia; the original artist is not named there, so the attribution is unverified). StrayRogue sells Bongo Cat merchandise. Game*Spark (Feb 2025) reported that it was unclear whether the 2025 Steam game had the original author's permission. | None found (unverified). No open license was found anywhere. | No. No GPL-3.0-compatible license exists, and a redrawing would still copy the character. |

Sources: https://en.wikipedia.org/wiki/Nyan_Cat, https://en.wikipedia.org/wiki/Bongo_Cat, https://www.gamespark.jp/article/2025/02/07/149249.html

So this change does not ship Bongo Cat or Nyan Cat. It ships original characters made for this project instead, and adds an automated license gate so a skin with an unknown or incompatible license can never be bundled by mistake.

## What Changes

- Each skin declares the SPDX license of its artwork. Skins made for this project default to `GPL-3.0-or-later`, so the existing Panda Cub and Pandracula entries need no edit.
- A test fails the build when a skin's license is not on the allowed list for bundled content (`GPL-3.0-or-later`, `CC0-1.0`, `CC-BY-4.0`, `CC-BY-SA-4.0`), or when a third-party skin has no row in `ATTRIBUTION.md`.
- Adds a new original skin, **Tabby Cat**: a tabby cat drawn for this project, with the six frames (`idle`, `running`, `debugging`, `paused`, `tap1`, `tap2`) and the SPDX header in every SVG. The owner decided on 2026-12-15 that no other characters are needed for now, so Tabby Cat is the only new skin in this change; more can follow the same path later.
- README skin table, `CHANGELOG.md` and the "To add a skin" notes describe the license step.
- Out of scope: Bongo Cat, Nyan Cat or any lookalike; user-supplied skins loaded from disk; downloading skins; animated (GIF) frames.

## Capabilities

### New Capabilities
- `buddy-skins`: the set of bundled skins, the frames each must ship, how a skin is picked, and the license rules a bundled skin must meet.

### Modified Capabilities
_None._ No specs exist yet in `openspec/specs/`.

## JetBrains public-API check

Passed. A skin is a folder of SVG frames under `src/main/resources/buddy/` plus a `BuddySkin` enum entry. Frames load through `com.intellij.openapi.util.IconLoader.getIcon` and are scaled with `com.intellij.util.IconUtil.scale`; the skin picker is a Kotlin UI DSL `comboBox` over `BuddySkin.entries`. All of these are public IntelliJ Platform APIs available from `com.intellij.modules.platform`, so new skins work the same in Rider, IntelliJ IDEA and the other JetBrains IDEs from 2024.3 on. The license gate is a plain unit test and touches no platform API.

## Impact

- Code: `BuddySkin.kt` (new `license` property with a default, new `TABBY` entry, allowed-license list).
- Resources: new folder `src/main/resources/buddy/tabby/` with six SVGs.
- Tests: new `BuddySkinLicenseTest.kt`; new tests for the Tabby skin. Existing tests are not changed; `every skin ships every frame` covers the new folder automatically.
- Docs: `README.md`, `CHANGELOG.md`, `ATTRIBUTION.md` (wording only, since Tabby is project-made and needs no third-party row).
- No new dependencies, no network calls, no settings migration: stored skin ids stay valid and unknown ids still fall back to Panda Cub.
