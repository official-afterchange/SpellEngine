---
title: "Condition Test For Block"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/TestForBlockCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `testforblock`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `false` (not needed) |
| Has Location Target | `false` (not needed) |



## Description:

Passes if the location specified has the specified block.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `block` - [Block data](/SpellEngine/other-data-types/#block-data)
```yml
- testforblock (world),(x),(y),(z)=(block) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
