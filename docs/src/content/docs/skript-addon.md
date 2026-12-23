---
title: "Skript Addon"
---

## Description:

**SpellEngineSkript** (`SpellEngineSkript-<version>.jar`) adds SpellEngine to [Skript](https://github.com/SkriptLang/Skript): scripts can react to spells, cast and teach them, and use cooldowns, buffs, mana, variables and magic items.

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
- SpellEngine finishes loading just after the scripts: its spells cannot be used in `on load` or `on script load`. Use `on spellengine load`, which is also called at each `/se reload`.



## Events:

The events about a spell take an optional list of spells: `on spell cast of "fireball" or "heal":`.

| Event | Called when | Can be cancelled |
|:------|:------------|:----------------:|
| `on spell cast` | An entity is about to cast a spell. Not called when it cannot: cooldown, missing reagents, no-magic zone... | Yes, nothing is used up |
| `on spell cast complete` | A spell was cast, at the end of its cast time. Not called when it did nothing, for example without a target. | No |
| `on spell target` | A spell picks an entity as a target. | Yes, that target is not affected |
| `on spell target location` | A spell picks a location as a target. | Yes, the spell does nothing there |
| `on spell damage` | A spell is about to damage an entity. | No, set the `spell damage` to `0` |
| `on spell learn` | A player is about to learn a spell. | Yes |
| `on spell forget` | A player is about to forget a spell. | Yes |
| `on spell select` | A player is about to select another spell on their cast item. | Yes |
| `on spell buff start` | An entity gets a buff spell. | No |
| `on spell buff end` | An entity loses a buff spell, whatever the reason. | No |
| `on spell mana change` | The mana of a player is about to change, also when it regenerates. Takes no spells. | No, set the `new spell mana` |
| `on spellengine load` | SpellEngine has loaded its spells. Takes no spells. | No |

Spells cast by other spells (subspells) also call these events, except the cast events with the cast mode `direct`.

| In the events | Value |
|:--------------|:------|
| `event-spell` | The spell. Not set in `on spell forget` when a player forgets all their spells at once, and in `on spell select` when they select none. |
| `player`, `event-entity` | The caster, the entity with the buff in the buff events, or the player who learns, forgets or has the mana. `player` is not set when it is a mob. The learn, forget and mana events only have `player`. |
| `spell caster` | The caster, in the cast, target, damage and buff events. Not set when nobody casts the spell. |
| `spell target` | The target, in the target and damage events. |
| `spell target location` | The location, in the target location event. Can be set. |
| `spell power` | The power, in the `on spell cast` and target events. Can be changed. |
| `spell damage` | The damage before armor, in the damage event. Can be changed. |
| `spell cast time`, `spell cast cooldown` | The cast time and the cooldown the spell will start, in `on spell cast`. Can be changed. |
| `spell mana cost` | The mana the spell will use, in `on spell cast`. Can be changed: if the caster does not have enough, the spell is not cast. |
| `spell arguments` | The arguments the spell was cast with, in the cast and target events. |
| `old spell mana`, `new spell mana` | The mana before and after, in the mana event. The new one can be changed. |
| `spell mana change reason` | `"regen"`, `"spell cost"`, `"potion"` or `"other"`, in the mana event. |

"Can be changed" means set, added to and removed from. It is not possible after a `wait`.



## Effects:

| Effect | Description |
|:-------|:------------|
| `make %livingentities% cast [spell] %spells%` | Casts spells, as if the entity did it: the cooldown, the reagents, the cast time and the permissions apply. A targeted spell picks its target where the entity looks. |
| `make %livingentities% cast [spell] %spells% at %entity/location%` | The same, at this target. The range, the line of sight and the target options of the spell are not checked, and there is no cast time. |
| `cast [spell] %spells% at %entity/location%` | Casts spells at a target, without a caster: no cooldown, no reagents, and no cast or target event. |
| `teach [spell] %spells% to %players%` | Teaches spells. A player who cannot learn one (prerequisites, precluded spell, learn permission) does not learn it. |
| `make %players% forget [spell] %spells%` | Makes players forget spells. |

The cast effects can end with `with power %number%`, then `with arguments %strings%`. `at` can also be written `on`. A spell that cannot be cast at an entity is cast at its location, if it can.

:::caution
A spell cast from `on spell cast` calls `on spell cast` again. Name the spells of the event (`on spell cast of "fireball":`) and cast another one, or the script never ends.
:::



## Conditions:

| Condition | Description |
|:----------|:------------|
| `%players% know[s] [spell] %spells%` | Whether players know spells, learned or granted by a permission. |
| `%livingentities% (has\|have) [the] spell buff %spells%` | Whether buff spells are active on entities. |

The opposites are `don't know` or `doesn't know`, and `don't have` or `doesn't have`.



## Expressions:

| Expression | Description | Can be changed |
|:-----------|:------------|:--------------:|
| `spell %strings%` | The spells with these names. As text, a spell is its internal name. | |
| `name of %spell%` | The in-game name of a spell. | |
| `spell description of %spells%`, `spell tags of %spells%` | The [`description` and `tags`](/SpellEngine/spell-configuration/) of spells. | |
| `all loaded spells` | All the spells of the server. | |
| `spells tagged %strings%` | The spells with any of these tags. | |
| `known spells of %players%` | The spells in the spellbook of players, without the helper spells. | |
| `selected spell of %players%` | The spell selected on the item in the main hand. Not set when the item casts nothing. | |
| `spell buffs of %livingentities%` | The active buff spells. Removing one or clearing them turns them off. To add one, cast it on the entity. | remove, clear |
| `spell buff time of %spells% on %livingentities%` | The time left before a buff ends. Not set without the buff, `0 seconds` when it has no time limit. | |
| `magic item %strings%` | The [magic items](/SpellEngine/magic-items/) with these names. | |
| `spell cooldown of %spells% for %livingentities%` | The time left before the spell can be cast again. With a spell that has charges, setting it uses a charge, and resetting it gives them all back. | set, add, remove, reset |
| `spell mana of %players%` | The mana. It stays between 0 and the maximum. | set, add, remove |
| `max spell mana of %players%` | The most mana a player can have. A change is lost at a restart, at a `/se reload`, and when the mana rank of the player changes. | set, add, remove |
| `spell mana regen of %players%` | The mana regained at each regeneration, which can be negative. Lost like the maximum. | set, add, remove |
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
            make loop-entity cast "fireball" at nearest player to loop-entity with power 2

# VIP players cast faster, for more mana.
on spell cast of "fireball":
    if player has permission "vip":
        set spell cast cooldown to 3 seconds
        add 10 to spell mana cost

# The mana bar of a script.
on spell mana change:
    send action bar "Mana: %new spell mana%/%max spell mana of player%" to player

# A wand that only works with a shield.
on right click with stick:
    if player's tool is magic item "wand":
        if player doesn't have spell buff "shield":
            make player cast "shield"

# A trap.
on step on stone pressure plate:
    cast spell "explosion" at event-block's location

# The spells of a player.
command /myspells:
    trigger:
        loop known spells of player:
            send "- %name of loop-value% (%spell cooldown of loop-value for player%)" to player
```
