---
title: "Passive Listener Right Click Block Type"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/RightClickBlockTypeListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `rightclickblocktype`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `true` |



## Description:

The listener activates whenever a player right-clicks a block.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may be a comma-separated list of block [materials](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html).
```yml
triggers:
    - rightclickblocktype (materials)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
