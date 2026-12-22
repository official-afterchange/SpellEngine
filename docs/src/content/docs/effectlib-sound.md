---
title: "EffectLib Sound"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/SoundEffect.java)

```yml
class: Sound
```



## Description:

This effect plays a sound.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `period` | `1` |
| `iterations` | `1` |


### Other:

| Option | Description | Type |
|:-------|:------------|:----:|
| `sound` | Format: `<soundName>,<volume>,<pitch>,<range>`.<br>- `soundName`: string<br>- `volume`: float<br>- `pitch`: float<br>- `range`: integer | String |
