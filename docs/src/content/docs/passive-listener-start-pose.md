---
title: "Passive Listener Start Pose"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/StartPoseListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `startpose`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `false` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an entity starts posing with a specific pose.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may be a comma separated list of [Poses](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Pose.html).
```yml
triggers:
    - startpose (poses)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
