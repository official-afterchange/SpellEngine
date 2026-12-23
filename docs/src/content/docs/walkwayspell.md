---
title: "WalkwaySpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/WalkwaySpell.java)

```yml
spell-class: ".buff.WalkwaySpell"
```



## Targeting:

This spell can be cast by/on all living entities.



## Description:

Creates a magical walkway of blocks that always stays ahead of the entity. This spell can be glitchy - use the Windwalk Spell as an alternative.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever the player moves.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `platform-type` | [Block Data](/SpellEngine/other-data-types/#block-data) | String | `"oak_planks"` |
| `stair-type` | [Block Data](/SpellEngine/other-data-types/#block-data) | String | `platform-type` unless it was set to cobblestone or oak planks, in which case it uses according stairs for the platform. |
| `size` | How big the platform is | Integer | `6` |
| `check-plugins` | When a player has the buff, whether a block place event is called for each block, so that protection plugins can refuse it. Refused blocks are left out. | Boolean | `true` |



## Example:

```yml
walkway:
    spell-class: ".buff.WalkwaySpell"
    description: Summon a moving magical walkway to take you places.
    cast-item: book
    cooldown: 60
    platform-type: oak_planks
    size: 6
    cancel-on-logout: true
    cancel-on-teleport: true
    cost:
        - mana 50
        - oak_planks 1
    use-cost:
        - mana 15
        - oak_planks 1
    use-cost-interval: 15
    str-cost: 50 mana, plus 15 mana and 1 oak wood every 15 blocks
    str-cast-self: You summon a magical walkway.
    str-fade: Your magical walkway disappears.
```
