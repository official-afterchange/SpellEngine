---
title: "Condition In Team"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/teams/src/main/java/me/afterchange/spellengine/teams/conditions/InTeamCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `inteam`

:::caution
Requires the [Teams addon](/SpellEngine/teams-addon/) (`SpellEngineTeams`, since 3.0.0).
:::



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the caster, or the target in `target-modifiers`, is in the [team](/SpellEngine/teams-addon/) specified. With `*`, passes if they are in any team.

Only players are in teams. For the scoreboard teams of Minecraft, use [`onteam`](/SpellEngine/condition-on-team/).


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

```yml
- inteam (team|*) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
