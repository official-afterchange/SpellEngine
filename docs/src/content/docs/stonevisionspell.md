---
title: "StonevisionSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/StonevisionSpell.java)

```yml
spell-class: ".buff.StonevisionSpell"
```



## Targeting:

This spell can only be cast by/on players.



## Description:

A buff spell that turns nearby blocks into any other block, client-side only.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever the player moves.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `radius` | The radius that blocks get turned into glass. | Integer | `4` | `true` |
| `unobfuscate` | If you are running a plugin that obfuscates ore, you will need to set this to true if you want the player to see the real ores when using this spell. You should leave this false to save system resources if you don't use such a plugin. | Boolean | `false` | `true` |
| `transparent-types` | A list of [blocks](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) to turn into a new block. | String List |  | `false` |
| `material` | [Block](/SpellEngine/other-data-types/#block-data) to show the `transparent-types` as. | String | `"barrier"` | `true` |



## Example:

```yml
stonevision:
    spell-class: ".buff.StonevisionSpell"
    description: See through stone.
    cast-item: book
    range: 4
    transparent-types:
        - stone
    unobfuscate: false
    material: barrier
    cooldown: 60
    duration: 30
    cost:
        - mana 50
        - stone 2
        - glass 2
    str-cost: 50 mana, 2 stone, and 2 glass
    str-cast-self: You can see through stone!
    str-fade: You can no longer see through stone.
```
