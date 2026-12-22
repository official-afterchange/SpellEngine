---
title: "SneakSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/SneakSpell.java)

```yml
spell-class: ".targeted.SneakSpell"
```




## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Sets the sneak mode of the entity.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Type | Default |
|:-------|:----:|:-------:|
| `target-state` | [Boolean State](/SpellEngine/other-data-types/#boolean-state)| `toggle` |
