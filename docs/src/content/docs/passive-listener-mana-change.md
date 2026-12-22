---
title: "Passive Listener Mana Change"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/ManaChangeListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `manachange`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player's mana changes.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a comma-separated list of [mana change reasons](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/mana/ManaChangeReason.java).
```yml
triggers:
    - manachange (reasons)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
