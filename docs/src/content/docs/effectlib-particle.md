---
title: "EffectLib Particle"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/ParticleEffect.java)

```yml
class: Particle
```



## Description:

This effect plays a single particle that can be instant, repeating, or delayed based on the `type`.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `particle` | `"villager_angry"` |
| `period` | `1` |
| `iterations` | `1` |



## Example:

```yml
ParticleExample:
    spell-class: ".instant.DummySpell"
    effects:
      Effect1:
        position: caster
        effect: effectlib 
        effectlib:
            class: ParticleEffect
            particle: FLAME
            type: REPEATING
            period: 1
            iterations: 1
```
