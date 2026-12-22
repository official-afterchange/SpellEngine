---
title: "Condition In Cuboid"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/InCuboidCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `incuboid`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

Passes if the entity is inside the cuboid location specified. A cuboid region is a region between two opposite corner locations.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

```yml
- incuboid (world),(x1),(y1),(z1),(x2),(y2),(z2) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
