---
title: "Condition On Block"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/OnBlockCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `onblock`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

Passes if the entity is standing on the blocks specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `block` - [Block data](/SpellEngine/other-data-types/#block-data)
```yml
- onblock (block 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
