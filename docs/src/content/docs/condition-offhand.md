---
title: "Condition Offhand"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/OffhandCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `offhand`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the entity is holding, in the offhand slot, the item specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `material` - [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html)
- `durability` - Integer or `*` for any
- `name` - Use `__` instead of spaces
```yml
- offhand (material 1):(duration 1)|(name 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
