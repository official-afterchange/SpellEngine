---
title: "EntityEditSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/EntityEditSpell.java)

```yml
spell-class: ".targeted.EntityEditSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

You can edit the entity's attributes using this spell.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `attributes` | Attribute modifiers to apply to the target. | [Attributes](/SpellEngine/attributes/) |  | `false` |
| `force` | When enabled, attribute types not normally present on an entity are forcefully registered, allowing normally incompatible modifiers to be applied. Any attributes added this way will use the attribute's default base value. | Boolean | `false` | `true` |
| `remove` | Removes attributes instead of applying them when enabled. | Boolean | `false` | `true` |
| `toggle` | Toggles the applied modification. | Boolean | `false` | `true` |
| `permanent` | When disabled, attributes added by the spell no longer save with the entity. These attributes persist when the plugin unloads. | Boolean | `true` | `true` |



## Example:

```yml
speed:
    spell-class: ".targeted.EntityEditSpell"
    always-granted: true
    cast-item: stick
    toggle: false
    attributes:
      - generic_movement_speed 1 add_number
```
