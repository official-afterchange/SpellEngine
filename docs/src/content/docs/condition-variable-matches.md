---
title: "Condition Variable Matches"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/VariableMatchesCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `variablematches`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` (checks caster's `modifiers`) |



## Description:

Passes if the player's value of the variable matches the value of the target's variable.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `variable` - [Variable](/SpellEngine/variables/) name
```yml
- variablematches (variable) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
