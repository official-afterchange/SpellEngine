---
title: "EffectLib Love"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/LoveEffect.java)

```yml
class: Love
```



## Description:

This effect causes hearts to bubble out of the target.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `particle` | `"heart"` |
| `period` | `2` |
| `iterations` | `600` |



## Example:

```yml
LoveExample:
    spell-class: ".instant.DummySpell"
    effects:
      Effect1:
        position: caster
        effect: effectlib 
        effectlib:
            class: LoveEffect
            particle: HEART
            type: REPEATING
            period: 2
            iterations: 600
```
