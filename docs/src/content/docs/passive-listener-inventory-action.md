---
title: "Passive Listener Inventory Action"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/InventoryActionListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `inventoryaction`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `open` action |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player opens or closes an inventory (excluding opening the player inventory).



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a comma-separated list of `open` or `close`. Only the opening action can be cancelled.
```yml
triggers:
    - inventoryaction (actions)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
