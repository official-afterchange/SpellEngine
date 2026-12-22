---
title: "Condition Display Name"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/DisplayNameCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `displayname`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the target's display name is equal to the one specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `name` - Case insensitive and it supports [Formatted Text](/SpellEngine/expression/#formatted-text)
```yml
- displayname (name) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
