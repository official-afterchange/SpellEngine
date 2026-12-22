---
title: "Passive Listener Inside Block"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/InsideBlockListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `insideblock`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `true` |



## Description:

The listener activates whenever an entity enters a block as specified [here](https://jasperlorelai.eu/paperdocs/-/io/papermc/paper/event/entity/EntityInsideBlockEvent.html).



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a comma-separated list of [Block Data](/SpellEngine/other-data-types/#block-data).
```yml
triggers:
    - insideblock (blocks)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
