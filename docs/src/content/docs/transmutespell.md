---
title: "TransmuteSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/TransmuteSpell.java)

```yml
spell-class: ".targeted.TransmuteSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that sets the [targeted block](/SpellEngine/spell-configuration/#block-target) to another material.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `transmute-type` | [Block](/SpellEngine/other-data-types/#block-data) to change to. | String | `"gold_block"` | `true` |
| `transmutable-types` | List of [blocks](/SpellEngine/other-data-types/#block-data) which this spell can target. | String | `["iron_block"]` | `false` |
| `check-plugins` | When a player casts the spell, whether a block place event is called for the block, so that protection plugins can refuse it. | Boolean | `true` | `true` |



## Example:

```yml
transmute:
    spell-class: ".targeted.TransmuteSpell"
    transmutable-types:
        - GRASS_BLOCK
    transmute-type: GOLD_BLOCK
```
