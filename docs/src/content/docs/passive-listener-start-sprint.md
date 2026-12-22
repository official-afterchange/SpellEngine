---
title: "Passive Listener Start Sprint"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/StartSprintListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `startsprint`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true`<br>(Unreliable in newer versions. See [Sprint Cancellation](/SpellEngine/utility-systems/#sprint-cancellation) instead.) |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player starts sprinting.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

```yml
triggers:
    - startsprint
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
