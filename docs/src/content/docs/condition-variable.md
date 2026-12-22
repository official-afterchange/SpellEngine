---
title: "Condition Variable"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/VariableCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `variable`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` (checks caster's `modifiers`) |



## Description:

Checks the player's variable.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `varName` - [Variable](/SpellEngine/variables/) name
- `operator` - [Operator](/SpellEngine/modifiers/#operator)
- `value` - Double value or [variable](/SpellEngine/variables/) name
```yml
- variable (varName)(operator)(value) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
