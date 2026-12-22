---
title: "ShearSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/ShearSpell.java)

```yml
spell-class: ".targeted.ShearSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Shears the targeted Sheep. This spell can target any [`Shearable`](https://jasperlorelai.eu/paperdocs/org.bukkit.entity/io/papermc/paper/entity/class-use/Shearable.html).



## Configuration:

- These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.
- The following options only affect `Sheep`.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `vanilla-sheep-shearing` | If this is `false`, the options below define the explicit wool drop amounts and their color. | Boolean | `false` |
| `wool-color` | Color of the wool. | [DyeColor](https://jasperlorelai.eu/paperdocs/-/org/bukkit/DyeColor.html) |  |
| `min-wool-drop` | Minimal amount of wool to drop. | Integer | `1` |
| `max-wool-drop` | Maximum amount of wool to drop. | Integer | `3` |
| `drop-offset` | Y-offset of the drop. | Double | `1` |
| `force-wool-color` | Should wool's color be forced? | Boolean | `false` |
| `random-wool-color` | Should the wool's color be random. | Boolean | `false` |



## Example:

```yml
shear: 
    spell-class: ".targeted.ShearSpell"
    cooldown: 15
    wool-color: white
```
