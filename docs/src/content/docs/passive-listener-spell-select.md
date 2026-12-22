---
title: "Passive Listener Spell Select"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/SpellSelectListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `spellselect`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `false` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player selects a spell on a cast or bound item.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may be a string-based [Spell Filter](/SpellEngine/spell-filter/#legacy-string).
```yml
triggers:
    - spellselect (filter)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
