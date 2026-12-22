---
title: "Potion Effect List"
---

## Value Types:

| Value | Type | Default |
|:-----:|:----:|:-------:|
| `type` | [Potion effect](/SpellEngine/registry/#potion-effect-type) |  |
| `duration` | Integer (ticks) | `0` |
| `strength` | Integer | `0` |
| `ambient` | Boolean | `false` |
| `hidden` | Boolean | `true` |
| `icon` | Boolean | `true` |



## String Form:

This form does not support dynamic values (expressions).
```yml
potion-effects:
  #- <effect> <duration> <strength> <hidden> <ambient> <icon>
  - speed 100 4 false false true
```



## Config Form:

List of config sections, compact or not. These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

```yml
potion-effects:
  # Flow style section
  - {type: speed, duration: 100, strength: 4, ambient: false, hidden: false, icon: true}
  # Block style section
  - type: speed
    duration: 100
    strength: 4
    ambient: false
    hidden: false
    icon: true
```
