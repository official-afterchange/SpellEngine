---
title: "PulserSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/PulserSpell.java)

```yml
spell-class: ".targeted.PulserSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `delayed` - Plays the effect at the pulser's location whenever a pulse happens.
* `blockdestruction` - Plays the effect at the pulser's location when the spell ends.



## Description:

A targeted spell creates a block at the [targeted location](/SpellEngine/spell-configuration/#block-target), which then casts spells.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `block-type` | The [type of block](/SpellEngine/other-data-types/#block-data) the pulser will be. | String | `"diamond_block"` | `true` |
| `check-face` | If the targeted block cannot become the pulser, whether the block above it is tried instead. | Boolean | `true` | `true` |
| `check-plugins` | When a player casts the spell, whether a block place event is called for the pulser, so that protection plugins can refuse it. | Boolean | `true` | `true` |
| `y-offset` | The vertical offset to place the pulser block. | Integer | `0` | `true` |
| `interval` | The time in ticks between each spellcast the pulser makes. | Integer | `30` | `true` |
| `total-pulses` | Defines how many times the pulser should attempt to cast its spells before expiring. | Integer | `5` | `true` |
| `cap-per-entity` | How many pulsers each caster can have at once. Its old name, `cap-per-player`, still works. | Integer | `10` | `false` |
| `max-distance` | The maximum amount of blocks the player can be from their pulser block before it vanishes. | Double | `30` | `true` |
| `unbreakable` | Should the pulser block be unbreakable? | Boolean | `false` | `true` |
| `only-count-on-success` | If true, only successfully cast spells (requiring targets, as an example) will count towards `total-pulses`. Useful in making trap-style spells. | Boolean | `false` | `true` |
| `spell-on-break` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) the pulser should cast if it is broken. | String |  | `false` |
| `spells` | The [sub-spells](/SpellEngine/spell-chaining/#sub-spells) the pulser should cast. Must be able to target a radius or the ground. | String List |  | `false` |
| `str-at-cap` | String message for if the player has the maximum amount of pulsers out already. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You have too many effects at once."` | `true` |



## Example:

```yml
HunterTrap:
    spell-class: ".targeted.PulserSpell"
    cooldown: 12
    range: 3
    total-pulses: 2
    interval: 5
    max-distance: 500
    block-type: gray_carpet
    only-count-on-success: true
    str-modifier-failed: "The trap can only be placed below your feet!"
    str-at-cap: "You can only control 2 traps at once!"
    cap-per-entity: 2
    modifiers:
        - pitch >70 required
    spells:
        - trapAoe

trapAoe:
    spell-class: ".targeted.AreaEffectSpell"
    horizontal-radius: 2
    vertical-radius: 1
    can-target: players,nonplayers
    spells:
        - trapEntomb

trapEntomb:
    spell-class: ".targeted.EntombSpell"
    can-target: players,nonplayers
    block-type: cobweb
    duration: 30
```
