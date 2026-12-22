---
title: "Passive Listener Kill"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/KillListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `kill`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player kills an entity.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a comma-separated list of [entity types](/SpellEngine/registry/#entity-type).
```yml
triggers:
    - kill (entity types)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
