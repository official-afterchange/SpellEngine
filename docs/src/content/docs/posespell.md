---
title: "PoseSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/PoseSpell.java)

```yml
spell-class: ".targeted.PoseSpell"
```




## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Sets the entity's current Pose. If applied to the Player, they might see a different pose client-side.

Note: While poses affect some things like hitboxes, they do not change the entity's state (e.g. having pose `sneaking` does not guarantee the entity sneaking). You can use the [`SneakSpell`](/SpellEngine/sneakspell/) in that case instead.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `pose` | Pose given to the target. | [Pose](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Pose.html) |  |
| `fixed` | Defines whether the new pose should stay until manually changed. | Boolean | `false` |
