---
title: "Condition Chest Contains"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/ChestContainsCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `chestcontains`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `false` (not needed) |
| Has Location Target | `false` (not needed) |



## Description:

Passes if the chest at the defined location contains the defined magic item.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `world,x,y,z,item` - `item` should be written using the [Magic Item String](/SpellEngine/magic-item-string/) format.
```yml
- chestcontains (world),(x),(y),(z),(item) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
