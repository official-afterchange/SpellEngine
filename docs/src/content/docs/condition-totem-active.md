---
title: "Condition Totem Active"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/TotemActiveCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `totemactive`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Checks how many totems the target has. Operator and value are optional.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `totem` - [`TotemSpell`](/SpellEngine/totemspell/) internal name
- `operator` - Optional [operator](/SpellEngine/modifiers/#operator)
- `amount` - Optional integer amount
```yml
- totemactive (totem)(operator)(amount) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
