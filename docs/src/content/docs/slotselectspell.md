---
title: "SlotSelectSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/SlotSelectSpell.java)

```yml
spell-class: ".targeted.SlotSelectSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

This is a targeted spell that forces the target to select the slot configured by the options below.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Options | Description | Type | Default |
|:--------|:------------|:----:|:-------:|
| `ignore-slot-bounds` | This spell will send errors in the console if the bounds of slots are not respected. This property can be set to true for the error to be ignored. | Boolean | `false` |
| `slot` | This property can be a pure integer of the slot, or it can be a string - a variable name. If it's a variable, the spell will set the selected slot to the target's value of the variable. | Integer for the slot,<br>Variable name, or<br>String expression |  |
