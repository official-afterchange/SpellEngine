---
title: "Condition Velocity Active"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/VelocityActiveCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `velocityactive`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the entity is in the air because its velocity was changed by the specified [`VelocitySpell`](/SpellEngine/velocityspell/).


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `spell` - [`VelocitySpell`](/SpellEngine/velocityspell/) internal name
```yml
- velocityactive (spell) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
