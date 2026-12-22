---
title: "EffectLib Hill"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/HillEffect.java)

```yml
class: Hill
```



## Description:

This effect creates waving hills.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `particle` | `"flame"` |
| `period` | `10` |
| `iterations` | `20` |


### Other:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `height` | Height of the hill in blocks. | Float | `2.5` |
| `particles` | Amount of particles per row. | Float | `30` |
| `edgeLength` | Length of the edge. | Float | `6.5` |
| `yRotation` | Rotation of the Hill. | Double | `PI / 7` |
