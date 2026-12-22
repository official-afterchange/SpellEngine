---
title: "Passive Listener Jump"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/JumpListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `jump`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an entity jumps. Cancelling the jump causes the entity to be teleported back to the location it jumped from. Teleport is not visible to players, but if a player triggers the event, it will be visible to the jumping player.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

```yml
triggers:
    - jump
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
