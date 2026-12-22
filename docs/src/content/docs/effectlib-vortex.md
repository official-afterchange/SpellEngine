---
title: "EffectLib Vortex"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/VortexEffect.java)

```yml
class: Vortex
```



## Description:

This effect creates a swirling vortex.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `particle`| `"flame"` |
| `period` | `1` |
| `iterations` | `200` |


### Other:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `radius` | Radius of vortex. | Float | `2` |
| `grow` | Growing per iteration. | Float | `0.05` |
| `radials` | Radials per iteration. | Double | `PI / 16` |
| `circles` | Helix-circles per iteration. | Integer | `3` |
| `helixes` | Amount of helixes. | Integer | `4` |
