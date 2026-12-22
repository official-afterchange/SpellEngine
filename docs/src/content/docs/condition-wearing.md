---
title: "Condition Wearing"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/WearingCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `wearing`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the player has any of the items specified in any wearable slots.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `material` - [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html)
- `durability` - Integer - Can be omitted or you can put `*`
- `name` - Spaces replaced with `__`
```yml
- wearing (material 1):(durability 1)|(name 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
