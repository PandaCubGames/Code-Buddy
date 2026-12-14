## ADDED Requirements

### Requirement: Custom skins folder setting

The plugin SHALL store an application-wide text setting `customSkinsFolder`, empty by default, holding the path of the folder that contains custom skins. An empty or blank value SHALL mean that no custom skins are loaded.

#### Scenario: Default value is empty

- **WHEN** a fresh `BuddySettings.Options` is created
- **THEN** its `customSkinsFolder` is empty
- **AND** scanning that value finds no custom skins

### Requirement: A subfolder with every frame becomes a custom skin

When the custom skins folder is scanned, each direct subfolder that contains a regular file named `<frame>.svg` for every frame in `ALL_FRAMES` SHALL become one custom skin. Its display name SHALL be the subfolder's name, and its id SHALL be `custom:` followed by the subfolder's name. Other files in the subfolder SHALL be ignored.

#### Scenario: Complete subfolder is found

- **WHEN** the folder contains a subfolder `robot` with `idle.svg`, `running.svg`, `debugging.svg`, `paused.svg`, `tap1.svg` and `tap2.svg`
- **THEN** the scan returns one custom skin with display name `robot` and id `custom:robot`

#### Scenario: Extra files do not matter

- **WHEN** a complete subfolder also holds `README.txt` and `preview.png`
- **THEN** the subfolder is still returned as a custom skin

#### Scenario: Several skins are sorted by name

- **WHEN** the folder contains complete subfolders `zebra`, `Alpaca` and `cat`
- **THEN** the scan returns them in the order `Alpaca`, `cat`, `zebra` (case-insensitive)

### Requirement: Incomplete or unsafe subfolders are skipped with a reason

The scan SHALL skip a subfolder, and report it with its name and a reason, when any frame file is missing, when a frame file is larger than 1 MiB, or when a frame file references an external resource (an `href` or `url(` value starting with `http:`, `https:`, `ftp:` or `file:`). Hidden entries (names starting with `.`) and plain files directly in the folder SHALL be ignored without a report.

#### Scenario: Missing frame

- **WHEN** a subfolder `ghost` has every frame except `paused.svg`
- **THEN** `ghost` is not returned as a skin
- **AND** the scan reports `ghost` as skipped, naming `paused.svg` as missing

#### Scenario: Oversized frame

- **WHEN** a subfolder has every frame but `idle.svg` is larger than 1 MiB
- **THEN** the subfolder is skipped and reported with a reason that names `idle.svg` as too large

#### Scenario: External reference

- **WHEN** a subfolder has every frame but `tap1.svg` contains `<image href="https://example.com/a.png"/>`
- **THEN** the subfolder is skipped and reported with a reason that names `tap1.svg` as referencing an external resource

#### Scenario: Hidden folders and loose files are ignored

- **WHEN** the folder contains a complete subfolder `.cache` and a file `notes.txt`
- **THEN** neither is returned as a skin and neither is reported as skipped

### Requirement: Unusable folder yields no custom skins

When the setting points to a path that does not exist, is not a directory, or cannot be read, the scan SHALL return no custom skins and a short problem message instead of failing.

#### Scenario: Folder does not exist

- **WHEN** `customSkinsFolder` names a path that does not exist
- **THEN** the scan returns no skins
- **AND** the scan result carries a problem message saying the folder was not found

#### Scenario: Path is a file

- **WHEN** `customSkinsFolder` names a regular file
- **THEN** the scan returns no skins and a problem message saying the path is not a folder

### Requirement: Skin list shows built-in skins first, then custom skins

The list of selectable skins SHALL contain every `BuddySkin` value in enum order, followed by the custom skins from the latest scan in scan order.

#### Scenario: Combined list order

- **WHEN** the latest scan found `cat` and `robot`
- **THEN** the selectable skins are Panda Cub, Pandracula, `cat`, `robot`, in that order

### Requirement: Saved skin id resolves with fallback

Resolving a saved skin id SHALL return the built-in skin with that id if there is one, otherwise the custom skin with that id from the latest scan, otherwise the default built-in skin.

#### Scenario: Built-in id

- **WHEN** the saved id is `pandracula`
- **THEN** the resolved skin is the built-in Pandracula

#### Scenario: Custom id still present

- **WHEN** the saved id is `custom:robot` and the latest scan found `robot`
- **THEN** the resolved skin is the custom skin `robot`

#### Scenario: Custom id no longer present

- **WHEN** the saved id is `custom:robot` and the latest scan did not find `robot`
- **THEN** the resolved skin is the default built-in skin

#### Scenario: A subfolder cannot shadow a built-in skin

- **WHEN** the custom folder holds a complete subfolder named `panda`
- **THEN** it appears as a separate skin with id `custom:panda`
- **AND** the saved id `panda` still resolves to the built-in Panda Cub

### Requirement: Custom frames load from disk with a per-frame fallback

A custom skin SHALL provide each frame as a `file:` URL to `<subfolder>/<frame>.svg`. A built-in skin SHALL keep providing its frames from the plugin's resources, unchanged. When a custom frame cannot be loaded at draw time, the buddy SHALL show the default skin's frame of the same name instead.

#### Scenario: Custom frame URL

- **WHEN** the custom skin `robot` lives in `<folder>/robot` and frame `idle` is requested
- **THEN** its frame URL is the `file:` URL of `<folder>/robot/idle.svg`

#### Scenario: Frame deleted after the scan

- **WHEN** the selected custom skin's `idle.svg` is deleted after the scan and the buddy needs the idle frame
- **THEN** the resolved frame source is the default built-in skin's `idle` frame

### Requirement: Scans run at startup and on settings apply

The custom skins folder SHALL be scanned once per IDE session before the first buddy is drawn, and again each time the settings page is applied. The scan SHALL make no network calls.

#### Scenario: Rescan picks up a new skin

- **WHEN** a complete subfolder is added to the folder and the user presses Apply on the settings page
- **THEN** the new skin appears in the skin list without restarting the IDE

### Requirement: Docs give a ready-to-copy AI prompt for a new character

The repository SHALL include `docs/custom-skins.md`, linked from `README.md`, with a guide to making a custom skin and a ready-to-copy prompt for an AI chat. The prompt SHALL name every frame file in `ALL_FRAMES`, ask for SVG files with `viewBox="0 0 128 128"`, forbid external references, and show the one-subfolder-per-character layout.

#### Scenario: Prompt names every frame

- **WHEN** the test reads `docs/custom-skins.md`
- **THEN** it contains `<frame>.svg` for every frame in `ALL_FRAMES`
- **AND** it contains `viewBox="0 0 128 128"`

#### Scenario: README links the guide

- **WHEN** the test reads `README.md`
- **THEN** it contains a link to `docs/custom-skins.md`
