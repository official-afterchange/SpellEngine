---
title: "Condition Loop Active"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/LoopActiveCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `loopactive`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Checks if the target currently has a loop active in the spell specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `loop` - [`LoopSpell`](/SpellEngine/loopspell/) internal name
```yml
- loopactive (loop)(operator)(amount) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
