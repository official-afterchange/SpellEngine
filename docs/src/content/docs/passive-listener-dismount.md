---
title: "Passive Listener Dismount"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/DismountListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `dismount`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever the caster dismounts from an entity.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional, but it may be a comma-separated list of [Entity Types](/SpellEngine/registry/#entity-type).
```yml
triggers:
    - dismount (types)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
