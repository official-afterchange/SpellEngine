---
title: "StructureSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/StructureSpell.java)

```yml
spell-class: ".targeted.StructureSpell"
```




## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

Capable of placing Minecraft structures in the world. You can use built-in structures and structures from the world file.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `structure-key` | Key of the structure placed, such as one saved with a structure block. | [Namespaced Key](https://minecraft.wiki/w/Resource_location) |  |
| `mirror` | How the structure is mirrored. | [Mirror](https://jasperlorelai.eu/paperdocs/-/org/bukkit/block/structure/Mirror.html) | `none` |
| `rotation` | How the structure is rotated. | [StructureRotation](https://jasperlorelai.eu/paperdocs/-/org/bukkit/block/structure/StructureRotation.html) | `none` |
| `palette` | The palette index of the structure to use, starting at `0`, or `-1` to pick a random palette. | Integer | `0` |
| `integrity` | Determines how damaged the building should look by randomly skipping blocks to place. This value can range from 0 to 1. With 0 removing all blocks and 1 spawning the structure in pristine condition. | Float | `1` |
| `include-entities` | Whether the entities saved in the structure are placed too. | Boolean | `true` |
| `relative-offset` | Offset of the placement, relative to the direction of the target location. | [Vector](/SpellEngine/other-data-types/#vector) |  |
| `absolute-offset` | Offset of the placement, in world coordinates. | [Vector](/SpellEngine/other-data-types/#vector) |  |
| `point-blank` | When `true`, the spell will be cast on the caster's location. When `false`, the spell will be cast on the [targeted block](/SpellEngine/spell-configuration/#block-target). | Boolean | `false` |
| `check-plugins` | When a player casts the spell, whether a block place event is called for each block, so that protection plugins can refuse it. One refused block refuses the whole structure. Blocks of air placed over air are not checked. Set it to `false` for very large structures. | Boolean | `true` |
