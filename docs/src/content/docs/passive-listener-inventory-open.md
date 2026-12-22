---
title: "Passive Listener Inventory Open"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/InventoryOpenListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `inventoryopen`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player opens an inventory (excluding the player's inventory).



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a comma-separated list of inventory names.
```yml
triggers:
    - inventoryopen (inventory names)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
