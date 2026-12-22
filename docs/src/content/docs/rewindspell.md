---
title: "RewindSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/RewindSpell.java)

```yml
spell-class: ".targeted.RewindSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `delayed` - Plays the effect at every saved target's location when the rewind happens.
* `special` - Plays the effect at every saved target's location, every `special-effect-interval`.



## Description:

A targeted spell that rewinds the targeted entity in time after a set delay.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `tick-interval` | Interval between saving location (in ticks). | Integer | `4` | `true` |
| `start-duration` | Duration of saving the locations (in ticks). | Integer | `200` | `true` |
| `rewind-interval` | Interval between rewinding to the locations (in ticks). | Integer | `2` | `true` |
| `special-effect-interval` | Interval between playing `special` effects. Note that this interval is every `tick-interval * special-effect-interval` ticks. | Integer | `5` | `true` |
| `delayed-effect-interval` | Interval between playing `delayed` effects. Note that this interval is every `rewind-interval * delayed-effect-interval` ticks. | Integer | `5` | `true` |
| `rewind-mana` | Should the spell rewind mana? | Boolean | `false` | `true` |
| `rewind-health` | Should the spell rewind health? | Boolean | `true` | `true` |
| `allow-force-rewind` | If the spell is cast while an instance of the spell is active, the spell will force a rewind. If you need to rewind multiple entities at once, switch this off. | Boolean | `true` | `true` |
| `spell-on-rewind` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast once the rewind begins. | String |  | `false` |



## Example:

```yml
rewind:
    spell-class: ".targeted.RewindSpell"
    target-self: true
    tick-interval: 4
    start-duration: 200
    rewind-interval: 2
    special-effect-interval: 4
    delayed-effect-interval: 4
    effects:
        eff1:
            position: special
            effect: particles
            particle-name: REDSTONE
            color: FFFF00
            horiz-spread: 0.1
            vert-spread: 0.1
            size: 1
            count: 5
        eff2:
            position: delayed
            effect: particles
            particle-name: REDSTONE
            color: FF00FF
            horiz-spread: 0.1
            vert-spread: 0.1
            size: 1
            count: 5
```
