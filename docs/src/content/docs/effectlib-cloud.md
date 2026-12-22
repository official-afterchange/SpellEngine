---
title: "EffectLib Cloud"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/CloudEffect.java)

```yml
class: Cloud
```



## Description:

This effect creates a puffy cloud.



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
| `cloudParticle` | The particle that is displayed for the cloud. | [Particle](/SpellEngine/registry/#particle) | `"cloud"` |
| `cloudColor` | The color of the particle used for `cloudParticle`. | [Color](/SpellEngine/effectlib-effect/#color) |  |
| `cloudSpeed` | The speed of the cloud particles. | Float | `0` |
| `cloudParticles` | The number of particles that are displayed for the cloud. | Integer | `50` |
| `cloudSize` | The size of the cloud in blocks. | Float | `0.7` |
| `mainParticle` | The particle that is displayed for the precipitation. | [Particle](/SpellEngine/registry/#particle) | `"water_drip"` |
| `mainParticles` | The number of particles that are displayed for the precipitation. | Integer | `15` |
| `particleRadius` | The radius of the precipitation particles. | Float | `cloudSize - 0.1` |
| `yOffset` | Offset of the effect from the location on the y-axis. | Double | `0.8` |
| `increaseHeight` | Whether the effect increases its height every iteration. | Boolean | `true` |



## Example:

```yml
CloudExample:
    spell-class: ".instant.DummySpell"
    effects:
      Effect1:
        position: caster
        effect: effectlib 
        effectlib:
            class: CloudEffect
            cloudParticle: CLOUD
            cloudParticles: 50
            cloudSpeed: 0
            cloudSize: 0.7
            mainParticle: WATER_DRIP
            mainParticles: 15
            particleRadius: 0.6
            yOffset: 0.8
            increaseHeight: true
            type: REPEATING
            period: 5
            iterations: 50
```
