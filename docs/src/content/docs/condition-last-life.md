---
title: "Condition Last Life"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/LastLifeCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `lastlife`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Checks the ticks lifetime of the player's previous life.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `operator` - [Operator](/SpellEngine/modifiers/#operator)
- `value` - Integer - server ticks
```yml
- lastlife (operator)(value) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
