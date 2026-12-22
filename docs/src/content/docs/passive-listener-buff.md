---
title: "Passive Listener Buff"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/BuffListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `buff`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `false` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener ensures the buff spells specified in `spells` are always active. Non-buff spells listed are also cast on enable.
* Enables spells on:
  - SpellEngine reloads.
  - Entity caster spawns.
  - Chunk where the entity caster is loaded.
  - GameMode is switched to `survival` or `adventure`.
  - Player joins.
  - Player respawns.
  - Player learns this passive spell.
* Disables buffs on:
  - Chunk where entity caster is unloaded.
  - GameMode of the player caster is switched to `creative` or `spectator`.
  - Player leaves.
  - Player dies.
  - Caster is forced to forget this passive spell.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

```yml
triggers:
    - buff
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
