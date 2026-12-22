---
title: "Condition Alive"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/AliveCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `alive`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the player's time since last death matches the one specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `operator` - [Operator](/SpellEngine/modifiers/#operator)
- `value` - Integer - server ticks
```yml
- alive (operator)(value) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
