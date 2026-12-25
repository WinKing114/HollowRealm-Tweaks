> Maintainer-facing engineering record: class names, Mixin targets, test names, and resource fingerprints. Player-facing notes are in [CHANGELOG.md](../CHANGELOG.md). Everything below is the original log, kept as written.

# Changelog

All notable changes to **HollowRealm Tweaks** (`hollowrealm_tweaks`) are documented here.

## [1.4.0] - 2026-12-25

### Added

- Add client-side `NormalItemTooltipBorderColor` fallback listener (with `-Dhollowrealm.tweaks.disableRarityBorder=true` opt-out and `LICENSE-core-tooltip` notice) that only tints untouched default tooltip borders and defers to custom listeners, dedicated frames, and legacy Core handlers.
- Add `MigrationAdvice` to log a one-time startup advisory when partial upgrades leave `crittersandcompanions` without HollowRealm Core `2.7.0+` or `fallen_gems_affixes` without Unison `0.2.0+`.
- Add `StarterPlayerLoadMixin` (hooking `PlayerList.load`/`m_11224_` and `placeNewPlayer`/`m_11261_`) and `@Pseudo` `SpellReactionStarterGrantMixin` / `ArsStarterGrantMixin`, all version- and class-SHA-256-gated in `HRTweaksMixinPlugin`.

### Changed

- Rework `StarterGuideBookBlocker` to track verified brand-new player load/login lifecycles (`observeLoad` / `finishLogin`) and filter only audited automatic `spell_reaction:spell_reaction_guide` and `ars_nouveau:worn_notebook` grants before insertion when the integrated `hollowrealm:starter_eccentric_tome` advancement and loot table match audited SHA-256 hashes; completely removes inventory sweeping (`stripLooseGuideBooks`).
- Retain `bottle_recipe`, `fabled_table_ancient_material`, and `spell_loot_7_tier_distribution` (extending `HRTweaksMixinPlugin` to per-version SHA-256 verification for both Iron's Spellbooks `1.20.1-3.16.4` and `1.20.1-3.16.5`) while preserving the All Rights Reserved license boundary (`mods.toml` `license="All Rights Reserved"`).

### Removed

- Remove `ClamConditionPatch` (migrated to HollowRealm Core `2.7.0+`) and `GunAffixPatch` / `CompatGemPatch` (migrated to Unison `0.2.0+`) along with their bundled third-party JSON test fixtures; exact-byte recipe tests now use explicit local JAR inputs or synthetic fixtures.

*Verification scope: Offline reproducible Gradle/Java 17 build against Forge `47.4.29` passes 22 / 22 JUnit 5 tests (0 failures, 0 errors), including `StarterGuideBookBlockerTest` and `HRTweaksMixinPluginTest` (covering both ISS `3.16.4` and `3.16.5` exact-hash gates). Isolated client and dedicated-server runtime verification is tracked separately by QA.*

## [1.3.0] - 2026-11-29

### Changed
- Log one startup note pointing at **Unison** instead of bridging crit attributes inside this mod.

### Removed
- Remove the `crit` package (`UnifiedCritNormalizer`, `UnifiedCritEvents`, `CuriosCritCompat`) and `UnifiedCritNormalizerTest`; universal crit attribute unification now ships as **Unison** (`unison-0.1.0+`).

## [1.2.0] - 2026-11-28

### Added
- Add `StarterGuideBookBlocker`: pre-mark `spell_reaction:guide_book` at `EventPriority.HIGHEST` on `PlayerLoggedInEvent` and sweep loose `patchouli:guide_book`, `ars_nouveau:worn_notebook`, and `enigmaticlegacy:the_acknowledgment` once per player, keeping `eccentrictome:tome`, spell books, gear, and curios.

## [1.1.0] - 2026-11-28

### Changed
- Verify live 1.20.1 / Forge 47.4.29 loading of `clam_conditions`, `bottle_recipe`, `gun_conditions`, `compat_gem_*`, `fabled_table_ancient_material`, `spell_loot_7_tier_distribution`, and `UnifiedCritModule` for the pre-release final build.
- Synchronize the version across `gradle.properties`, `mods.toml`, and `hollowrealm-tweaks-manifest.json`.

## [1.0.0] - 2026-11-26

### Added
- Bridge secondary crit-rate (`eeeabsmobs:crit_chance`, `gtbcs_spell_lib:spell_crit_chance`, `l2damagetracker:crit_rate`) and crit-damage (`cataclysm:additional_critical_damage`, `gtbcs_spell_lib:spell_crit_damage`, `irons_lib:crit_damage`, `l2damagetracker:crit_damage`, `obscure_api:critical_damage`) modifiers onto `attributeslib:crit_chance` and `attributeslib:crit_damage`, replacing `fusedcritical`.
- Zero each secondary attribute with a transient `-1.0 MULTIPLY_TOTAL` modifier so ApothicAttributes rolls every crit, over-crit tier, and particle once.
- Stay dormant when `attributeslib` is absent or legacy `fusedcritical` is installed, and follow Curios equipment changes when `curios` is loaded.
- Add the `UnifiedCritNormalizerTest` JUnit 5 suite.

## [0.4.0] - 2026-11-24

### Added
- Accept `apotheosis:ancient_material` at the Fabled Reforging Table through `FabledReforgingTableTileMixin`, `FabledReforgingMenuMixin`, `FabledResultSlotMixin`, and `FabledAncientReforgingHelper`, leaving `fallen_gems_affixes:fabled_material` behavior intact.
- Roll three deterministic Ancient choices and charge Apotheosis' scaled sigil, material, and single-level XP costs.
- Apply a seven-tier spell rarity table (`RandomizeSpellFunctionMixin`, `SpellRarityDistribution`) with default weights `0.22 / 0.22 / 0.20 / 0.16 / 0.11 / 0.06 / 0.03`, clamped to each spell's valid rarity band.
- Read weights from `config/hollowrealm-tweaks-spell-rarities.json` and fall back to the defaults when the file is missing or invalid.

### Changed
- Gate all four Mixins on installed mod versions and target class SHA-256 fingerprints in `HRTweaksMixinPlugin`.

## [0.3.0] - 2026-11-21

### Added
- Gate `gems/compat/spell_lightning.json` with `forge:mod_loaded("additional_attributes")` when `additional_attributes` is absent.
- Strip the unguarded `additional_attributes:innate_spell/irons_spellbooks/devour` bonus from `gems/compat/hemolith_shard.json` while keeping both `irons_spellbooks` bonuses, so the gem and its extra bonuses register.
- Disable `extra_gem_bonuses/compat/hemolith_shard_leggings.json` with `forge:false` when `traveloptics` no longer provides `traveloptics:assassin`.
- Add `CompatGemPatchTest`.

### Fixed
- Fall back to `LoadingModList` when `ModList` is not populated yet.

## [0.2.1] - 2026-11-19

### Added
- Document every patch and resource fingerprint in `hollowrealm-tweaks-manifest.json`.

### Changed
- Resolve and hash target resources once per JVM in `HollowRealmTweaks.OverrideResolver` instead of on every `AddPackFindersEvent`.
- Set `displayTest` so server-data-only installs do not fail version matching, and widen the Forge range to `[47.4.16, 48)`.

### Fixed
- Check `Files.isRegularFile` before reading an optional resource, removing `NoSuchFileException` warnings.
- Preserve an existing `conditions` array in `GunAffixPatch.addScgunsCondition` instead of replacing it.
- Normalize trailing slashes on `prefix` in `CompatPackResources.listResources`.

## [0.2.0] - 2026-11-19

### Added
- Restore `legendary_monsters:recipes/bottle_of_annihilation.json` (8 bottles) when `legendary_delicacies` shadows it with `minecraft:air`.
- Add `forge:mod_loaded("scguns")` conditions to the four gun attribute affixes in `fallen_gems_affixes` when Scguns is absent and Placebo `8.6.3` is loaded.

## [0.1.0] - 2026-11-16

### Added
- Rewrite the three `neoforge:loot_table_id` conditions in `crittersandcompanions:loot_modifiers/inject_clams.json` to `forge:loot_table_id`, keeping the 10% chance and the original tables.
- Register audited overrides as an in-memory `SERVER_DATA` pack (`hollowrealm_tweaks:compat`) at `TOP` priority, skipping any resource that does not match its SHA-256.
