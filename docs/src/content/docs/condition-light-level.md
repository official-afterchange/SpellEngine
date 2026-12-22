---
title: "Condition Light Level"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/LightLevelCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `lightlevel`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

Checks the entity's light level.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `lightType` - May only be used and its valid values are: `block`, `sky`, or `any` (default if omitted).
- `operator` - [Operator](/SpellEngine/modifiers/#operator)
- `value` - Integer
```yml
- lightlevel (lightType)(operator)(value) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
