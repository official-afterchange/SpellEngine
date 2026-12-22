---
title: "Condition Data"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/DataCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `data`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` (checks caster's `modifiers`) |



## Description:

Compares the specified [data element](/SpellEngine/dataspell/).


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `data element` - `__` can be used to substitute for spaces in the value. Supports [string expressions](/SpellEngine/expression/#string).
```yml
- data (data element) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
