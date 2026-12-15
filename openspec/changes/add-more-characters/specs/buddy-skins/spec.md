## ADDED Requirements

### Requirement: Every bundled skin ships every frame
Each skin listed in `BuddySkin` SHALL have an SVG file on the plugin classpath for every frame in `ALL_FRAMES`, at `/buddy/<id>/<frame>.svg`.

#### Scenario: New skin folder is complete
- **WHEN** the tests check the `tabby` skin
- **THEN** `/buddy/tabby/<frame>.svg` resolves for each of `idle`, `running`, `debugging`, `paused`, `tap1` and `tap2`

### Requirement: Every bundled skin declares an allowed license
Each skin SHALL declare the SPDX identifier of its artwork's license, and that identifier SHALL be one of `GPL-3.0-or-later`, `CC0-1.0`, `CC-BY-4.0` or `CC-BY-SA-4.0`. A skin made for this project SHALL default to `GPL-3.0-or-later`.

#### Scenario: Project-made skins default to the project license
- **WHEN** the tests read the license of `panda`, `pandracula` and `tabby`
- **THEN** each license is `GPL-3.0-or-later`

#### Scenario: Every skin's license is on the allowed list
- **WHEN** the tests check every entry of `BuddySkin`
- **THEN** each entry's license is in `ALLOWED_SKIN_LICENSES`

#### Scenario: An incompatible license is rejected
- **WHEN** the license check is given the identifier `CC-BY-NC-4.0` or an empty string
- **THEN** it reports the license as not allowed

### Requirement: Third-party skins are attributed
A skin whose artwork was not made for this project SHALL have a row in `ATTRIBUTION.md` that names its folder `buddy/<id>/`, with its source, license and required attribution.

#### Scenario: Every third-party skin has an attribution row
- **WHEN** the tests check every skin marked as third-party or with a license other than `GPL-3.0-or-later`
- **THEN** `ATTRIBUTION.md` contains `buddy/<id>/` for that skin

### Requirement: New skins are selectable without changing existing ones
Adding a skin SHALL NOT change the default skin, the ids of existing skins or their order in the settings list, and a stored id SHALL keep resolving to the same skin.

#### Scenario: Tabby Cat can be picked by id
- **WHEN** `BuddySkin.byId("tabby")` is called
- **THEN** it returns the Tabby Cat skin with display name `Tabby Cat`

#### Scenario: Existing skins keep their place
- **WHEN** the tests read `BuddySkin.entries`
- **THEN** the first two entries are `panda` and `pandracula`, and `BuddySkin.DEFAULT` is `panda`
