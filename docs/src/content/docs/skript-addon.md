---
title: "Skript Addon"
---

## Description:

**SpellEngineSkript** (`SpellEngineSkript-<version>.jar`) adds SpellEngine to [Skript](https://github.com/SkriptLang/Skript): scripts can react to spells, cast and teach them, and read or change cooldowns, mana and variables.

It requires SpellEngine and Skript `2.17.2` or newer. It has no configuration. Spells are still made in the SpellEngine configuration, not in scripts.

```text
on spell cast of "fireball":
    if player's world is "spawn":
        cancel event
        send "Not here!" to player

on spell damage:
    if spell target is a zombie:
        set spell damage to spell damage * 2

command /starter:
    trigger:
        teach spell "fireball" to player
        set spell mana of player to max spell mana of player
```



## Spell names:

A spell is named by its internal name (its key in the configuration) or its in-game name, in any case. Where a spell is expected, both `"fireball"` and `spell "fireball"` work.

- A name that is not a spell gives a warning in the console, with the line of the script, when that line runs.
- A spell can be kept in a variable, also over a `/se reload`. It is not saved over a restart: keep its name instead (`"%{_spell}%"`).
- SpellEngine finishes loading just after the scripts: its spells cannot be used in `on load` or `on script load`.



## Events:

Each event takes an optional list of spells: `on spell cast of "fireball" or "heal":`.

| Event | Called when | Can be cancelled |
|:------|:------------|:----------------:|
| `on spell cast` | An entity is about to cast a spell. Not called when it cannot: cooldown, missing reagents, no-magic zone... | Yes, nothing is used up |
| `on spell cast complete` | A spell was cast, at the end of its cast time. Not called when it did nothing, for example without a target. | No |
| `on spell target` | A spell picks an entity as a target. | Yes, that target is not affected |
| `on spell damage` | A spell is about to damage an entity. | No, set the `spell damage` to `0` |
| `on spell learn` | A player is about to learn a spell. | Yes |
| `on spell forget` | A player is about to forget a spell. | Yes |

Spells cast by other spells (subspells) also call these events, except the cast events with the cast mode `direct`.

| In the events | Value |
|:--------------|:------|
| `event-spell` | The spell. Not set in `on spell forget` when a player forgets all their spells at once. |
| `player`, `event-entity` | The caster, or the player who learns or forgets. `player` is not set when the caster is a mob; learn and forget only have `player`. |
| `spell caster` | The caster, in the cast, target and damage events. Not set when nobody casts the spell. |
| `spell target` | The target, in the target and damage events. |
| `spell power` | The power, in the `on spell cast` and `on spell target` events. Can be set, added to and removed from. |
| `spell damage` | The damage before armor, in the damage event. Can be set, added to and removed from. |

The power and the damage cannot be changed after a `wait`.



## Effects:

| Effect | Description |
|:-------|:------------|
| `make %livingentities% cast [spell] %spells% [with power %number%]` | Casts spells, as if the entity did it: the cooldown, the reagents, the cast time and the permissions apply. A targeted spell picks its target where the entity looks. |
| `teach [spell] %spells% to %players%` | Teaches spells. A player who cannot learn one (prerequisites, precluded spell, learn permission) does not learn it. |
| `make %players% forget [spell] %spells%` | Makes players forget spells. |

:::caution
A spell cast from `on spell cast` calls `on spell cast` again. Name the spells of the event (`on spell cast of "fireball":`) and cast another one, or the script never ends.
:::



## Conditions:

| Condition | Description |
|:----------|:------------|
| `%players% know[s] [spell] %spells%` | Whether players know spells, learned or granted by a permission. |
| `%players% (don't\|doesn't) know [spell] %spells%` | The opposite. |



## Expressions:

| Expression | Description | Can be changed |
|:-----------|:------------|:--------------:|
| `spell %strings%` | The spells with these names. As text, a spell is its internal name. | |
| `name of %spell%` | The in-game name of a spell. | |
| `all loaded spells` | All the spells of the server. | |
| `known spells of %players%` | The spells in the spellbook of players, without the helper spells. | |
| `spell cooldown of %spells% for %livingentities%` | The time left before the spell can be cast again. With a spell that has charges, setting it uses a charge, and resetting it gives them all back. | set, add, remove, reset |
| `spell mana of %players%` | The mana. It stays between 0 and the maximum. | set, add, remove |
| `max spell mana of %players%` | The most mana a player can have. A change is not saved: the maximum of the mana rank is back when the player joins again. | set, add, remove |
| `spell variable %string% [of %player%]` | A [variable](/SpellEngine/variables/) or [meta variable](/SpellEngine/meta-variables/): a number, or a text for the string types. Give the player, except for a global variable. Some meta variables cannot be changed. | set, add, remove, reset |



## Examples:

```text
# A shop.
command /buyheal:
    trigger:
        if player knows spell "heal":
            send "You already know %name of spell "heal"%." to player
            stop
        if player's level < 10:
            send "You need 10 levels." to player
            stop
        remove 10 from player's level
        teach spell "heal" to player

# Killing a mob gives mana back and ends a cooldown.
on death of zombie:
    attacker is a player
    add 20 to spell mana of attacker
    reset spell cooldown of "fireball" for attacker

# A boss that casts a spell every 5 seconds.
every 5 seconds:
    loop all zombies:
        if name of loop-entity is "Boss":
            make loop-entity cast "fireball" with power 2

# The spells of a player.
command /myspells:
    trigger:
        loop known spells of player:
            send "- %name of loop-value% (%spell cooldown of loop-value for player%)" to player
```
