---
title: "Passive Listener Game Mode Change"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/GameModeChangeListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `gamemodechange`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player's game mode changes.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional, but it may be a comma-separated list of [game modes](https://jasperlorelai.eu/paperdocs/-/org/bukkit/GameMode.html).
```yml
triggers:
    - gamemodechange (modes)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
