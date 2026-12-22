---
title: "Entity Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/EntityEffect.java)

```yml
effect: entity
```



## Description:

The effect spawns an entity and teleports along the projectile's path.
It can be played on any effect location.



## Configuration:

- You must specify an `entity` configuration section holding [Entity Data](/SpellEngine/entity-data/), which can include the options below.
- These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `duration` | Determine how long after the entity should be removed in server ticks. This option does nothing when the effect is being played by a `position: projectile` or in any case where a spell itself handles the entity's removal. | Integer | `0` |
| `gravity` | Defines the entity's gravity state. | Boolean | `false` |



## Example:

```yml
effects:
    eff1:
        position: projectile
        effect: entity
        entity:
            entity: pig
            silent: true
```
