---
title: "Condition Distance"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/DistanceCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `distance`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Compares the block distance between the entity and the targeted entity/location.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `operator` - [Operator](/SpellEngine/modifiers/#operator)
- `value` - Double
```yml
- distance (operator)(value) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
