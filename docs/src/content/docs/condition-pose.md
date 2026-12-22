---
title: "Condition Pose"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/PoseCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `pose`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the target is in one of the listed poses, such as `sneaking`, `swimming`, `fall_flying` (gliding) or `sleeping`.



### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `poses` - a comma-separated list of [Poses](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Pose.html)
```yml
- pose (poses) [modifier action]
```

Example:
```yml
modifiers:
    - pose swimming,fall_flying required
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
