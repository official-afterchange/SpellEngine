---
title: "Condition Always"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/AlwaysCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `always`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

Passes always, just like `chance 100`, but without any extra processing and math. These mechanics are useful when you don't care about the condition but want to perform a modifier action directly.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

```yml
- always [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
