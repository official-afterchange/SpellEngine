---
title: "Passive Listener Right Click Item"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/RightClickItemListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `rightclickitem`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player right-clicks an item.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may be a pipe-separated (`|`) list of items following the [Magic Item String](/SpellEngine/magic-item-string/).
```yml
triggers:
    - rightclickitem (items)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
