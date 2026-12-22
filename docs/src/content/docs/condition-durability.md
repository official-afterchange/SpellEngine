---
title: "Condition Durability"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/DurabilityCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `durability`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `slot` - Valid slots: `helm`, `helmet`, `chestplate`, `leggings`, `boots`, `offhand`, `hand`, `mainhand`.
- `operator` - [Operator](/SpellEngine/modifiers/#operator)
- `value` - Integer
```yml
- durability (slot 1)(operator 1)(value 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
