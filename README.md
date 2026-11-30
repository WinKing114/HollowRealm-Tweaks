# HollowRealm Tweaks

<img alt="Minecraft 1.20.1" src="https://img.shields.io/badge/Minecraft-1.20.1-5b9c51?style=flat"> <img alt="Forge 47.x" src="https://img.shields.io/badge/Forge-47.x-5b9c51?style=flat"> <a href="https://github.com/WinKing114/HollowRealm-Tweaks"><img alt="GitHub source" src="https://img.shields.io/badge/GitHub-Source-5b9c51?style=flat"></a> <a href="https://www.curseforge.com/minecraft/mc-mods/hollowrealm-tweaks"><img alt="CurseForge" src="https://img.shields.io/badge/CurseForge-Download-5b9c51?style=flat"></a> <a href="https://www.paypal.com/cgi-bin/webscr?cmd=_donations&amp;business=dubole114@gmail.com"><img alt="PayPal" src="https://img.shields.io/badge/PayPal-Donate-5b9c51?style=flat"></a>

HollowRealm Tweaks is the compatibility layer HollowRealm uses to stop other mods' data files from breaking each other. The pack's mods ship loot conditions, recipes, and affixes that only fail once they are installed together, and this mod repairs those files in memory at load time. It changes no drop rate, recipe, or stat value of its own. It is built for pack makers and server owners; players who join a server running it have nothing to configure.

- **Clam drops**: Critters and Companions ships loot condition IDs Forge 1.20.1 cannot read, so shipwreck clams never drop. The patch rewrites them and leaves the chance alone.
- **Bottle of Annihilation**: Legendary Delicacies shadows Legendary Monsters' recipe with an air output. The patch restores the 8-bottle recipe when that shadow is present.
- **Gun affixes without Scguns**: Four gun attribute affixes fail to decode when Scguns is absent. The patch adds a `mod_loaded("scguns")` condition so Placebo skips them cleanly.
- **Broken compat gems**: `spell_lightning` and `hemolith_shard` expect bonuses from `additional_attributes`, which this pack lacks. The patch gates one and drops the missing bonus from the other.
- **Hemolith leggings**: An extra gem bonus still points at `traveloptics:assassin`, an effect Traveloptics no longer registers. The patch disables that bonus instead of letting the registry throw.
- **Ancient Material at the Fabled Table**: The Fabled Reforging Table only takes Fabled material. The patch accepts `apotheosis:ancient_material`, offers three Ancient choices, and charges Apotheosis' own costs and XP.
- **Scroll rarity**: Iron's rarity table ends at Legendary, so Forbidden Tiers' Mythic and Ancient tiers fall outside it. The patch applies a seven-tier weight table clamped to each spell's band.
- **Starter books**: New players get a Patchouli guide, the Ars Nouveau notebook, and Enigmatic Legacy's Acknowledgment alongside the Eccentric Tome. The patch blocks those three and sweeps them once.

## Installation

Requires Minecraft 1.20.1 and Forge 47.x. Put the jar in `mods/` on the server, and add it to clients as well if you use the Fabled Reforging Table integration, because that patch edits menu code that runs on both sides. Target mods are detected at load, and every patch skips itself when its target is missing, updated, or already fixed. Spell weights come from `config/hollowrealm-tweaks-spell-rarities.json` when that file exists and from the built-in defaults otherwise.

[CurseForge](https://www.curseforge.com/minecraft/mc-mods/hollowrealm-tweaks) · [Changelog](CHANGELOG.md) · [Issues](https://github.com/WinKing114/HollowRealm-Tweaks/issues)

<a href="https://www.paypal.com/cgi-bin/webscr?cmd=_donations&amp;business=dubole114@gmail.com"><img alt="Donate via PayPal" src="https://img.shields.io/badge/PayPal-Donate-5b9c51?style=flat"></a>
