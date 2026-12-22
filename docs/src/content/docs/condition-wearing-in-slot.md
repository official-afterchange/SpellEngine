---
title: "Condition Wearing In Slot"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/WearingInSlotCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `wearinginslot`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the player has the item specified in the specific wearable slot.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:



- `groups` - [Slot groups](https://jasperlorelai.eu/paperdocs/-/org/bukkit/inventory/EquipmentSlotGroup.html) (old ones are still supported) separated by `,` and optionally negated by the `!` prefix
- `items` - [Magic Items](/SpellEngine/magic-item-string/) separated by `|`
```yml
- wearinginslot slotGroups=items [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
