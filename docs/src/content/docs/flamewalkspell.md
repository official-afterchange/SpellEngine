---
title: "FlamewalkSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/FlamewalkSpell.java)

```yml
spell-class: ".buff.FlamewalkSpell"
```



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `delayed` - Plays the effect at the caster's location every `tick-interval`.



## Targeting:

This spell can be cast by/on all living entities.



## Description:

A buff spell that lights nearby targets on fire.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment on `tick-interval`.



## Configuration:

* This spell supports [Spell Filter](/SpellEngine/spell-filter/#config) options.
* Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `radius` | The area of effect to light things on fire from. | Double | `8` | `true` |
| `constant-radius` | Defines expression evaluation behaviour. | Boolean | `true` | `true` |
| `fire-ticks` | How long the fire should last, in ticks. | Integer | `80` | `true` |
| `constant-fire-ticks` | Defines expression evaluation behaviour. | Boolean | `true` | `true` |
| `tick-interval` | How often to set new fires. | Integer | `100` | `false` |
| `check-plugins` | Whether to check that other plugins (such as protection plugins) allow the caster to damage each target before setting it on fire. | Boolean | `true` | `true` |
| `power-affects-fire-ticks` | Whether the spell's power multiplies the fire ticks. | Boolean | `true` | `true` |



## Example:

```yml
Flamewalk:
    spell-class: ".buff.FlamewalkSpell"
    radius: 8
    fire-ticks: 80
    tick-interval: 100
```
