---
title: "Passive Listener Left Click Item"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/LeftClickItemListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `leftclickitem`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player left-clicks.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a pipe-separated (`|`) list of items following the [Magic Item String](/SpellEngine/magic-item-string/) format.
```yml
triggers:
    - leftclickitem (items)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
