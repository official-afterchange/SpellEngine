---
title: "Passive Listener Stop Pose"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/StopPoseListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `stoppose`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `false` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever an entity stops posing with a specific pose.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may be a comma-separated list of [Poses](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Pose.html).
```yml
triggers:
    - stoppose (poses)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
