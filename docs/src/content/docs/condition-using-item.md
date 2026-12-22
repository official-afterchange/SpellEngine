---
title: "Condition Using Item"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/UsingItemCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `usingitem`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` (not needed) |



## Description:

Passes if the item specified is being actively "used" or consumed. If no item is specified, it passes for any item.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `item` - Optional [Magic Item String](/SpellEngine/magic-item-string/)
```yml
- usingitem (item) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
