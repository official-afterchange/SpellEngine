---
title: "Passive Listener Block Place"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/BlockPlaceListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `blockplace`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `true` |



## Description:

The listener activates whenever a player places a block.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Argument is optional, but it may be a comma-separated list of block [materials](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html).
```yml
triggers:
    - blockplace (materials)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
