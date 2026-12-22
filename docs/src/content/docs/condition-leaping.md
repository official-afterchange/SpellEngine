---
title: "Condition Leaping"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/LeapingCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `leaping`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the entity is in the air because its velocity was changed by the Leap spell specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `spell` - [`LeapSpell`](/SpellEngine/leapspell/) internal name
```yml
- leaping (spell) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
