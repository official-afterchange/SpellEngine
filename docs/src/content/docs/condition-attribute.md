---
title: "Condition Attribute"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/AttributeCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `attribute`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Compares the current value of the specified attribute.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `attribute` - [Attribute](/SpellEngine/registry/#attributes)
- `operator` - [Operator](/SpellEngine/modifiers/#operator)
- `value` - Double
```yml
- attribute (attribute)(operator)(value) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
