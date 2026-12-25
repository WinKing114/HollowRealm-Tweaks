# HollowRealm Tweaks

<img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/forge_64h.png" alt="Forge" height="44"> <a href="https://www.curseforge.com/minecraft/mc-mods/hollowrealm-tweaks/files"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/available/curseforge_64h.png" alt="Files on CurseForge" height="44"></a>

The Bottle of Annihilation has a working eight-bottle recipe when Legendary Delicacies and Legendary Monsters are installed together. Tweaks also keeps HollowRealm’s reforging, spell-loot and starter-guide adjustments together.

## Loot and crafting

- Use HollowRealm’s seven-tier spell loot distribution with Iron’s Spellbooks and Forbidden Tiers.
- Use Ancient Material at the Fabled Reforging Table to choose from three Ancient rolls at the usual sigil, material and XP costs.
- Keep the Eccentric Tome as your starter guide. The cleanup also removes loose copies of the three covered guides from existing inventories once.

## Installation

Use Minecraft 1.20.1, Forge 47.4.16 to 47.x and Java 17. Install on the server for loot and crafting. Install on clients as well for the Fabled Reforging Table integration. The clam repair is now in HollowRealm Core; the affix and duplicate crit fixes are in Unison. Neither is required to load Tweaks.

On upgrade, this mod no longer removes any guidebooks from player inventories. It suppresses only audited automatic duplicate grants when the new profile and the integrated starter Tome reward can both be verified. Missing or changed pack data leaves the original grants intact. The rarity border is a client-side fallback only; launch with `-Dhollowrealm.tweaks.disableRarityBorder=true` to opt out.

The clam fix moved to HollowRealm Core 2.7.0+ (replace, do not co-install old HollowRealm Fixes); Fallen Gems & Affixes compatibility moved to Unison 0.2.0+. They are optional. The remaining Tweaks license is unchanged; the client tooltip implementation's Core MIT notice is in `LICENSE-core-tooltip`.

For exact-byte recipe tests, point `HR_REAL_LEGENDARY` and `HR_REAL_DELICACIES` at the audited local mod JARs. Production and test inputs are kept separate.

<a href="https://github.com/WinKing114/HollowRealm-Tweaks">Source</a> · <a href="https://github.com/WinKing114/HollowRealm-Tweaks/issues">Report an issue</a> · [Changelog](CHANGELOG.md) · [Technical changelog](docs/CHANGELOG-TECHNICAL.md)

<a href="https://www.paypal.com/donate/?business=dubole114%40gmail.com"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/donate/paypal-singular_64h.png" alt="Support the project on PayPal" height="44"></a>

All rights reserved.
