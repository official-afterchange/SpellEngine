---
title: "VinesSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/VinesSpell.java)

```yml
spell-class: ".targeted.VinesSpell"
```



## Description:

A targeted spell that makes vines grow on the [targeted block](/SpellEngine/spell-configuration/#block-target).


## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `up` | Defines how far to spread the vines up. | Integer | `3` |
| `down` | Defines how far to spread the vines down. | Integer | `1` |
| `width` | Defines how far to spread the vines horizontally. | Integer | `1` |
| `animate-interval` | Interval between spawning vines. | Integer | `0` |
| `check-plugins` | When a player casts the spell, whether a block place event is called for each block, so that protection plugins can refuse it. Refused blocks are left out. | Boolean | `true` |



## Example:

```yml
vines:
    spell-class: ".targeted.VinesSpell"
    up: 3
    down: 3
    width: 0
    animate-interval: 5
```
