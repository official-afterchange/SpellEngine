---
title: "Condition Same Team"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/teams/src/main/java/me/afterchange/spellengine/teams/conditions/SameTeamCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `sameteam`

:::caution
Requires the [Teams addon](/SpellEngine/teams-addon/) (`SpellEngineTeams`, since 3.0.0).
:::



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the caster and the target are in the same [team](/SpellEngine/teams-addon/). It fails if one of them is not in a team. Without a target, it fails.

For the scoreboard teams of Minecraft, use [`onsameteam`](/SpellEngine/condition-on-same-team/).


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

```yml
- sameteam [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
