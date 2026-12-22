---
title: "ChainSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/ChainSpell.java)

```yml
spell-class: ".targeted.ChainSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `true` |



## Description:

A targeted spell that will bounce from target to target.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `spell` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast on each target. | String | `"heal"` | `false` |
| `bounces` | Number of targets the spell reaches, the first one included: `3` casts the spell on the target and bounces twice. | Integer | `3` | `true` |
| `interval` | The interval between bounces, in server ticks. | Integer | `10` | `true` |
| `bounce-range` | How far to look for a bounce target. | Double | `8` | `true` |



## Example:

```yml
firechain:
    spell-class: ".targeted.ChainSpell"
    spell: pain
    bounces: 5
    bounce-range: 30
    interval: 10
    target-players: false
    target-non-players: true
    effects:
        eff1:
            position: line
            effect: particles
            particle-name: REDSTONE
            horiz-spread: 0.1
            vert-spread: 0.1
            color: FF0000
            count: 25
```
