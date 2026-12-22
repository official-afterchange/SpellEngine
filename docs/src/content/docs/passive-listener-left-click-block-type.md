---
title: "Passive Listener Left Click Block Type"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/LeftClickBlockTypeListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `leftclickblocktype`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `true` |



## Description:

The listener activates whenever a player left-clicks a block.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a comma-separated list of block [materials](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html).
```yml
triggers:
    - leftclickblocktype (blocks)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
