---
title: "Condition Has Item Precise"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/HasItemPreciseCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `hasitemprecise`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` (for [inventory blocks](https://jasperlorelai.eu/paperdocs/org.bukkit.block/org/bukkit/inventory/class-use/InventoryHolder.html)) |



## Description:

Passes if the target has the item specified in their inventory.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `item` - [Magic Item String](/SpellEngine/magic-item-string/)
```yml
- hasitemprecise (item) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
