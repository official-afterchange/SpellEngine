---
title: "Passive Listener Resource Pack"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/ResourcePackListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `resourcepack`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `false` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player's resource pack status changes.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may a comma-separated list of [resource pack statuses](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/player/PlayerResourcePackStatusEvent.Status.html).
```yml
triggers:
    - resourcepack (statuses)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
