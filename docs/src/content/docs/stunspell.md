---
title: "StunSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/StunSpell.java)

```yml
spell-class: ".targeted.StunSpell"
```



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* [`orbit`](/SpellEngine/spell-effects/#orbit-position-specific-options) - Plays the effect on the target's location while the stun is active.
* [`buff`](/SpellEngine/spell-effects/#buff-position-specific-options) - Same as above.
* [`buffeffectlib`](/SpellEngine/spell-effects/#buff-position-specific-options) - Same as above, but it's highly recommended to be used for a position with EffectLib effects.



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that stuns the target both from moving and looking around.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports Expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `duration` | Duration of the stun defined in server ticks. | Integer | `200` | `true` |
| `power-affects-duration` | Whether the spell's power multiplies the duration. | Boolean | `true` | `true` |
| `stun-monitor` | Defines if the stun spell should stun the target's monitor movement. | Boolean | `true` | `true` |
| `stun-body` | Defines if the stun spell should stun the target's body movement. | Boolean | `true` | `true` |
| `use-target-location` | Defines whether the target should be teleported to the location they were at when they were targeted (true) or if the location they moved from (false). | Boolean | `true` | `true` |



## Example:

```yml
stun:
    spell-class: ".targeted.StunSpell"
    cast-item: stick
    duration: 120
    str-cast-target: "%a has stunned you."
    str-cast-self: "You have stunned %t."
```
