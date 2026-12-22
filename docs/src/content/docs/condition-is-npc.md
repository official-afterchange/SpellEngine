---
title: "Condition Is NPC"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/IsNPCCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `isnpc`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the target has the "NPC" metadata string (NPCs from the Citizens plugin do). It also passes if the entity is a mannequin entity.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

```yml
- isnpc [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
