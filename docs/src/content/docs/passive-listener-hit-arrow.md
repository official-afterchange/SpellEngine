---
title: "Passive Listener Hit Arrow"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/HitArrowListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `hitarrow`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an entity hits an arrow shot on another entity.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional, but it may be a pipe-separated (`|`) list of items in the [Magic Item String](/SpellEngine/magic-item-string/) format.
```yml
triggers:
    - hitarrow (items)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
