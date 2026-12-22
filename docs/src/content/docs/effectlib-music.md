---
title: "EffectLib Music"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/MusicEffect.java)

```yml
class: Music
```



## Description:

This effect creates a ring of musical notes.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `particle`| `"note"` |
| `iterations` | `400` |
| `period` | `1` |


### Other:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `radialsPerStep` | Radials to spawn next note. | Double | `PI / 8` |
| `radius` | Radius of circle above head. | Float | `0.4` |
