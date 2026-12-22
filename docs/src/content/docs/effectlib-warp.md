---
title: "EffectLib Warp"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/WarpEffect.java)

```yml
class: Warp
```



## Description:

This effect creates rings that descend around the target, as if they had stepped on a teleporter pad.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `particle`| `"fireworks_spark"` |
| `period` | `2` |
| `iterations` | `<rings>` |


### Other:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `radius` | Radius of the spawned circles. | Float | `1` |
| `particles` | Particles per circle. | Integer | `20` |
| `grow` | Interval of the circles. | Float | `0.2` |
| `rings` | Circles to display. | Integer | `12` |
