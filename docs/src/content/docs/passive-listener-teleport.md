---
title: "Passive Listener Teleport"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/TeleportListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `teleport`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player teleports.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may be a comma-separated list of [teleport causes](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/player/PlayerTeleportEvent.TeleportCause.html).
```yml
triggers:
    - teleport (causes)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
