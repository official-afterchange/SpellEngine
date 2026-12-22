---
title: "Passive Listener Player Move"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/PlayerMoveListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `playermove`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player moves.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a tolerance value that dictates how long the distance of the movement should be to activate the passive trigger.
```yml
triggers:
    - playermove (tolerance)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
