---
title: "Passive Listener Unequip"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/UnequipListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `unequip`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `false` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player removes their armor. The trigger activates for non-players as well.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may be a pipe-separated (`|`) list of items in the [Magic Item String](/SpellEngine/magic-item-string/) format.
```yml
triggers:
    - unequip (items)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
