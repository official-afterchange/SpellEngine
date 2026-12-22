---
title: "Passive Listener Left Click Block Coord"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/LeftClickBlockCoordListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `leftclickblockcoord`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `true` |



## Description:

The listener activates whenever a player left-clicks a block at a specified location.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument should be a semicolon-separated (`;`) list of locations, following the format: `worldname,x,y,z`.
```yml
triggers:
    - leftclickblockcoord (locations)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
