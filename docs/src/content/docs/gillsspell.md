---
title: "GillsSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/GillsSpell.java)

```yml
spell-class: ".buff.GillsSpell"
```



## Targeting:

This spell can be cast by/on all living entities.



## Description:

A buff spell that allows the entity to breathe underwater.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment on `tick-interval`.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `head-effect` | Defines whether or not the player should get a block placed on their head. | Boolean | `true` |
| `head-block` | [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) name of the head block. | String | `"glass"` |
| `refill-air-bar` | Whether the air bar is refilled while underwater, instead of only preventing drowning. | Boolean | `true` |



## Example:

```yml
gills:
    spell-class: ".buff.GillsSpell"
    description: Allows you to breathe underwater.
    cast-item: book
    head-effect: true
    cooldown: 60
    duration: 300
    num-uses: 5
    cost:
        - mana 50
        - sugar_cane 1
    use-cost:
        - sugar_cane 1
    use-cost-interval: 1
    str-cost: 50 mana and 1 sugar cane, plus 1 sugar cane few seconds
    str-cast-self: You form gills on your neck!
    str-fade: Your gills disappear.
```
