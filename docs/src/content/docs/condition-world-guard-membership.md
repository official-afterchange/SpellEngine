---
title: "Condition World Guard Membership"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/worldguard/src/main/java/me/afterchange/spellengine/worldguard/conditions/WorldGuardRegionMembershipCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `worldguardmembership`

:::caution
Requires [**WorldGuard**](https://dev.bukkit.org/projects/worldguard) and the [WorldGuard addon](/SpellEngine/worldguard-addon/) (`SpellEngineWorldGuard`, since 2.0.0).
:::



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

Passes if the player has membership status in the top-level region the player is standing in.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `type` - `owner`, `member`, or `member_only`
```yml
- worldguardmembership (type) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
