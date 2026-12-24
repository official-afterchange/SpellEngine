---
title: "EntombSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/EntombSpell.java)

```yml
spell-class: ".targeted.EntombSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `special` - Plays the effect at the center of every block making up the tomb when the tomb is placed.
* `blockdestruction` - Plays the effect at the center of every block making up the tomb when the spell ends.



## Description:

Targeted Spell which entombs the target.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports Expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `block-type` | [Block data](/SpellEngine/other-data-types/#block-data) used for the tomb. | String | `"glass"` | `true` |
| `duration` | Duration of the entomb (in ticks). | Integer | `20` | `true` |
| `power-affects-duration` | Whether the spell's power multiplies the duration. | Boolean | `true` | `true` |
| `allow-breaking` | If the target is allowed to break the tomb. If not, explosions do not break it either. | Boolean | `true` | `false` |
| `close-top-and-bottom` | Determines if the top and bottom of the tomb are open or not. | Boolean | `true` | `true` |
| `check-plugins` | When a player casts the spell, whether a block place event is called for each block, so that protection plugins can refuse it. Refused blocks are left out. | Boolean | `true` | `true` |
| `block-destroy-message` | Message to send when someone tries to break the entomb. | String |  | `false` |



## Example:

```yml
Entomb: 
    spell-class: ".targeted.EntombSpell"
    name: Entomb
    cast-item: stick
    cooldown: 20
    allow-breaking: false
    block-type: stone
    duration: 120
    str-cast-target: "%a has entombed you."
```
