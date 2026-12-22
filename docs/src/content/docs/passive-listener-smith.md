---
title: "Passive Listener Smith"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/SmithListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `smith`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player puts an item in a smithing table slot.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but can be `any` or a list of comma-separated items following the [Magic Item String](/SpellEngine/magic-item-string/) format.
```yml
triggers:
    - smith (firstItems) (secondItems) (resultItems)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
