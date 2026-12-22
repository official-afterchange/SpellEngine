---
title: "Passive Listener Inventory Click"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/InventoryClickListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `inventoryclick`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player performs an inventory action.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Each argument is optional:
- `action` - May be `null` (all actions) or an [InventoryAction](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/inventory/InventoryAction.html).
- `clickedItem` - Item in the clicked inventory slot (if any). It may be `null` or an item using the [Magic Item String](/SpellEngine/magic-item-string/) format.
- `cursorItem` - Item on the player's cursor (if any). It may be `null` or an item using the [Magic Item String](/SpellEngine/magic-item-string/) format.
```yml
triggers:
    - inventoryclick (action) (clickedItem) (cursorItem)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:


| Option | Description | Type | Supports [expressions](/SpellEngine/expression/#string) |
|:-------|:------------|:----:|:-:|
| `click` | Only triggers for this kind of click. | [ClickType](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/inventory/ClickType.html) | `true` |
| `action` | Only triggers for this inventory action. | [InventoryAction](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/inventory/InventoryAction.html) | `true` |
| `slot-type` | Only triggers for clicks in this type of slot. | [SlotType](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/inventory/InventoryType.SlotType.html) | `true` |
| `hotbar-item` | Available with `click: number_key` | [Magic Item String](/SpellEngine/magic-item-string/) | `false` |
| `current-item` | Only triggers when the clicked slot holds this item. | [Magic Item String](/SpellEngine/magic-item-string/) | `false` |
| `cursor-item` | Only triggers when the cursor holds this item. | [Magic Item String](/SpellEngine/magic-item-string/) | `false` |
