---
title: "Condition Holding"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/HoldingCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `holding`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the entity is holding the items specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `material` - [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html)
- `durability` - Integer - Can be omitted or can be `*` to match any.
- `name` - Spaces replaced with `__`
```yml
- holding (material 1):(durability 1)|(name 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
