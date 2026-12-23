---
title: "SpellEngine"
---

## Welcome to the SpellEngine documentation!

:::note
SpellEngine only works with [PaperMC](https://papermc.io/) or its forks. See [Supported Versions](/SpellEngine/supported-versions/).
:::



### Where to start:
- New to SpellEngine? Follow [Getting Started](/SpellEngine/getting-started/): from installing it to your first spell.
- SpellEngine is configured in [YAML](/SpellEngine/yaml-guide/).
- Spell files are files in the plugin folder (`plugins/SpellEngine/`) that start with `spell` and end with `.yml`. You can name your own spell files like that or edit the default spells that are created when you first install SpellEngine - the ones saved in `spells-regular.yml`.
- You can look at the complete [Spell List](/SpellEngine/spell-list/).
- You can follow the [Spell Configuration](/SpellEngine/spell-configuration/) page to find out how to configure spells and what options spells support.
- Learn how to [chain spells here](/SpellEngine/spell-chaining/).
- Reload the plugin using the `/se reload` [command](/SpellEngine/commands/).
- The rest of the documentation is in the sidebar, and the search finds any option.



### Addons:
- [Teams Addon](/SpellEngine/teams-addon/) - teams for spells: friendly fire, allies, join and leave commands, and team conditions.
- [WorldGuard Addon](/SpellEngine/worldguard-addon/) - WorldGuard region flags to allow or block spells.
- [Skript Addon](/SpellEngine/skript-addon/) - spells in Skript: events, casting, teaching, cooldowns, buffs, mana, variables and magic items.



### Statistics and update check:

SpellEngine sends anonymous usage statistics to [bStats](https://bstats.org/plugin/bukkit/SpellEngine/35973): how many servers use SpellEngine, with their SpellEngine, Paper, Minecraft and Java versions, operating system, core count, player count, online mode and country. No player names or other player data. The charts are public. To turn it off, set `enabled: false` in `plugins/bStats/config.yml` (it applies to every plugin using bStats).

It also checks GitHub for a newer release, see [`update-checker`](/SpellEngine/general-configuration/).



### License:

SpellEngine is an independent fork of [MagicSpells](https://github.com/TheComputerGeek2/MagicSpells), created by Nisovin and maintained by TheComputerGeek2, Chronoken, tonythemacaroni, JasperLorelai and their contributors. This documentation is based on the MagicSpells community wiki.

Unless otherwise stated, original documentation, examples, and other written content are dedicated to the public domain under [CC0 1.0](https://wiki.creativecommons.org/wiki/CC0) - you are free to copy, modify, redistribute, and otherwise, without attribution. Content originating from or linking to external projects, websites, other sources, or the source code of SpellEngine itself remains subject to its own copyright and license terms.
