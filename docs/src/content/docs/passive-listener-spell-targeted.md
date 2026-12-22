---
title: "Passive Listener Spell Targeted"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/SpellTargetedListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `spelltargeted`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an entity has been targeted by another entity with a spell.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may be a string-based [Spell Filter](/SpellEngine/spell-filter/#legacy-string).
```yml
triggers:
    - spelltargeted (filter)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
