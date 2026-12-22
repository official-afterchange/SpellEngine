---
title: "Condition On Team"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/OnTeamCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `onteam`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the player is in the scoreboard team.


For the teams of the [Teams addon](/SpellEngine/teams-addon/), use [`inteam`](/SpellEngine/condition-in-team/).

### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

```yml
- onteam (teamName) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
