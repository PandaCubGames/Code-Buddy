## Context

Skins today are the `BuddySkin` enum (`PANDA`, `PANDRACULA`) and a resource folder per skin under `src/main/resources/buddy/<id>/` with the six frames in `ALL_FRAMES` (`idle`, `running`, `debugging`, `paused`, `tap1`, `tap2`). `BuddySettings.Options` stores the choice as text in `skinId` and exposes a typed `skin: BuddySkin`. `BuddyConfigurable` shows `BuddySkin.entries` in a combo box. `BuddyOverlay.loadIcon` loads `options.skin.framePath(frame)` with `IconLoader.getIcon(path, BuddyOverlay::class.java)` and falls back to `AllIcons.General.Information`.

`BuddySkinTest` pins three things that must keep holding: `BuddySkin.entries` all ship every frame as a resource, `BuddySkin.byId` returns `DEFAULT` for unknown ids (including `null`), and `BuddySkin.PANDRACULA` exists. So the enum stays a list of built-in skins only, and `byId` keeps its behavior.

Issue #2 asks for a folder picked in the settings whose subfolders, each with the six frames, show up as skins, scanned at startup.

## Goals / Non-Goals

**Goals:**

- Let anyone add a character by dropping six SVG files into a subfolder, with no plugin change.
- Show custom skins next to the built-in ones in the existing **Skin** combo box.
- Never break the buddy: bad folders, missing frames or deleted files fall back to the default skin.
- Use only public, stable IntelliJ Platform APIs that exist in 2024.3 (`sinceBuild = 243`), so the plugin keeps working in Rider, IntelliJ IDEA and the others.
- Keep the scan rules in plain Kotlin with `java.nio.file`, so they are unit-tested without an IDE.

**Non-Goals:**

- PNG or other raster frames (SVG only, like the built-in skins). See Open Questions.
- Per-skin metadata files (display name, author, license). The folder name is the display name.
- Watching the folder for changes while the IDE runs. A rescan happens on settings Apply.
- Downloading or sharing skins. Nothing goes over the network.
- Changing the built-in skins, the `BuddySkin` enum or any existing test.

## Decisions

### 1. A new `SkinChoice` type instead of extending the enum

Add `SkinChoice.kt`:

```kotlin
sealed interface SkinChoice {
    val id: String
    val displayName: String

    /** Where to load [frame] from right now. */
    fun frameSource(frame: String): FrameSource

    data class BuiltIn(val skin: BuddySkin) : SkinChoice { /* id = skin.id, displayName = skin.displayName */ }

    data class Custom(val folderName: String, val dir: Path) : SkinChoice { /* id = CUSTOM_ID_PREFIX + folderName */ }
}

sealed interface FrameSource {
    data class Resource(val path: String) : FrameSource   // e.g. "/buddy/panda/idle.svg"
    data class File(val path: Path) : FrameSource
}

const val CUSTOM_ID_PREFIX = "custom:"
```

- `BuiltIn.frameSource(frame)` returns `Resource(skin.framePath(frame))`.
- `Custom.frameSource(frame)` returns `File(dir.resolve("$frame.svg"))` if that path is a regular file, otherwise `BuiltIn(BuddySkin.DEFAULT).frameSource(frame)`. This is the per-frame fallback, checked without an IDE.
- Resolution lives in a top-level object `SkinChoices`:
  - `fun all(custom: List<SkinChoice.Custom>): List<SkinChoice>` = `BuddySkin.entries.map(::BuiltIn) + custom`.
  - `fun resolve(id: String?, custom: List<SkinChoice.Custom>): SkinChoice`: an exact built-in id match first (`BuddySkin.entries.firstOrNull { it.id == id }`), then `custom.firstOrNull { it.id == id }`, else `BuiltIn(BuddySkin.DEFAULT)`.

Why: the enum and `BuddySkinTest` stay untouched, the "a new skin must not require changes to existing skins" rule still holds, and the `custom:` prefix means a subfolder called `panda` can never shadow the built-in Panda Cub. Rejected: making `BuddySkin` a class with a registry (changes the type `BuddySkinTest` uses).

### 2. Pure scanner with explicit safety limits

Add `CustomSkinScanner.kt` with no IntelliJ imports:

```kotlin
data class SkippedSkin(val folderName: String, val reason: String)

data class ScanResult(
    val skins: List<SkinChoice.Custom>,
    val skipped: List<SkippedSkin>,
    val problem: String?,      // null when the folder was read fine or the setting is blank
)

object CustomSkinScanner {
    const val MAX_FRAME_BYTES = 1L shl 20   // 1 MiB
    const val MAX_SUBFOLDERS = 200
    fun scan(folder: String?): ScanResult
}
```

Rules, in order:

1. Blank or `null` setting: `ScanResult(emptyList(), emptyList(), null)`.
2. Path does not exist: problem `"Folder not found"`. Exists but not a directory: problem `"Not a folder"`. Any `IOException` or `SecurityException` while listing: problem `"Can't read the folder"`. No exception escapes `scan`.
3. List direct children only (`Files.newDirectoryStream`). Ignore names starting with `.` and anything that isn't a directory. Stop after `MAX_SUBFOLDERS` directories (sorted by name first, so the cut is stable).
4. For each subfolder, check every `"$frame.svg"` for `frame in ALL_FRAMES`:
   - missing or not a regular file → reason `"Missing: idle.svg, paused.svg"` (all missing names, in `ALL_FRAMES` order);
   - larger than `MAX_FRAME_BYTES` → reason `"Too large: idle.svg"`;
   - text matches `(?i)(href\s*=\s*["']|url\(\s*["']?)\s*(https?|ftp|file):` → reason `"External reference: tap1.svg"`.
   The first failing check wins; missing files are checked before reading any file.
5. Valid subfolders become `SkinChoice.Custom(name, path)`, sorted with `String.CASE_INSENSITIVE_ORDER` on the name. `skipped` is sorted the same way.

Why the external-reference check: the project promises that the plugin makes no network calls. The platform's SVG loader is not documented as refusing remote `href`s, so refusing such files at scan time keeps the promise without depending on loader internals. The `xmlns="http://www.w3.org/2000/svg"` attribute does not match the pattern, so normal SVGs pass. Why the size cap: a huge file would be parsed on the UI thread when the icon is first drawn.

### 3. `CustomSkinService` holds the latest scan

Add an application service:

```kotlin
@Service(Service.Level.APP)
class CustomSkinService {
    @Volatile var lastScan: ScanResult = ScanResult(emptyList(), emptyList(), null)
        private set

    fun rescan(): ScanResult  // CustomSkinScanner.scan(BuddySettings.options().customSkinsFolder), stores and returns it
    fun ensureScanned()       // runs rescan() once per IDE session (AtomicBoolean guard)
    val skins: List<SkinChoice.Custom> get() = lastScan.skins
}
```

- The once-only guard lives in a plain class `ScanOnce(scan: () -> ScanResult)` (`ensure()`, `rerun()`), so it is unit-tested without an IDE; the service only wires it to `CustomSkinScanner.scan(BuddySettings.options().customSkinsFolder)`.
- `BuddyStartup.execute` (already off the UI thread) calls `service<CustomSkinService>().ensureScanned()` before switching to the UI thread to attach the overlay.
- `BuddyConfigurable.apply()` calls `rescan()` after `super.apply()` saves the folder, updates the combo box model, then calls `BuddyOverlay.refreshAll()` as today.

Trade-off: the Apply rescan runs on the UI thread. It is bounded (at most 200 subfolders × 6 small reads capped at 1 MiB each) and only happens on an explicit user action. Moving it to a background thread would mean the combo box can't show the new skins in the same dialog, which is the point of pressing Apply.

### 4. Settings

`BuddySettings.Options` gets:

```kotlin
/** Folder whose subfolders are extra skins; empty means none. */
var customSkinsFolder by string("")
```

`skinId` and the existing `skin: BuddySkin` property stay as they are. New code reads `skinId` through `SkinChoices.resolve(options.skinId, service<CustomSkinService>().skins)` and writes `options.skinId = choice.id`. `BaseState` omits default values when saving, so an untouched setting adds nothing to `codeBuddy.xml`.

### 5. Settings page

In `BuddyConfigurable.createPanel()`:

- New row `"Custom skins folder:"` with `cell(TextFieldWithBrowseButton().apply { addBrowseFolderListener(null, FileChooserDescriptorFactory.createSingleFolderDescriptor().withTitle("Custom Skins Folder")) })`, `.align(AlignX.FILL)`, `.bindText({ options.customSkinsFolder.orEmpty() }, { options.customSkinsFolder = it.trim() })`, and `.comment(...)` explaining "Each subfolder with idle, running, debugging, paused, tap1 and tap2 .svg files becomes a skin. Press Apply to rescan."
- A comment under it, rebuilt from `lastScan` by a pure function `scanSummary(result: ScanResult): String` (tested), e.g. `"Found 2 skins. Skipped: ghost (Missing: paused.svg)"`, or the problem message, or empty when the setting is blank.
- The **Skin** row uses `comboBox(model, SimpleListCellRenderer.create("") { it.displayName })` where `model` is a `CollectionComboBoxModel<SkinChoice>` filled from `SkinChoices.all(skins)`, bound with `.bindItem({ SkinChoices.resolve(options.skinId, skins) }, { options.skinId = (it ?: SkinChoice.BuiltIn(BuddySkin.DEFAULT)).id })`.
- `apply()` order: `super.apply()` (saves folder and skin id) → `rescan()` → replace the model's items, keeping the selected id if it still resolves, and update the summary comment → `BuddyOverlay.refreshAll()`.

Public APIs used, all present in 2024.3 and still public in current builds: `TextFieldWithBrowseButton.addBrowseFolderListener(Project?, FileChooserDescriptor)`, `FileChooserDescriptorFactory.createSingleFolderDescriptor()` (marked obsolete in newer builds in favor of `singleDir()`, which 2024.3 lacks, so we use the older name), `FileChooserDescriptor.withTitle`, `Row.cell`, `Row.comboBox(ComboBoxModel, ListCellRenderer)`, `Cell.bindText(getter, setter)` for browse fields, `Cell.bindItem`, `Cell.comment`, `CollectionComboBoxModel`. We avoid `Row.textFieldWithBrowseButton(...)`, which is marked experimental in current builds.

### 6. Drawing custom frames

`BuddyOverlay.loadIcon(frame)` becomes:

```kotlin
val choice = SkinChoices.resolve(options.skinId, service<CustomSkinService>().skins)
val raw = when (val source = choice.frameSource(frame)) {
    is FrameSource.Resource -> runCatching { IconLoader.getIcon(source.path, BuddyOverlay::class.java) }.getOrNull()
    is FrameSource.File -> runCatching { IconLoader.findIcon(source.path.toUri().toURL(), false) }.getOrNull()
} ?: runCatching { IconLoader.getIcon(BuddySkin.DEFAULT.framePath(frame), BuddyOverlay::class.java) }.getOrNull()
  ?: AllIcons.General.Information
```

then scales as today. `IconLoader.findIcon(URL, storeToCache = false)` is public and stable in 2024.3 and current builds; not storing to the platform cache means an edited file shows up after the next refresh. The overlay already keeps its own per-frame `icons` map, cleared on every `refresh()`, so a frame is decoded once per refresh. A broken SVG that the loader can't parse makes the icon fall back when it is first painted; the scale step reads `iconHeight`, which forces loading inside `runCatching`.

## Risks / Trade-offs

- [An SVG that parses but draws badly or slowly] → size cap of 1 MiB per frame, and the user can always hide the buddy or pick another skin.
- [Remote references in user SVGs] → refused at scan time by the external-reference check, so no frame with an `http(s)`, `ftp` or `file` reference is ever loaded.
- [Scan on Apply runs on the UI thread] → bounded work, explicit user action; see Decision 3.
- [Folder on a slow network drive] → the startup scan runs off the UI thread; Apply could pause briefly. Acceptable for a user-chosen folder.
- [A frame file deleted or edited while the IDE runs] → `frameSource` falls back to the default frame when the file is gone, and `findIcon(..., false)` picks up edits on the next refresh.
- [`createSingleFolderDescriptor()` is marked obsolete in newer builds] → it is not deprecated or internal, and `./gradlew verifyPlugin` will flag it if that ever changes.

## Migration Plan

None. Existing settings files have no `customSkinsFolder`, which reads as empty, so behavior stays the same until the user picks a folder.

## Open Questions

- Should custom skins also accept PNG frames, or stay SVG-only like the built-in skins? This plan is SVG-only, matching the issue's "six frame files".
- Should `AGENTS.md` §0 ("Skins") mention user-provided skins? This plan only updates `README.md` and `CHANGELOG.md`, since the project rules are the owner's to change.
