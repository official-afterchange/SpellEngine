---
title: "Passive Listener Right Click Block Coord"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/RightClickBlockCoordListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `rightclickblockcoord`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `true` |



## Description:

The listener activates whenever a player right-clicks a block at a specified location.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument must be a semi-colon-separated list of locations to listen to, with the format  `worldname,x,y,z`.
```yml
triggers:
    - rightclickblockcoord (locations)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
