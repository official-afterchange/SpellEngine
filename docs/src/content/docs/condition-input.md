---
title: "Condition Input"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/InputCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `input`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the player's current movement input passes the filter.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `filter` - [Predicate](/SpellEngine/other-data-types/#predicate) (without spaces) of [Input Type](/SpellEngine/other-data-types/#input-type)
```yml
- input (filter) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
