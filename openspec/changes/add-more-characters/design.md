## Context

Skins are entries of the `BuddySkin` enum (`id`, `displayName`) with a matching folder of six SVG frames under `src/main/resources/buddy/<id>/`. `ALL_FRAMES` is derived from `BuddyMood` plus the two tap frames, and the existing test `every skin ships every frame` already checks that every enum entry has every frame on the classpath. The settings page lists `BuddySkin.entries` in a combo box, and the stored `skinId` falls back to the default for unknown ids.

AGENTS.md §6 limits bundled artwork to GPL-3.0-compatible licenses, requires a row in `ATTRIBUTION.md` for third-party content, and forbids copying characters from other games or websites. Issue #1 names Bongo Cat and Nyan Cat; the license check in proposal.md found that neither has a compatible license, so neither ships.

## Goals / Non-Goals

**Goals:**
- Make the license of every bundled skin explicit and checked by a test.
- Add at least one new original character (Tabby Cat) through the existing skin mechanism.
- Keep "a new skin must not require changes to existing skins" true.

**Non-Goals:**
- Shipping Bongo Cat, Nyan Cat or lookalikes.
- Loading skins from the user's disk or the network.
- Animated frames or a different number of frames per skin.

## Decisions

1. **License as an enum property with a default.** Add `val license: String = PROJECT_LICENSE` (`"GPL-3.0-or-later"`) to `BuddySkin`. Existing entries keep their current lines. Alternative considered: a `skin.properties` file in each folder; rejected because it would add a file to the existing skin folders and needs a loader, while an enum property is checked at compile time.
2. **Allowed list in code.** `ALLOWED_SKIN_LICENSES = setOf("GPL-3.0-or-later", "CC0-1.0", "CC-BY-4.0", "CC-BY-SA-4.0")`, mirroring the examples in AGENTS.md §6. A new license needs a deliberate code change that the owner reviews.
3. **Third-party skins need an ATTRIBUTION.md row.** A skin whose license is not `PROJECT_LICENSE`, or that sets a new `thirdParty = true` flag, must have a row in `ATTRIBUTION.md` that contains its folder path `buddy/<id>/`. The test reads `ATTRIBUTION.md` from the project directory (Gradle's test working directory), which needs no IDE, network or user files.
4. **Tabby Cat as the first new character.** An original tabby cat drawn as hand-written SVG in the same 128×128 style as Panda Cub: idle (sitting), running (eyes on a progress bar), debugging (magnifier), paused (asleep), tap1/tap2 (paws alternating on a keyboard). It shares no design elements with Bongo Cat (a white blob with bongos) or Nyan Cat (a pop-tart body with a rainbow trail). Made for this project, so it is GPL-3.0-or-later and needs no attribution row.
5. **Display order.** New entries go after the existing ones, so the default and the current combo order stay the same.

## Risks / Trade-offs

- [The issue's examples won't ship, which may disappoint] → proposal.md records the reasons and sources; Open Questions asks the owner how he wants to proceed.
- [Reading `ATTRIBUTION.md` from the working directory could break if tests run from elsewhere] → resolve the path from the `user.dir` Gradle sets and fail with a clear message if the file is missing.
- [Agent-drawn SVG art may not look good enough] → the owner reviews the frames in `./gradlew runIde` before the change is finished; replacing the drawings later needs no code change.

## Migration Plan

None. No setting changes shape. Stored ids `panda` and `pandracula` keep working, and unknown ids still fall back to Panda Cub.

## Open Questions

- ~~Which other original characters does the owner want after Tabby Cat?~~ Settled on 2026-12-15: the owner needs no other characters for now, so Tabby Cat is the only new skin in this change.
- Does the owner want to ask the Nyan Cat or Bongo Cat creators for written permission? It would only help if they agreed to GPL-3.0-compatible terms (for example CC BY-SA 4.0), which seems unlikely given their commercial licensing.
- No existing test needs to change for this plan.
