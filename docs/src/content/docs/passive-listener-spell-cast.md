---
title: "Passive Listener Spell Cast"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/SpellCastListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `spellcast`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an entity has started casting a spell.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but can be a string-based [Spell Filter](/SpellEngine/spell-filter/#legacy-string).
```yml
triggers:
    - spellcast (filter)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
