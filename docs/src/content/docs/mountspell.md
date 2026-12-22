---
title: "MountSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/MountSpell.java)

```yml
spell-class: ".targeted.MountSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that makes you ride your target or reverse.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `duration` | Duration of the spell (in ticks). | Integer | `0` |
| `reverse` | Defines if the target should ride you instead. | Boolean | `false` |



## Example:

```yml
Mount:
    spell-class: ".targeted.MountSpell"
    duration: 200
```
