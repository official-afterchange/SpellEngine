---
title: "Condition Has Item Amount"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/HasItemAmountCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `hasitemamount`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` (for [inventory blocks](https://jasperlorelai.eu/paperdocs/org.bukkit.block/org/bukkit/inventory/class-use/InventoryHolder.html)) |



## Description:

Checks the entity's or block's item quantity.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `operator` - [Operator](/SpellEngine/modifiers/#operator)
- `value` - Integer
- `magicItem` - [Magic Item String](/SpellEngine/magic-item-string/)
```yml
- hasitemamount (operator)(value);(magicItem) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
