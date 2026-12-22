---
title: "Passive Listener Entity Target"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/EntityTargetListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `entitytarget`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an entity targets another entity.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

The argument is optional, but it may be a pipe-separated (`|`) list of [target reasons](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/entity/EntityTargetEvent.TargetReason.html).
```yml
triggers:
    - entitytarget (reasons)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
