---
title: "WaterwalkSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/WaterwalkSpell.java)

```yml
spell-class: ".buff.WaterwalkSpell"
```



## Targeting:

This spell can only be cast by/on players.



## Description:

A buff spell that makes the surface of water solid for the player, who walks, runs and jumps on it like on any block.

The water blocks of the surface around the player are sent to that player only as waterlogged barriers: they still look like water, but are solid. The server never changes the water, so other players and mobs still swim in it. The real blocks are sent back when the player moves away or the buff ends.

- A fall onto the water hurts, like a fall onto a block.
- Sneaking lets the player dive through the surface (`dive-on-sneak`).
- A swimmer is lifted onto the surface once the feet are high enough in the surface block (`lift-height`), like when holding jump at the surface. A player deeper under water is never boxed in: only blocks entirely under the feet become solid.
- Water, bubble columns, kelp and seagrass at the surface are covered. Under a block (a bridge, a boat dock...), water is not surface and stays water.

Flowing water under the player is shown as full (source) water while it is solid, since a waterlogged block cannot show a flow level.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment every 20 ticks while the player stands on the surface - hardcoded.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions. They are read when the buff is cast.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `radius` | Radius, in blocks, of the solid area around the player. | Integer | `2` |
| `dive-on-sneak` | Whether sneaking turns the surface back into water, so the player can dive. | Boolean | `true` |
| `lift-height` | Height in the surface block, from `0` (bottom) to `1` (top), the feet of a swimmer must reach to be lifted onto the surface. | Double | `0.9` |

The `speed` option of older versions is gone: the player no longer flies over water.



### Example:

```yml
Waterwalk:
    spell-class: ".buff.WaterwalkSpell"
    radius: 2
    dive-on-sneak: true
    duration: 60
    cancel-on-logout: true
    cost:
        - mana 25
        - oak_boat 1
    use-cost:
        - lily_pad 1
    use-cost-interval: 50
    str-cost: 25 mana and 1 boat, plus 1 lily pad every 50 seconds on water
    str-cast-self: You can now walk on water!
    str-fade: You can no longer walk on water.
```
