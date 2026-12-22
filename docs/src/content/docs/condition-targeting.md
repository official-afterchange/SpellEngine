---
title: "Condition Targeting"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/TargetingCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `targeting`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the spell is targeting an entity type that matches at least one element.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `type` - Optional `caster` or an [entity type](/SpellEngine/registry/#entity-type)
```yml
- targeting (type 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
