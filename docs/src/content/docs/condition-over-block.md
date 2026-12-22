---
title: "Condition Over Block"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/OverBlockCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `overblock`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

Passes if the entity or location has blocks specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `block` - [Block data](/SpellEngine/other-data-types/#block-data)
- `height` - Integer
```yml
- overblock (block 1);(height 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
