---
title: "Firework Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/FireworksEffect.java)

```yml
effect: fireworks
```



## Description:

Plays a firework explosion.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `type` | Type of the firework:<br>- `0`: `ball`<br>- `1`: `ball_large`<br>- `2`: `star`<br>- `3`: `creeper`<br>- `4`: `burst` | Integer | `0` | `true` |
| `flight` | Defines how long in server ticks should the firework fly before exploding. | Integer | `0` | `true` |
| `trail` | Defines if the firework should have a trail. | Boolean | `false` | `true` |
| `flicker` | Defines if the firework should have a flicker. | Boolean | `false` | `true` |
| `colors` | A list of hexadecimal colors for the explosion (example: `ffffff,000000`). | String | `FF0000` | `false` |
| `fade-colors` | A list of hexadecimal colors for the after fading of the explosion (example: `ffffff,000000`). | String | `FF0000` | `false` |



## Example:

```yml
effects:
  0:
    position: caster
    effect: fireworks
    flicker: no
    trail: no
    colors: 0700D6
    fade-colors: 28672
```
