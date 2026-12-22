---
title: "Passive Listener Ticks"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/TicksListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `ticks`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `false` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates on the tick interval defined.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument must be the interval in server ticks.
```yml
triggers:
    - ticks (ticks)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
