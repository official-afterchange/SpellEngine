---
title: "Condition Entity Type"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/EntityTypeCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `entitytype`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Compares the entity's type.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `type` - `player`, `monster`, `animal`, or an [entity type](/SpellEngine/registry/#entity-type)
```yml
- entitytype (type) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
