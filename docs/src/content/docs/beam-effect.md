---
title: "Beam Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/BeamEffect.java)

```yml
effect: beam
```



## Description:

Draws a beam between two points with display entities stretched between them: sharper than a line of particles, and lighter for the clients. Use it with the `line` (or `reverse_line`) position. The [line position options](/SpellEngine/spell-effects/#line-position-specific-options) `max-distance`, `start-location-height-offset` and `end-location-height-offset` apply.

When an end of the line is where the caster or the target stands, the beam follows them while it lasts.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `entity` | [Entity data](/SpellEngine/entity-data/) of each strand: a `block_display` or an `item_display`. Its `transformation` is replaced by the beam's. | Config section | A glowing light blue glass block display |
| `duration` | Ticks the beam lasts. | Integer | `20` |
| `thickness` | Width of each strand, in blocks. | Float | `0.1` |
| `follow` | Whether the ends of the beam follow the caster and the target. | Boolean | `true` |
| `extend-duration` | Ticks for the beam to extend from the start to the end. `0` shows it whole at once. | Integer | `0` |
| `fade-duration` | Ticks at the end of the beam during which it thins out to nothing. | Integer | `0` |
| `strands` | Number of strands, spread around the line. | Integer | `1` |
| `strand-radius` | Distance of the strands from the line, in blocks. With `twist-speed`, they coil around it. | Float | `0` |
| `twist-speed` | Speed at which the strands turn around the line, in degrees per second. | Float | `0` |
| `pulse.amplitude` | The thickness grows and shrinks by up to this fraction of itself: `0.3` for 30%. | Float | `0` |
| `pulse.period` | Ticks for a full pulse. | Float | `20` |



## Example:

A twisting purple beam of three strands that shoots towards the target, then fades.

```yml
effects:
  beam:
    position: line
    effect: beam
    duration: 40
    thickness: 0.08
    extend-duration: 5
    fade-duration: 10
    strands: 3
    strand-radius: 0.15
    twist-speed: 360
    start-location-height-offset: 1.2
    end-location-height-offset: 1
    entity:
      entity: block_display
      block: purple_stained_glass
      glowing: true
      glow-color-override: "FFAA00FF"
      brightness:
        block: 15
        sky: 15
```
