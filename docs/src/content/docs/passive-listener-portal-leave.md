---
title: "Passive Listener Portal Leave"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/PortalLeaveListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `portalleave`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an entity exits a portal created by the [`PortalSpell`](/SpellEngine/portalspell/).



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional but may be a string-based [Spell Filter](/SpellEngine/spell-filter/#legacy-string) filtering for the [`PortalSpell`](/SpellEngine/portalspell/).
```yml
triggers:
    - portaleave (filter)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
