---
title: "EffectLib Wave"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/WaveEffect.java)

```yml
class: Wave
```



## Description:

This effect creates a wavy horizontal plane.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `period` | `5` |
| `iterations` | `50` |


### Other:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `mainParticle` | Particle of the wave body. | [Particle](/SpellEngine/registry/#particle) | `"drip_water"` |
| `cloudParticle` | Particle of the wave crest. | [Particle](/SpellEngine/registry/#particle) | `"cloud"` |
| `cloudColor` | Color of `cloudParticle`, for particles that can be colored. | [Color](/SpellEngine/effectlib-effect/#color) |  |
| `velocity` | Velocity of the wave. Format: `x,y,z`. | String |  |
| `particlesFront` | Amount of particles forming the tube. | Integer | `10` |
| `particlesBack` | Amount of particles forming the back. | Integer | `10` |
| `rows` | Rows to build the wave in the width. | Integer | `20` |
| `lengthFront` | The distance from the origin location to the first point of the wave. | Float | `1.5` |
| `lengthBack` | The distance from the origin location to the last point of the wave. | Float | `3` |
| `depthFront` | Depth of the parabola tube. | Float | `1` |
| `heightBack` | Height of the parabola arc forming the back. | Float | `0.5` |
| `height` | Height of the wave in blocks. | Float | `2` |
| `width` | Width of the wave in blocks. | Float | `5` |
