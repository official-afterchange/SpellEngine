---
title: "Passive Listener Player Animate"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/PlayerAnimationListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `playeranimate`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player's arm animates due to performing an action.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a pipe-separated (`|`) list of items following the [Magic Item String](/SpellEngine/magic-item-string/) format.
```yml
triggers:
    - playeranimate (items)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
