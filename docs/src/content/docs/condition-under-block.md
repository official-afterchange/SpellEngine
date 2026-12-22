---
title: "Condition Under Block"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/UnderBlockCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `underblock`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

Passes if the entity or location is under a block.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `block` - [Block data](/SpellEngine/other-data-types/#block-data)
- `height` - Integer
```yml
- underblock (block 1);(height 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
