---
title: "WindGlideSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/WindglideSpell.java)

```yml
spell-class: ".buff.WindglideSpell"
```



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `special` - Plays the effect at the caster's location on `interval`.



## Targeting:

This spell can be cast by/on all living entities.



## Description:

Elytra flight without visible elytra.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment on `interval`.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports Expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `spell` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to be casted | String |  | `false` |
| `collision-spell` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to be casted when the caster collides with a block | String |  | `false` |
| `block-collision-dmg` | Should damage on block collision be disabled? | Boolean | `true` | `true` |
| `cancel-on-collision` | Should the spell be cancelled on block collision? | Boolean | `false` | `true` |
| `velocity` | How fast the player moves | Double | `20` | `true` |
| `constant-velocity` | Defines expression evaluation behaviour. | Boolean | `true` | `true` |
| `height` | Whether or not the player sinks or rises | Double | `0` | `true` |
| `constant-height` | Defines expression evaluation behaviour. | Boolean | `true` | `true` |
| `interval` | How many ticks until the spell and velocity is executed | Integer | `4` | `false` |



## Example:

```yml
Windglide:
    spell-class: ".buff.WindglideSpell"
    duration: 20
    block-collision-dmg: true
    cancel-on-collision: true
    velocity: 10
    height: 0
    #spell: targetedspell1
    #collision-spell: targetedspell2
```
