---
title: "TargetedMultiSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/TargetedMultiSpell.java)

> This spell extends its options from [Instant Spell](/SpellEngine/instant-spell/).
```yml
spell-class: ".TargetedMultiSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `true` |
| `entity_from_location` | `true` |



## Description:

Like the [`MultiSpell`](/SpellEngine/multispell/), this spell can cast multiple sub-spells, while keeping information about initial targets. By default, when cast without being passed targets, it targets the location on the caster's line of sight, but it can be configured otherwise.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `spells` | A list of [sub-spells](/SpellEngine/spell-chaining/#sub-spells) to cast, in order. You can delay spells individually using sub-spell cast modes, or alternatively you can also list `DELAY <delayInTicks>` to delay all subsequent spells by the specified delay. | String List |  | `false` |
| `y-offset` | Modifies the height of the targeted location | Float | `0` | `true` |
| `point-blank` | When `true`, the spell will be cast on the caster's location. When `false`, the spell will be cast on the [targeted block](/SpellEngine/spell-configuration/#block-target). | Boolean | `false` | `true` |
| `pass-targeting` | When `false`, sub-spells will recheck their individual `can-target` lists. | Boolean | `false` | `true` |
| `stop-on-fail` | When `true`, the spell will stop executing spells if one of them fails. | Boolean | `true` | `true` |
| `stop-on-success` | When `true`, stops sub-spell processing when a sub-spell successfully casts. | Boolean | `false` | `true` |
| `require-entity-target` | Whether this spell requires the caster to target an entity. | Boolean | `false` | `true` |
| `cast-random-spell-instead` | Casts a random spell from the list instead of casting all the spells. | Boolean | `false` | `true` |



## Example:

```yml
smite:
    spell-class: ".TargetedMultiSpell"
    cooldown: 10
    cost:
        - mana 5
    str-cost: 5 mana
    stop-on-fail: false
    require-entity-target: false
    spells:
        - lightning
        - DELAY 10
        - lightning
        - DELAY 10
        - lightning
```
