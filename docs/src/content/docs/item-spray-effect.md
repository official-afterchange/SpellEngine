---
title: "Item Spray Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/ItemSprayEffect.java)

```yml
effect: itemspray
```



## Description:

Spawns in a spray of items. The items cannot be picked up. They are removed after the defined duration.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `type` | A material to drop. | [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) |  |
| `amount` | Defines the number of items to drop. | Integer | `15` |
| `duration` | Defines the lifetime of the dropped items. | Integer | `10` |
| `resolve-duration-per-item` | Defines if the `duration` option is resolved multiple times per item spawned. | Boolean | `false` |
| `gravity` | Defines whether the items have gravity. | Boolean | `true` |
| `remove-item-friction` | Removes the items' friction if `true`. | Boolean | `false` |
| `velocity` | Defines the velocity of the spawned items. Value is multiplied by the `force` option before being applied. | [Vector](/SpellEngine/other-data-types/#vector) | `x`, `y`, and `z` are `rand(0, 1) - 0.5` |
| `force` | Multiplier by which the spread of dropped items is defined. (Velocity of each item is an `x,y,z` vector of `rand(0, 1) - 0.5` multiplied by `force`) | Double | `1` |
| `resolve-force-per-item` | Defines expression evaluation behaviour. | Boolean | `false` |



## Example:

```yml
effects:
    eff1:
        position: projectile
        effect: itemspray
        type: diamond
        amount: 5
        duration: 100
        force: 1.5
```
