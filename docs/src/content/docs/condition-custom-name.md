---
title: "Condition Custom Name"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/CustomNameCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `customname`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the entity's custom name is equal to the one specified. This does not work with players.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `name` - Spaces must be replaced by `__`. Supports [string expressions](/SpellEngine/expression/#string)
```yml
- customname (name) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
