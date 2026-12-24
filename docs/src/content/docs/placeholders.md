---
title: "Placeholders"
---

## Description:

With [PlaceholderAPI](https://placeholderapi.com/) installed, SpellEngine gives it placeholders. The plugins that read them (scoreboards, tab lists, menus, holograms, chat...) can then show the mana, the cooldowns or the variables of a player.

There is nothing to download with `/papi ecloud`, and nothing to configure. To test one in game: `/papi parse me %spellengine_mana%`.

:::note
This page is about showing SpellEngine values in other plugins. To use the placeholders of other plugins in your spells, see [expressions](/SpellEngine/expression/#placeholders).
:::



## List:

`<spell>` is the internal name of a spell (such as `fireball`).

| Placeholder | Value |
|:------------|:------|
| `%spellengine_mana%` | Mana of the player. |
| `%spellengine_mana_max%` | Max mana of the player. |
| `%spellengine_mana_percent%` | Mana of the player, from `0` to `100`. |
| `%spellengine_mana_regen%` | Mana the player gets back at each regeneration. |
| `%spellengine_selected_spell%` | Name of the spell selected on the item in the main hand. Empty without one. |
| `%spellengine_selected_spell_cooldown%` | Seconds left on the cooldown of that spell. Empty without one. |
| `%spellengine_cooldown_<spell>%` | Seconds left before the player can cast the spell again, `0` when it is ready. |
| `%spellengine_charges_<spell>%` | [Charges](/SpellEngine/spell-configuration/) the player has left. |
| `%spellengine_charges_max_<spell>%` | Charges of the spell, `0` when it has none. |
| `%spellengine_has_spell_<spell>%` | `yes` if the player knows the spell, else `no`. |
| `%spellengine_buff_active_<spell>%` | `yes` if the [buff](/SpellEngine/buff-spell/) is active on the player, else `no`. |
| `%spellengine_buff_time_<spell>%` | Seconds left on the buff, `0` when it is not active or has no end. |
| `%spellengine_variable_<variable>%` | Value of a [variable](/SpellEngine/variables/), also a [meta variable](/SpellEngine/meta-variables/). |

- The mana placeholders are empty when the [mana system](/SpellEngine/mana-configuration/) is turned off.
- The placeholders are about online players. Only global variables have a value without a player.
- A placeholder shown as it is written (`%spellengine_cooldown_firebal%`) has a mistake in it, often an unknown spell or variable.



## Decimals:

Add `,` and a number from `0` to `9` to choose the decimals of the cooldowns, the time of the buffs and the variables:

| Placeholder | Example |
|:------------|:--------|
| `%spellengine_cooldown_fireball%` | `3.5` |
| `%spellengine_cooldown_fireball,0%` | `4` |
| `%spellengine_variable_kills,0%` | `12` |

Times have one decimal by default, and are rounded up: `0` always means that the time is over.
