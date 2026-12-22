---
title: "Passive Listener Anvil"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/AnvilListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `anvil`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player puts an item in a slot of an anvil and attempts to repair it.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional. They can individually be `any` or items with the [Magic Item String](/SpellEngine/magic-item-string/) format separated by `|`.
```yml
triggers:
    - anvil (firstItems) (secondItems) (resultItems)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
