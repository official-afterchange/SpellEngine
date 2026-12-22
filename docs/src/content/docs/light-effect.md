---
title: "Light Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/LightEffect.java)

```yml
effect: light
```

## Description:

Lights up the block at the effect's location for a few ticks. The light is a fake `light` block sent to the players within `view-distance`: nothing is placed in the world, and it goes away by itself. It only shows in air (`air`, `cave_air`).

Played on a projectile's `special` position at every tick, it lights up the projectile's path, the light fading behind it. Since `1.0-Beta-9.1`.

## Configuration:

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `level` | Light level, from `0` to `15`. | Integer | `15` | `true` |
| `duration` | Ticks the light stays. | Integer | `10` | `true` |
| `view-distance` | Distance in blocks within which players see the light. | Double | `48` | `true` |

## Example:

A ball of light that lights up its path:

```yml
light-ball:
    spell-class: ".instant.ParticleProjectileSpell"
    projectile-velocity: 14
    max-distance: 40
    tick-interval: 1
    special-effect-interval: 1
    effects:
        path:
            position: special
            effect: light
            level: 15
            duration: 30
```
