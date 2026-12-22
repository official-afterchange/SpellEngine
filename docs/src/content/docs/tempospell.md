---
title: "TempoSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/TempoSpell.java)

```yml
spell-class: ".targeted.TempoSpell"
```



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* [`buff`](/SpellEngine/spell-effects/#buff-position-specific-options) - Plays the effect on the target while its tempo is changed.
* [`buffeffectlib`](/SpellEngine/spell-effects/#buff-position-specific-options) - Same as above, but it's highly recommended to be used for a position with EffectLib effects.



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that changes the target's tempo for a while: with multipliers below `1` it walks slower and its jumps play in slow motion, above `1` it runs faster and its jumps play in fast motion. Since `1.0-Beta-9.1`.

- **Movement**: the `movement_speed` attribute is multiplied by `speed-multiplier`.
- **Jumps**: `jump_strength` is multiplied by `jump-multiplier` and `gravity` by its square, so a jump keeps its height but takes longer (below `1`, slow motion) or shorter (above `1`, fast motion). Falls follow the same tempo. With `0`, the target cannot jump and gravity is not changed.
- **Attacks**: a player's `attack_speed` is multiplied by `attack-speed-multiplier`, so their attacks recharge slower or faster. Mobs keep their attack rhythm.
- **Camera**: not changed. The client turns it from the mouse, so a plugin can only pull it back after the fact, which shakes the view.

The attribute changes are transient modifiers: they are never saved with the entity, so the change never stays after a logout, a restart or a crash. Casting the spell again on the same target starts it over with the new values. Different `TempoSpell` spells multiply each other.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports Expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `duration` | Duration of the change, in ticks. | Integer | `100` | `true` |
| `speed-multiplier` | Multiplies the movement speed: below `1` slower, above `1` faster. `1` does not change it. | Double | `0.4` | `true` |
| `jump-multiplier` | Tempo of the jumps (same height): jump strength times this value, gravity times its square. Below `1` slow motion, above `1` fast motion, `1` unchanged, `0` prevents jumping. | Double | `0.5` | `true` |
| `attack-speed-multiplier` | Multiplies how fast a player's attacks recharge: below `1` slower, above `1` faster. `1` does not change it. Mobs keep their attack rhythm. | Double | `1` | `true` |
| `power-affects-duration` | Whether the spell's power multiplies the duration. | Boolean | `true` | `true` |



## Example:

```yml
slow:
    spell-class: ".targeted.TempoSpell"
    range: 20
    can-target: [players, nonplayers]
    duration: 100
    speed-multiplier: 0.35
    jump-multiplier: 0.5
    effects:
        cloud:
            position: buff
            effect: particles
            particle-name: dust
            color: 6A7DB0
            count: 4
            horiz-spread: 0.4
            vert-spread: 0.6
            height-offset: 1
            effect-interval: 4
```

Sped up instead, for 10 seconds:

```yml
haste-target:
    spell-class: ".targeted.TempoSpell"
    range: 20
    can-target: [players]
    duration: 200
    speed-multiplier: 1.8
    jump-multiplier: 1.5
```
