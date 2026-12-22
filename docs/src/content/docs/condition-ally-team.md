---
title: "Condition Ally Team"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/teams/src/main/java/me/afterchange/spellengine/teams/conditions/AllyTeamCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `allyteam`

:::caution
Requires the [Teams addon](/SpellEngine/teams-addon/) (`SpellEngineTeams`, since 3.0.0).
:::



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the caster and the target are in the same [team](/SpellEngine/teams-addon/), or in allied teams (one of the two lists the other in its `allies`). It fails if one of them is not in a team. Without a target, it fails.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

```yml
- allyteam [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
