---
title: "Condition Max Mana"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/MaxManaCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `maxmana`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Checks the player's max mana.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `operator` - [Operator](/SpellEngine/modifiers/#operator)
- `value` - Integer - End with `%` if you want to express the value as a percentage.
```yml
- maxmana (operator)(value) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
