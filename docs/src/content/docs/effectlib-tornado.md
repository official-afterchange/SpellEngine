---
title: "EffectLib Tornado"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/TornadoEffect.java)

```yml
class: Tornado
```



## Description:

This effect creates a swirling tornado of particles.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `period` | `5` |
| `iterations` | `20` |


### Other:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `tornadoParticle` | Tornado particle. | [Particle](/SpellEngine/registry/#particle) | `"flame"` |
| `sphereColor` | Tornado color. | [Color](/SpellEngine/effectlib-effect/#color) |  |
| `cloudParticle` | Particle of the cloud. | [Particle](/SpellEngine/registry/#particle) | `"cloud"` |
| `cloudColor` | Color of the cloud. | [Color](/SpellEngine/effectlib-effect/#color) |  |
| `cloudSpeed` | Speed of the cloud particles. | Float | `0` |
| `cloudSize` | Size of the cloud. | Float | `2.5` |
| `yOffset` | Y-Offset from location. | Double | `0.8` |
| `tornadoHeight` | Height of the Tornado. | Float | `5` |
| `maxTornadoRadius` | Max radius of the Tornado. | Float | `5` |
| `showCloud` | Defines if the cloud should appear. | Boolean | `true` |
| `showTornado` | Defines if the tornado should appear. | Boolean | `true` |
| `distance` | Distance between each row. | Double | `0.375` |
| `circleParticles` | Number of particles per circle. | Integer | `64` |
| `cloudParticles` | Number of particles in the cloud. | Integer | `100` |
| `circleHeight` | Amount of y-jitter between circle particles. | Double | `0` |
