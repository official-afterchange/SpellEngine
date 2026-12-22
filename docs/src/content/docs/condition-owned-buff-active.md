---
title: "Condition Owned Buff Active"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/OwnedBuffActiveCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `ownedbuffactive`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the entity has a buff spell active cast by the caster of this modifier.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `buff` - Buff spell internal name
```yml
- ownedbuffactive (buff) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
