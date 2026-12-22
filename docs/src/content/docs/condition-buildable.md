---
title: "Condition Buildable"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/BuildableCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `buildable`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `false` |
| Has Location Target | `true` |



## Description:

Passes if this block is solid. Determined by Minecraft, typically a block a player can use to place a new block to build things. An example of a non buildable block would be: liquids, flowers, or fire.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

```yml
- buildable [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
