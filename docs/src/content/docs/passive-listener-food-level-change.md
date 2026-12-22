---
title: "Passive Listener Food Level Change"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/FoodLevelChangeListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `foodlevelchange`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player's food level changes.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional, but it may be a pipe-separated (`|`) list of items using the [Magic Item String](/SpellEngine/magic-item-string/) format.
```yml
triggers:
    - foodlevelchange (items)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
