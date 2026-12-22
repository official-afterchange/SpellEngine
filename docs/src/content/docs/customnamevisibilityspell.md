---
title: "CustomNameVisibilitySpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/CustomNameVisibilitySpell.java)

```yml
spell-class: ".targeted.CustomNameVisibilitySpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that sets entity's custom name visibility.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Type | Default |
|:-------|:----:|:-------:|
| `target-state` | [Boolean State](/SpellEngine/other-data-types/#boolean-state) | `"toggle"` |



## Example:

```yaml
customname:
    spell-class: ".targeted.CustomNameVisibilitySpell"
    range: 20
    target-state: toggle
    can-target: nonplayers
```
