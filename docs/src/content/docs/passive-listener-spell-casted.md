---
title: "Passive Listener Spell Casted"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/SpellCastedListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `spellcasted`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `false` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an entity has finished casting a spell.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional and may be a string-based [Spell Filter](/SpellEngine/spell-filter/#legacy-string).
```yml
triggers:
    - spellcasted (filter)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
