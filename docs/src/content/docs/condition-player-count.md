---
title: "Condition Player Count"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/PlayerCountCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `playercount`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `false` (not needed) |
| Has Location Target | `false` (not needed) |



## Description:

Checks the server's player count.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `operator` - [Operator](/SpellEngine/modifiers/#operator)
- `amount` - Integer
```yml
- playercount (operator)(amount) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
