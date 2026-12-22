---
title: "Passive Listener Fish"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/FishListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `fish`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Target | Caught Living Entity, otherwise hook Location |



## Description:

The listener activates whenever a player is fishing.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional, but it may be a comma-separated list of [fishing states](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/player/PlayerFishEvent.State.html) or [entity types](/SpellEngine/registry/#entity-type).
```yml
triggers:
    - fish (states or entity types)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
