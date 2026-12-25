# Changelog

Player-facing notes for HollowRealm Tweaks, newest first. The engineering record lives in [docs/CHANGELOG-TECHNICAL.md](docs/CHANGELOG-TECHNICAL.md).

## [1.4.0] - 2026-12-25

Moves clam and Fallen Gems & Affixes compatibility to HollowRealm Core and Unison, adds client rarity tooltip border fallback, and replaces inventory guidebook sweeping with safe new-player starter-grant filtering.

### Added

- **Client rarity tooltip border fallback**: Tints untouched default item tooltip borders by rarity on the client without overriding custom border listeners, dedicated frames, or legacy Core border handlers. Can be disabled with `-Dhollowrealm.tweaks.disableRarityBorder=true`.
- **Partial-upgrade startup diagnostics**: Logs a one-time migration notice when Critters and Companions is installed without HollowRealm Core `2.7.0+` or when Fallen Gems & Affixes is installed without Unison `0.2.0+`.

### Changed

- **Safe starter guidebook handling**: No longer scans or removes guidebooks from player inventories. Existing players keep all owned, renamed, enchanted, or NBT-tagged guidebooks intact; only audited automatic duplicate starter grants from Spell Reaction (`1.1.2`) and Ars Nouveau (`4.12.7`) are suppressed for verified brand-new players when the integrated starter Eccentric Tome reward is intact.
- **Iron's Spellbooks 7-tier rarity gate**: Audits and supports both Iron's Spellbooks `1.20.1-3.16.4` and `1.20.1-3.16.5` with per-version class SHA-256 verification.
- **License boundary**: Retains All Rights Reserved for HollowRealm Tweaks while shipping `LICENSE-core-tooltip` for the migrated client tooltip border component.
- **Verification scope**: Offline reproducible Java 17 build and 22/22 JUnit 5 unit tests pass; isolated client and dedicated-server runtime verification is tracked separately by QA.

### Removed

- **Migrated data patches**: Shipwreck clam loot-condition repair moved to HollowRealm Core `2.7.0+`; Fallen Gems & Affixes gun affix and compat gem repairs moved to Unison `0.2.0+`.

## [1.3.0] - 2026-11-29

Crit merging left this mod and moved to Unison.

### Removed
- **Crit merging**: This mod no longer merges crit chance and crit damage bonuses from supported gear and Curios into one attribute. Unison does that now.

### Changed
- **Startup note**: The game writes one line to the log at startup that points at Unison, so you know where the feature went.
- **Updating**: If you relied on merged crit stats, install Unison 0.1.0 or newer next to this mod. Nothing else here depends on it.

## [1.2.0] - 2026-11-28

New players no longer get three loose guidebooks on their first login.

### Added
- **Starter books**: A Patchouli guide, the Ars Nouveau notebook, and Enigmatic Legacy's Acknowledgment no longer arrive alongside the Eccentric Tome.
- **Existing characters**: The same sweep runs once for characters that already exist and clears loose copies out of their inventory.
- **What stays**: The Eccentric Tome, spell books, gear, and curios are kept, and books stored inside the Tome stay there.
- **Server side**: The sweep runs at login on the server, so a client without the mod still gets it.

## [1.1.0] - 2026-11-28

A verification build: the same fixes, checked in a running game.

### Changed
- **Live check**: The patches in this build were loaded in a live 1.20.1 / Forge 47.4.29 game and confirmed to apply, not just to compile.
- **Version numbers**: The version the game reports now matches the version on the download page.
- **No behaviour change**: The fixes and the values they use are the same as the previous build.

## [1.0.0] - 2026-11-26

Crit chance and crit damage bonuses from different mods now add up in one place.

### Added
- **Crit chance**: Bonuses from supported gear and Curios feed one shared crit chance attribute instead of sitting in separate stats that only some mods read.
- **Crit damage**: The same for crit damage bonuses from the same sources.
- **One roll**: ApothicAttributes rolls each crit, over-crit tier, and particle once instead of once per source.
- **Curios**: Swapping a Curio updates the total, because the merge follows equipment changes.
- **Safety**: The merge stays off when ApothicAttributes is absent or an older crit-unifying mod is installed.

## [0.4.0] - 2026-11-24

Ancient Material works at the Fabled Reforging Table, and scrolls roll on a full rarity table.

### Added
- **Ancient Material**: The Fabled Reforging Table now accepts Ancient Material, not only Fabled material.
- **Three choices**: Each roll offers three Ancient choices, and you pay the same sigil, material, and single-level XP that Apotheosis' own reforging menu charges.
- **Scroll rarity**: Scrolls now roll on a seven-tier rarity table, so Mythic and Ancient scrolls get weights instead of falling outside the table.
- **Rarity bands**: Each spell still rolls only inside its own rarity band, so an early chest cannot hand out a top-tier scroll.
- **Weights file**: Weights are read from `config/hollowrealm-tweaks-spell-rarities.json`. Without that file, the built-in weights apply.
- **Fabled material**: Reforging with Fabled material behaves exactly as it did before.

## [0.3.0] - 2026-11-21

Both broken compat gems load again, and one load-order failure is gone.

### Fixed
- **Lightning gem**: The compat lightning gem now loads only when the mod it takes bonuses from is installed, instead of failing on every load.
- **Hemolith shard**: The shard keeps its Iron's Spellbooks bonuses and drops only the bonus that pointed at a missing mod, so the gem registers again.
- **Hemolith leggings**: One leggings bonus pointed at an effect Traveloptics no longer provides. That single bonus is now off and the item loads.
- **Load order**: A patch could read the mod list before Forge finished filling it. It now falls back to the loading list, so the fix applies either way.

## [0.2.1] - 2026-11-19

Quieter logs, a wider Forge range, and fewer silent failures.

### Changed
- **Forge range**: The mod now accepts Forge 47.4.16 and newer in the 47.x series, instead of a single narrow range.
- **Joining servers**: A client without the mod no longer fails the server's version check.
- **Repeat loads**: Each target file is read and checked once per game launch instead of on every reload.

### Fixed
- **Log noise**: An optional file that is not there no longer prints a warning at startup.
- **Gun affixes**: Adding the Scguns check no longer wipes conditions those affixes already had.

## [0.2.0] - 2026-11-19

The Bottle of Annihilation recipe comes back, and gun affixes stop breaking without Scguns.

### Added
- **Bottle of Annihilation**: When Legendary Delicacies replaces the recipe with an empty output, the eight-bottle recipe is put back.
- **Gun affixes**: The four gun affixes in Fallen Gems & Affixes are now marked as Scguns-only, so they are skipped when Scguns is absent.
- **Other affixes**: Affixes that do not need Scguns keep their values, and nothing else in that file changes.

## [0.1.0] - 2026-11-16

First release: shipwreck clams drop again.

### Added
- **Clam drops**: Critters and Companions wrote its loot conditions in a format Forge 1.20.1 cannot read, so clams never dropped. The conditions are rewritten at load.
- **Chance unchanged**: The drop chance and the loot tables stay exactly as that mod shipped them.
- **In memory**: Repaired files exist only for the running game. Nothing on disk is edited.
- **Version check**: Each repaired file is checked against the copy it was audited for. Anything that does not match is left alone.
