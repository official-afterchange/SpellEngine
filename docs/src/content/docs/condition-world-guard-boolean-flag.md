---
title: "Condition World Guard Boolean Flag"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/worldguard/src/main/java/me/afterchange/spellengine/worldguard/conditions/WorldGuardBooleanFlagCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `worldguardbooleanflag`

:::caution
Requires [**WorldGuard**](https://dev.bukkit.org/projects/worldguard) and the [WorldGuard addon](/SpellEngine/worldguard-addon/) (`SpellEngineWorldGuard`, since 2.0.0).
:::



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

Passes if the **boolean** flag specified is **TRUE** where the player is standing, as WorldGuard gives it: with `__global__`, parent regions and regions of the same priority. Flags registered by other plugins are found too.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

```yml
- worldguardbooleanflag (flag) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
