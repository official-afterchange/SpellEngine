---
title: "SpawnTntSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/SpawnTntSpell.java)

```yml
spell-class: ".targeted.SpawnTntSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `projectile` - Plays the effect at the TNT's position.
* `casterprojectile` - Plays the effect from the caster towards the projectile's location.
* `blockdestruction` - Plays the effect on every block destroyed by the TNT.



## Description:

A targeted spell that spawns TNT at the [targeted location](/SpellEngine/spell-configuration/#block-target).



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `fuse` | Fuse time (in ticks). | Integer | `20` | `true` |
| `velocity` | Velocity of the TNT. | Float | `0` | `true` |
| `up-velocity` | Up velocity of the tnt. | Float | `0` | `true` |
| `cancel-gravity` | Defines if the tnt should cancel gravity. | Boolean | `false` | `true` |
| `cancel-explosion` | Defines if the tnt should cancel its explosion. | Boolean | `false` | `true` |
| `prevent-block-damage` | Defines if block damage should be prevented. | Boolean | `false` | `true` |
| `spell` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast at the TNT's explode location. | String |  | `false` |



## Example:

```yml
tnt:
    spell-class: ".targeted.SpawnTntSpell"
    range: 20
    fuse: 40
    velocity: 0
    prevent-block-damage: true
```
