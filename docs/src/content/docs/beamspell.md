---
title: "BeamSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/BeamSpell.java)

```yml
spell-class: ".instant.BeamSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `true` |
| `entity_from_location` | `true` |



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `disabled` - Plays the effect at the block the beam collided on.
* `delayed` - Plays the effect at the location the beam ended on if it did not collide with a block. It does not play the effect if the beam fizzled due to ending in a no-magic zone.
* `special` - Plays the effect at the projectile's location as it flies per `interval`.



## Description:

A ranged mechanic that shoots in a line that travels instantly to its end destination.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `relative-offset` | Modifies the start location of the beam by the defined vector. | [Vector](/SpellEngine/other-data-types/#vector) | `0,0.5,0` | Depends on vector format. |
| `target-relative-offset` | Modifies the entity target location of the beam by the defined vector. | [Vector](/SpellEngine/other-data-types/#vector) | `0,0.5,0` | Depends on vector format. |
| `hit-radius` | Radius around the beam that will be collided with. | Double | `2` | `true` |
| `max-distance` | Max distance it will travel before removal. | Double | `30` | `true` |
| `vertical-hit-radius` | Radius of the vertical collision. | Double | `2` | `true` |
| `vertical-rotation` | Rotates the beam on the vertical axis constantly. | Double | `0` | `true` |
| `horizontal-rotation` | Rotates the beam on the horizontal axis constantly. | Double | `0` | `true` |
| `y-offset` | Starting position of the beam according to the caster's location. (Overrides `relative-offset`) | Double | `0` | `true` |
| `gravity` | How fast the beam falls, roughly in blocks per travelled distance. | Float | `0` | `true` |
| `interval` | Defines how many blocks the Beam should travel per step. | Float | `1` | `true` |
| `rotation` | Rotation of the beam over time and distance to the degree given. | Float | `0` | `true` |
| `beam-vert-offset` | Starting position vertically. | Float | `0` | `true` |
| `beam-horiz-offset` | Starting position horizontally. | Float | `0` | `true` |
| `beam-spread` | Effectively the opposite of accuracy. A higher number means less accuracy. | Float | `0` | `true` |
| `beam-vertical-spread` | Effectively the opposite of vertical accuracy. A higher number means less accuracy. (overrides `beam-spread`) | Float | `0` | `true` |
| `beam-horizontal-spread` | Effectively the opposite of horizontal accuracy. A higher number means less accuracy. (overrides `beam-spread`) | Float | `0` | `true` |
| `change-pitch` | Whether to change the start location's pitch. | Boolean | `true` | `true` |
| `stop-on-hit-entity` | Should the beam stop itself when it hits an entity? | Boolean | `false` | `true` |
| `stop-on-hit-ground` | Defines if the beam should stop itself when it hits the ground (see [block transparency](/SpellEngine/spell-configuration/#block-target)). | Boolean | `false` | `true` |
| `spell` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast on hit. | String |  | `false` |
| `spell-on-end` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast on beam's end position. | String |  | `false` |
| `spell-on-travel` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast on each block along the beam's length | String |  | `false` |
| `spell-on-hit-ground` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast when the beam hits ground (see [block transparency](/SpellEngine/spell-configuration/#block-target)). | String |  | `false` |
| `spell-on-entity-location` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast when the beam hits a target, firing at the location where the beam hits the entity. For example, if the beam hits the head of a zombie, the spell provided will be cast at the zombie's head. It must be a targeted spell that can hit the ground. | String |  | `false` |



## Example:

```yml
Fire_Beam:
    spell-class: ".instant.BeamSpell"
    name: "&cFire &6Beam&e"
    spell: Fire_Beam_Burn
    y-offset: 0
    max-distance: 15
    interval: 0.5
    effects:
        1:
            position: special
            effect: particles
            particle-name: redstone
            color: F0EA2D
            horiz-spread: 0.25
            vert-spread: 0.25           
            count: 20 
        2:
            position: special
            effect: particles
            particle-name: redstone
            color: F0B52D
            horiz-spread: 0.5
            vert-spread: 0.5
            count: 20 
        3:
            position: special
            effect: particles
            particle-name: redstone
            color: F0452D
            horiz-spread: 1
            vert-spread: 1
            count: 20 
        4:
            position: caster
            effect: sound
            sound: item.firecharge.use
            volume: 5
            pitch: 1.5
            
Fire_Beam_Burn:
    spell-class: ".targeted.CombustSpell"
    fire-ticks: 100
    fire-tick-damage: 1
    prevent-immunity: true
    target-players: true
    check-plugins: true
    effects:
        1:
            position: target
            effect: particles
            particle-name: SMOKE_LARGE
            height-offset: 1
            horiz-spread: 0.25
            vert-spread: 0.25          
            count: 20 
            speed: 0.1
        2:
            position: target
            effect: particles
            particle-name: FLAME
            height-offset: 1
            horiz-spread: 0.1
            vert-spread: 0.1          
            count: 20 
            speed: 0.1
```
