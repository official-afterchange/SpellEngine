---
title: "Condition Advancement"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/AdvancementCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `advancement`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the entity has the advancement defined. An advancement without a namespace is a Minecraft one: `story/mine_stone` is `minecraft:story/mine_stone`. An unknown advancement is an error.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- [Resource Location](https://minecraft.wiki/w/Resource_location)
```yml
- advancement (resource location) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
