---
title: "Passive Listener Mount"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/MountListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `mount`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever the caster mounts an entity.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a comma-separated list of [entity types](/SpellEngine/registry/#entity-type).
```yml
triggers:
    - mount (entity types)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
