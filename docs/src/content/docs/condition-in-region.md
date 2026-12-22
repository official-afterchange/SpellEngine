---
title: "Condition In Region"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/worldguard/src/main/java/me/afterchange/spellengine/worldguard/conditions/InRegionCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `inregion`

:::caution
Requires [**WorldGuard**](https://dev.bukkit.org/projects/worldguard) and the [WorldGuard addon](/SpellEngine/worldguard-addon/) (`SpellEngineWorldGuard`, since 2.0.0).
:::



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

Passes if the entity is inside the WorldGuard region specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

```yml
- inregion (world):(region) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
