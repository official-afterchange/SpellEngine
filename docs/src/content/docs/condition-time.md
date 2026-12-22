---
title: "Condition Time"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/TimeCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `time`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

Passes if time at the entity's location or the targeted location is within the range specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

`start` and `end` - integer ticks
```yml
- time (start)-(end) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
