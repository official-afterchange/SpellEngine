---
title: "PotionEffectSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/PotionEffectSpell.java)

```yml
spell-class: ".targeted.PotionEffectSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that applies a potion effect to a target or the caster.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `targeted` | By default this spell targets the caster. Set to true to make it target the targeted entity. | Boolean | `false` | `true` |
| `override` | Override existing effect type. | Boolean | `false` | `true` |
| `power-affects-duration` | Whether spell power should affect the duration. Its old name, `spell-power-affects-duration`, still works. | Boolean | `true` | `false` |
| `power-affects-strength` | Whether spell power should affect the potion strength. Its old name, `spell-power-affects-strength`, still works. | Boolean | `true` | `false` |


### Potion Effect Options:

#### Variant 1:

In this variant only one potion effect can be applied.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `type` | The type of potion to use. List of potion effects can be found [here](/SpellEngine/registry/#potion-effect-type) | String | `"speed"` | `true` |
| `duration` | Defines duration in server ticks. **Since `1.19.4`** you can use `-1` for an infinite duration. | Integer | `0` | `true` |
| `strength` | The level of potion to apply. This starts at 0, meaning `strength: 0` will give a level 1 potion effect. `strength: 1` will apply level 2, and so on. | Integer | `0` | `true` |
| `hidden` | Makes the potion swirls invisible if turned on. | Boolean | `false` | `true` |
| `ambient` | Makes the potion swirls more translucent if turned on. | Boolean | `false` | `true` |
| `icon` | Whether the effect shows its icon to the player. | Boolean | `true` | `true` |

Example:
```yml
Potion:
    spell-class: ".targeted.PotionEffectSpell"
    type: speed
    duration: 80
    strength: 1
    can-target: caster
    ambient: false
    hidden: true
```


#### Variant 2:

You can alternatively provide a [Potion Effect List](/SpellEngine/potion-effect-list/) under `potion-effects`.
