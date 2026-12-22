---
title: "FlySpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/FlySpell.java)

```yml
spell-class: ".targeted.FlySpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that sets the player's flying state.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `target-state` | Whether flight is turned on, turned off, or toggled. | [Boolean State](/SpellEngine/other-data-types/#boolean-state) | `"toggle"` |
| `set-flying` | Sets the target in flight state. When false, it will just allow the target to fly on demand. | Boolean | `false` |



## Example:

```yml
fly:
    spell-class: ".targeted.FlySpell"
    target-state: toggle
    target-self: true
```
