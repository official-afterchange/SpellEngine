---
title: "Passive Listener Portal Enter"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/PortalEnterListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `portalenter`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an entity enters a portal created by the [`PortalSpell`](/SpellEngine/portalspell/).



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a string-based [Spell Filter](/SpellEngine/spell-filter/#legacy-string) filtering for the [`PortalSpell`](/SpellEngine/portalspell/).
```yml
triggers:
    - portalenter (filter)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
