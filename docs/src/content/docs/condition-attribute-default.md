---
title: "Condition Attribute Default"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/AttributeDefaultCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `attributedefault`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Compares the default value of the specified attribute.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `attribute` - [Attribute](/SpellEngine/registry/#attributes)
- `operator` - [Operator](/SpellEngine/modifiers/#operator)
- `value` - Double
```yml
- attributedefault (attribute)(operator)(value) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
