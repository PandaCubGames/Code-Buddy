## 1. License gate

- [ ] 1.1 Add `PROJECT_LICENSE`, `ALLOWED_SKIN_LICENSES` and a `license` property (default `PROJECT_LICENSE`) plus a `thirdParty` flag (default `false`) to `BuddySkin`, without editing the existing `PANDA` and `PANDRACULA` lines. Add `BuddySkinLicenseTest` with the new tests: `project skins default to the project license`, `every skin has an allowed license`, `incompatible licenses are rejected` (`CC-BY-NC-4.0`, empty string), and `third-party skins have an attribution row` (reads `ATTRIBUTION.md`).
- [ ] 1.2 Update the "To add a skin" notes in `BuddySkin.kt` KDoc and `README.md`, and the "When adding content" list in `ATTRIBUTION.md`, to mention the license property and the attribution row.

## 2. Tabby Cat skin

- [ ] 2.1 Draw the six Tabby Cat frames as SVGs in `src/main/resources/buddy/tabby/` (128×128, SPDX header in each), add `TABBY("tabby", "Tabby Cat")` after `PANDRACULA`, and add new tests in a new test class `TabbySkinTest`: `tabby resolves by id`, `tabby ships every frame`, `existing skins keep their place and default`. The existing `every skin ships every frame` test must pass unchanged.
- [ ] 2.2 Add Tabby Cat to the README skin table and to `CHANGELOG.md` under Unreleased, without changing the project version.

## 3. Checks

- [ ] 3.1 Run `./gradlew ktlintCheck`, `./gradlew buildPlugin` and `./gradlew test`; all pass and no existing test was changed, skipped or deleted.
- [ ] 3.2 Check the Tabby Cat frames by eye in `./gradlew runIde` (idle, typing, run, debug, breakpoint pause) and record the manual check.
