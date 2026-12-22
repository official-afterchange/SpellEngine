---
title: "SlimeSizeSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/SlimeSizeSpell.java)

```yml
spell-class: ".targeted.SlimeSizeSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Sets slime's size.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `size` | Modifies the Slime's size through [Assignment](/SpellEngine/variable-modification/#assignment) as if it was a numeric variable. | String | `=5` |
| `min-size` | The smallest size `size` can set. | Integer | `0` |
| `max-size` | The largest size `size` can set. | Integer | `20` |



## Example:

```yml
slime: 
    spell-class: ".targeted.SlimeSizeSpell"
    cast-item: stick
    cooldown: 15
    size: "=2"
```
