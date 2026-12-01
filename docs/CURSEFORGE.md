<!-- 自动生成：正本是同目录的 CURSEFORGE.html，改文案请改 HTML 再跑
     python tools/cf_html_to_md.py 重新生成本文件。不要手改这里。 -->

**A compatibility layer for a Minecraft 1.20.1 Forge modpack.** The mods in a large pack each work fine alone. Installed together, their data files start to disagree, and things like clam drops, a crafting recipe, or a gem bonus quietly stop working. This mod repairs those files while the game loads, and puts every drop rate, recipe, and stat value back where the original mod left it.

It is built for pack makers and server owners. Players who join a server that runs it have nothing to configure.

## What It Does

Installing this mod does not change what your game contains. It reads the data files the other mods ship, corrects the entries that cannot load in this combination, and serves the corrected copies for that session only. Your `mods` folder and the original files are never edited, and no value is tuned along the way.

- **Clam drops**: Critters and Companions ships loot conditions in a format Forge 1.20.1 cannot read, so shipwreck clams never dropped. They drop again, at the same chance and from the same tables.
- **Bottle of Annihilation**: Legendary Delicacies replaces Legendary Monsters' recipe with an empty output, so the bottle could not be crafted. The eight-bottle recipe comes back whenever that empty override is present.
- **Gun affixes**: Four gun affixes in Fallen Gems & Affixes failed to load when Scguns was not installed. They are marked as Scguns-only now, so they are skipped without Scguns and the other affixes keep their values.
- **Compat gems**: Two gems expect bonuses from a mod this pack does not ship, so they broke on load. The one that cannot work is disabled, the other loses only the missing bonus, and both gems register again.
- **Hemolith leggings**: One leggings bonus pointed at an effect Traveloptics no longer provides, which threw while the game was registering content. That single bonus is off now.
- **Ancient Material**: The Fabled Reforging Table only accepted Fabled material. It takes Ancient Material too, offers three Ancient choices per roll, and charges the same sigil, material, and single-level XP as Apotheosis' own reforging menu.
- **Scroll rarity**: Iron's Spellbooks' rarity table stops at Legendary, so Forbidden Tiers' Mythic and Ancient scrolls had no weights. A seven-tier table applies instead, and each spell stays inside its own rarity band.
- **Starter books**: New players received a Patchouli guide, the Ars Nouveau notebook, and Enigmatic Legacy's Acknowledgment on top of the Eccentric Tome. Those three are blocked now and swept once from existing inventories; the Tome, spell books, gear, and curios stay.

## Compatibility & Safety

Every target mod is optional. Before a patch runs, it checks that its target is installed and still in the shape the patch was written for. When the target mod is missing, updated, or already fixed, that patch skips itself and touches nothing else. Nothing is required beyond Forge and Minecraft.

The data patches and the starter book cleanup run on the server. Add the jar to clients as well if you use the Fabled Reforging Table integration, because that patch edits menu code that runs on both sides. A client without the mod can still join a server that has it.

## Installation

Put the jar in `mods/` on the server. Add it to clients too if you want Ancient Material to work at the Fabled Reforging Table. No other setup is needed: the fixes apply at load and there is nothing to enable in game.

Scroll weights are optional. Drop `config/hollowrealm-tweaks-spell-rarities.json` in place to set your own; without that file the built-in weights apply.

## Links

Changelog and source: [github.com/WinKing114/HollowRealm-Tweaks](https://github.com/WinKing114/HollowRealm-Tweaks). Downloads and version history: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hollowrealm-tweaks/files). If a mod update breaks something this page says is fixed, open an issue with your `latest.log` and the mod versions you run.

Crash-level code fixes for the same pack live in [HollowRealm Fixes](https://www.curseforge.com/minecraft/mc-mods/hollowrealm-fixes).

## License & Credits

**All Rights Reserved.** Independent third-party compatibility project, not affiliated with the authors of the target mods. Builds contain no upstream mod code or assets.
