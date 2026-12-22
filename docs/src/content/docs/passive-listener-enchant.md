---
title: "Passive Listener Enchant"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/EnchantListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `enchant`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an item is enchanted.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may be a pipe-separated (`|`) list of items following the [Magic Item String](/SpellEngine/magic-item-string/) format.
```yml
triggers:
    - enchant (items)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
