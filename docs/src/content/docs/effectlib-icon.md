---
title: "EffectLib Icon"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/IconEffect.java)

```yml
class: Icon
```



## Description:

This effect displays a single particle above the target.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `particle` | `"villager_happy"` |
| `period` | `4` |
| `iterations` | `25` |


### Other:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `yOffset` | The offset of the particle on the y-offset. | Integer | `2` |



## Example:

```yml
IconExample:
    spell-class: ".instant.DummySpell"
    effects:
      Effect1:
        position: caster
        effect: effectlib 
        effectlib:
            class: IconEffect
            particle: FLAME
            yOffset: 2
            type: REPEATING
            period: 4
            iterations: 25
```
