---
title: "SaveLocationSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/SaveLocationSpell.java)

```yml
spell-class: ".targeted.SaveLocationSpell"
```




## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

Targeted location spell, which can store specific location properties in the player-caster's variables, such as: world, position, or rotation.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description |
|:-------|:-----------:|
| `variable-world` | **String [Variable](/SpellEngine/variables/)** name |
| `variable-x` | **Numeric/String [Variable](/SpellEngine/variables/)** name |
| `variable-y` | **Numeric/String [Variable](/SpellEngine/variables/)** name |
| `variable-z` | **Numeric/String [Variable](/SpellEngine/variables/)** name |
| `variable-yaw` | **Numeric/String [Variable](/SpellEngine/variables/)** name |
| `variable-pitch` | **Numeric/String [Variable](/SpellEngine/variables/)** name |



## Example:

```yml
save_target_block:
    spell-class: ".targeted.SaveLocationSpell"
    helper-spell: true
    variable-x: temp_x
    variable-y: temp_y
    variable-z: temp_z
```
