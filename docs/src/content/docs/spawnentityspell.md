---
title: "SpawnEntitySpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/SpawnEntitySpell.java)

```yml
spell-class: ".targeted.SpawnEntitySpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `true` |



## Description:

Spawns an entity at the [targeted block](/SpellEngine/spell-configuration/#block-target).



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `entity` | The entity spawned. | [Entity Data](/SpellEngine/entity-data/) config section |  | `true` |
| `main-hand` | Item held in the entity's main hand. | [Magic Item String](/SpellEngine/magic-item-string/) | `air` | `false` |
| `off-hand` | Item held in the entity's off hand. | [Magic Item String](/SpellEngine/magic-item-string/) | `air` | `false` |
| `helmet` | Helmet worn by the entity. | [Magic Item String](/SpellEngine/magic-item-string/) | `air` | `false` |
| `chestplate` | Chestplate worn by the entity. | [Magic Item String](/SpellEngine/magic-item-string/) | `air` | `false` |
| `leggings` | Leggings worn by the entity. | [Magic Item String](/SpellEngine/magic-item-string/) | `air` | `false` |
| `boots` | Boots worn by the entity. | [Magic Item String](/SpellEngine/magic-item-string/) | `air` | `false` |
| `main-hand-drop-chance` | Chance, from `0` to `1`, that the main hand item drops when the entity dies. | Float | `0` | `true` |
| `off-hand-drop-chance` | Chance, from `0` to `1`, that the off hand item drops when the entity dies. | Float | `0` | `true` |
| `helmet-drop-chance` | Chance, from `0` to `1`, that the helmet drops when the entity dies. | Float | `0` | `true` |
| `chestplate-drop-chance` | Chance, from `0` to `1`, that the chestplate drops when the entity dies. | Float | `0` | `true` |
| `leggings-drop-chance` | Chance, from `0` to `1`, that the leggings drop when the entity dies. | Float | `0` | `true` |
| `boots-drop-chance` | Chance, from `0` to `1`, that the boots drop when the entity dies. | Float | `0` | `true` |
| `y-offset` | Modifies mob's spawn height location. | Float | `0.1` | `true` |
| `duration` | Duration of the mob (in ticks). | Integer | `0` | `true` |
| `fire-ticks` | Amount of fire ticks applied to the mob. | Integer | `0` | `true` |
| `target-interval` | Every how many ticks the mob picks a random valid target within `target-range`. `-1` or less turns this off. | Integer | `-1` | `true` |
| `target-range` | Range in which the mob looks for targets every `target-interval`. | Double | `20` | `true` |
| `retarget-range` | When the mob's target dies, range in which it looks for a new target. | Double | `50` | `true` |
| `location` | Location where the mob should be spawned. May be: `casteroffset:<y>`, `offset:<y>`, `caster`, `target`, `focus` (for a target location spell, the location will be the target), or `random` (will spawn the mob randomly in a radius determined by spell power). | String | `target` | `true` |
| `nameplate-text` | Custom name shown above the entity. | [Rich Text](/SpellEngine/expression/#rich-text) |  | `true` |
| `set-owner` | Whether the caster becomes the owner of a tamed entity it spawns (`tamed: true` in its entity data). | Boolean | `true` | `true` |
| `no-ai` | Whether the entity's AI is turned off. Unlike `remove-ai`, it ignores `add-look-at-player-ai`. | Boolean | `false` |
| `gravity` | Defines if the mob should obey gravity. | Boolean | `true` | `true` |
| `remove-ai` | Defines if the mob's ai be removed on spawn. | Boolean | `false` | `true` |
| `invulnerable` | When true, makes the entity invulnerable to all kinds of damage. | Boolean | `false` | `true` |
| `remove-mob` | Removes the mob after a SpellEngine reload. | Boolean | `true` | `true` |
| `use-caster-name` | Whether the entity is named after the caster. Overrides `nameplate-text`. | Boolean | `false` | `true` |
| `center-location` | Centers the spawn location for the entity. | Boolean | `true` | `true` |
| `add-look-at-player-ai` | Adds mob goal where the mob constantly looks at players. Requires `remove-ai`. | Boolean | `false` | `true` |
| `allow-spawn-in-midair` | With a `random` location, whether the entity can spawn in the air instead of on the ground below. | Boolean | `false` | `true` |
| `cancel-attack` | Determines whether or not the attacks done by a spawned entity are canceled when `attack-spell` is specified. | Boolean | `true` | `true` |
| `attack-spell` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) which is casted when the mob attacks. | String |  | `false` |
| `spell-on-spawn` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) which is cast on spawn with the entity or its location as the target if applicable. | String |  | `false` |
| `spell-on-death` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast on the spawned entity when it dies. | String | | `false` |
| `spell-on-target` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) on the target of the spawned entity when it changes targets. | String | | `false` |
| `attributes` | [Attributes](/SpellEngine/attributes/) for the mob. |  |  | `false` |
| `potion-effects` | Potion effect list for the mob. Each follows format `potion duration strength ambient`.<br>- `potion`: potion type<br>- `duration`: integer duration in server ticks (600 if unspecified)<br>- `strength`: integer (0 if unspecified)<br>- `ambient`: write `ambient` for ambient particles (false if unspecified) | String List |  | `false` |



## Example:

```yml
Summon-Wolf:
    spell-class: ".targeted.SpawnEntitySpell"
    cooldown: 60
    location: caster
    entity:
        entity: wolf
        tamed: true
        color: blue
```
