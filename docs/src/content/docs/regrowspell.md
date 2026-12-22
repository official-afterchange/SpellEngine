---
title: "RegrowSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/RegrowSpell.java)

```yml
spell-class: ".targeted.RegrowSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that regrows a Sheep's wool. This spell can target Sheep and Bogged.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `force-wool-color` | If this is `false`, a Sheep will regrow its natural wool color. | Boolean | `false` |
| `wool-color` | If `force-wool-color` is `true`, this defines the color of the wool. | [DyeColor](https://jasperlorelai.eu/paperdocs/-/org/bukkit/DyeColor.html) |  |
| `random-wool-color` | If `force-wool-color` and this is `true`, the Sheep's color will be randomised. | Boolean | `false` |



## Example:

```yml
RegrowSpell:
    spell-class: ".targeted.RegrowSpell"
    force-wool-color: true
    wool-color: white
```
