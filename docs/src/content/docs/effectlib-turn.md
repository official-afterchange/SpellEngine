---
title: "EffectLib Turn"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/TurnEffect.java)

```yml
class: Turn
```



## Description:

This effect makes the target entity change directions.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `period` | `1` |
| `iterations` | `(360 * 5 / <step>)` |
| `asynchronous` | `false` |


### Other:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `step` | Angular movement per iteration. | Float | `11.25` |
