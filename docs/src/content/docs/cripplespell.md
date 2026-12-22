---
title: "CrippleSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/CrippleSpell.java)

```yml
spell-class: ".targeted.CrippleSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that prevents the target from moving. It's a [`PotionEffectSpell`](/SpellEngine/potioneffectspell/) with fewer lines and specifically for slowness effect.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `effect-strength` | Amplifier of the Slowness effect. | Integer | `5` |
| `effect-duration` | Duration of the Slowness effect, in ticks. | Integer | `100` |
| `portal-cooldown-ticks` | The number of ticks to set the target entity's portal cooldown to. This will not be used if it is less than the target's existing portal cooldown. | Integer | `100` |
| `use-slowness-effect` | When set to true, the target will receive a slowness effect. | Boolean | `true` |
| `apply-portal-cooldown` | When set to true, this spell will set the portal cooldown field of the target, if the duration of the new cooldown is longer than the existing cooldown. | Boolean | `false` |
| `power-affects-duration` | Whether the spell's power multiplies the effect duration. | Boolean | `true` |
| `power-affects-portal-cooldown` | Whether the spell's power multiplies the portal cooldown. | Boolean | `true` |



### Example:

```yml
cripple:
    spell-class: ".targeted.CrippleSpell"
    description: Slow down a targeted enemy.
    cast-item: bone
    cooldown: 15
    range: 20
    effect-strength: 5
    effect-duration: 100
    can-target: players,nonplayers
    cost:
        - mana 10
    str-cost: 10 mana
```
