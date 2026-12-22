---
title: "Passive Listener Hotbar Select"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/HotbarSelectListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `hotbarselect`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player selects an item on their hotbar.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional, but it may be a pipe-separated (`|`) list of items in the [Magic Item String](/SpellEngine/magic-item-string/) format.
```yml
triggers:
    - hotbarselect (items)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
