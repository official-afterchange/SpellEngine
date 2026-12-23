---
title: "LilywalkSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/LilywalkSpell.java)

```yml
spell-class: ".buff.LilywalkSpell"
```



## Targeting:

This spell can be cast by/on all living entities.



## Description:

This spell allows the entity to walk across the water by spawning lily pads beneath its feet. Spell Power does not affect this spell.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever the entity moves.



## Configuration:

This option supports dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `check-plugins` | When a player has the buff, whether a block place event is called for each block, so that protection plugins can refuse it. Refused blocks are left out. | Boolean | `true` |



## Example:

```yml
lilywalk:
    spell-class: ".buff.LilywalkSpell"
    description: Lets you walk on water on lily pads.
    cast-item: book
    cooldown: 30
    cost:
        - mana 40
        - lily_pad 1
    use-cost:
        - lily_pad 1
    use-cost-interval: 25
    str-cost: 40 mana and 1 lilypad, plus 1 lilypad every 50 blocks
    str-cast-self: You can now walk on water!
    str-cast-others: "%a can now walk on water!"
    str-fade: You can no longer walk on water.
```
