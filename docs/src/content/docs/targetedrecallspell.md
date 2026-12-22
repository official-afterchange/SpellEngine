---
title: "TargetedRecallSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/RecallSpell.java)

```yml
spell-class: ".targeted.RecallSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Since `1.1.0`. The targeted variant of [`RecallSpell`](/SpellEngine/recallspell/): brings the entity the caster looks at (`range`, `can-target`) to the caster's mark. `max-range` and `allow-cross-world` are checked from the target. Cast as a sub-spell at an entity, it brings that entity.



## Configuration:

The options of [`RecallSpell`](/SpellEngine/recallspell/#configuration) (`mark-spell`, `max-range`, `use-respawn-location`, `allow-cross-world` and the messages), plus the targeting options (`range`, `can-target`...).



## Example:

```yml
summon-to-mark:
    spell-class: ".targeted.RecallSpell"
    mark-spell: mark
    range: 15
    can-target: [nonplayers]
    max-range: 100
```
