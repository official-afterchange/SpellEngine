---
title: "Passive Listener Miss Arrow"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/MissArrowListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `missarrow`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `false` |
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an entity misses an arrow shot.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a pipe-separated (`|`) list of items using the [Magic Item String](/SpellEngine/magic-item-string/) format.
```yml
triggers:
    - missarrow (items)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
