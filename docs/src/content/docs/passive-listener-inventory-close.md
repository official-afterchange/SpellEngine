---
title: "Passive Listener Inventory Close"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/InventoryCloseListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `inventoryclose`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `false` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player closes an inventory.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a comma-separated list of inventory names.
```yml
triggers:
    - inventoryclose (inventory names)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
