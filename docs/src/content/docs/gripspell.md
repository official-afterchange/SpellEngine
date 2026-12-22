---
title: "GripSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/GripSpell.java)

```yml
spell-class: ".targeted.GripSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `true` |



## Description:

Teleports the targeted entity to your location.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `y-offset` | Height offset of the teleport location. (overrides `relative-offset`) | Double | `0` |
| `location-offset` | Forward offset of the teleport location. (overrides `relative-offset`) | Double | `0` |
| `check-ground` | Defines whether the spell should check ground while gripping the target. | Boolean | `true` |
| `relative-offset` | Relative offset of the teleport location. | [Vector](/SpellEngine/other-data-types/#vector) | `"1,1,0"` |
| `str-cant-grip` | Message sent to the caster when the target cannot be teleported. | [Rich Text](/SpellEngine/expression/#rich-text) |  |



## Example:

```yml
grip:
    spell-class: ".targeted.GripSpell"
    range: 100
    can-target: players,nonplayers
    relative-offset: 5,1,0
    str-cant-grip: "Cant teleport your target there!"
```
