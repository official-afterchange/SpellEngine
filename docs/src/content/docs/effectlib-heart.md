---
title: "EffectLib Heart"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/HeartEffect.java)

```yml
class: Heart
```



## Description:

This effect creates a 2D heart in 3D space.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `particle` | `"crit_magic"` |


### Other:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `particles` | Heart-particles per interation. | Integer | `50` |
| `xRotation`/`yRotation`/`zRotation` | Rotation of the heart. | Double | `0` |
| `xFactor`/`yFactor` | Stretch/Compress factor along the x or y axis. | Double | `1` |
| `factorInnerSpike` | Defines the size of the that inner sting. | Double | `0.8` |
| `compressYFactorTotal` | Compresses the heart along the y axis. | Double | `2` |
| `compilation` | Compilation of the heart. | Float | `2` |
