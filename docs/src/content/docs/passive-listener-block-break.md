---
title: "Passive Listener Block Break"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/BlockBreakListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `blockbreak`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `true` |



## Description:

The listener activates whenever a player breaks a block.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Argument is optional, but it may be a comma-separated list of block [materials](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html).
```yml
triggers:
    - blockbreak (materials)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
