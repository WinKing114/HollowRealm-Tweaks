# HollowRealm Tweaks

<img alt="Minecraft 1.20.1" src="https://img.shields.io/badge/Minecraft-1.20.1-5b9c51?style=flat"> <img alt="Forge 47.x" src="https://img.shields.io/badge/Forge-47.x-5b9c51?style=flat"> <a href="https://github.com/WinKing114/HollowRealm-Tweaks"><img alt="GitHub source" src="https://img.shields.io/badge/GitHub-Source-5b9c51?style=flat"></a> <a href="https://www.curseforge.com/minecraft/mc-mods/hollowrealm-tweaks"><img alt="CurseForge" src="https://img.shields.io/badge/CurseForge-Download-5b9c51?style=flat"></a>

HollowRealm Tweaks is the compatibility layer HollowRealm uses to stop other mods' data files from breaking each other. Every mod in the pack works fine alone. Installed together, their loot conditions, recipes, and affixes start to fail, and this mod repairs those files while the game loads. It changes no drop rate, recipe, or stat value of its own.

It is built for pack makers and server owners. Players who join a server that runs it have nothing to configure.

## What It Fixes

- **Clam drops**: Critters and Companions ships loot conditions in a format Forge 1.20.1 cannot read, so shipwreck clams never dropped. The patch rewrites them at load and leaves the chance alone.
- **Bottle of Annihilation**: Legendary Delicacies replaces Legendary Monsters' recipe with an empty output, so the bottle could not be crafted. The patch puts the eight-bottle recipe back whenever that empty override is there.
- **Gun affixes**: Four gun affixes in Fallen Gems & Affixes failed to load when Scguns was not installed. The patch marks them as Scguns-only, so they are skipped when the gun mod is absent and the other affixes keep their values.
- **Compat gems**: Two gems expect bonuses from a mod this pack does not ship, so they broke on load. The patch disables the one that cannot work and drops only the missing bonus from the other, so both gems register again.
- **Hemolith leggings**: One leggings bonus pointed at an effect Traveloptics no longer provides, which threw while the game was registering content. The patch turns that single bonus off.
- **Ancient Material**: The Fabled Reforging Table only accepted Fabled material. It now takes Ancient Material too, offers three Ancient choices per roll, and charges Apotheosis' own sigil, material, and XP costs.
- **Scroll rarity**: Iron's Spellbooks' rarity table stops at Legendary, so Forbidden Tiers' Mythic and Ancient scrolls had no weights. The patch applies a seven-tier table and keeps each spell inside its own rarity band.
- **Starter books**: New players received a Patchouli guide, the Ars Nouveau notebook, and Enigmatic Legacy's Acknowledgment on top of the Eccentric Tome. The patch blocks those three and clears them once from existing inventories; the Tome, spell books, gear, and curios stay.

## Compatibility & Safety

Requires Minecraft 1.20.1, Forge 47.x, and Java 17. Nothing else is required: every mod this targets is optional.

Each patch checks its target before it runs. If the target mod is missing, updated to a version the patch was not written for, or already fixed, that patch skips itself and leaves everything else alone. The mod repairs files for the running session only and never edits what is on disk.

The data patches and the starter book cleanup run on the server. Add the jar to clients as well if you use the Fabled Reforging Table integration, because that patch edits menu code that runs on both sides. A client without the mod can still join a server that has it.

## Installation

Put the jar in `mods/` on the server. Add it to clients too if you want Ancient Material to work at the Fabled Reforging Table.

Scroll weights come from `config/hollowrealm-tweaks-spell-rarities.json` when that file exists. Without it, the built-in weights apply. No other file needs editing.

## Links

[CurseForge](https://www.curseforge.com/minecraft/mc-mods/hollowrealm-tweaks) · [Changelog](CHANGELOG.md) · [Engineering changelog](docs/CHANGELOG-TECHNICAL.md) · [Issues](https://github.com/WinKing114/HollowRealm-Tweaks/issues)

<a href="https://www.paypal.com/cgi-bin/webscr?cmd=_donations&amp;business=dubole114@gmail.com"><img alt="Donate via PayPal" src="https://img.shields.io/badge/PayPal-Donate-5b9c51?style=flat"></a>
