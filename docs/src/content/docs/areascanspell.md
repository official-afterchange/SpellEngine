---
title: "AreaScanSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/AreaScanSpell.java)

```yml
spell-class: ".targeted.AreaScanSpell"
```




## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

Capable of searching for blocks within a certain radius and casting spells on them.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `radius` or `x-radius`, `y-radius` & `z-radius` |  | Integer | `0` | `true` |
| `inner-radius` or `inner-x-radius`, `inner-y-radius` & `inner-z-radius` | Defines an inner radius which can be used to create hollow shapes or make the inner radius more preferable for targeting when used with `inner-tolerance` | Integer | `0` | `true` |
| `max-blocks` | Maximum amount of blocks to scan. | Integer | `0` | `true` |
| `tolerance` | Used when determining what falls into the scanned area when `shape` takes the value of `x_cylinder`, `y_cylinder`, `z_cylinder`, or `ellipsoid`. A value lesser than one is more strict (and thus, fewer blocks are scanned), while a value greater than one is more lax (and thus, more blocks are scanned). | Float | `1` | `true` |
| `inner-tolerance` | Used for the inner radius when determining what falls into the scanned area when `shape` takes the value of `x_cylinder`, `y_cylinder`, `z_cylinder`, or `ellipsoid`. A value lesser than one is more strict (and thus, fewer blocks are scanned), while a value greater than one is more lax (and thus, more blocks are scanned). | Float | `tolerance` (`1`) | `true` |
| `absolute-offset` or `relative-offset` | Applies an offset to the area being scanned. | [Vector](/SpellEngine/other-data-types/#vector) | `"0,0,0"` | `true` |
| `shape` | Shape of the scan. Supported options are `box`, `x_cylinder`, `y_cylinder`, `z_cylinder`, and `ellipsoid`. | String | `"box"` | `true` |
| `x-variable`, `y-variable` & `z-variable` | If a block is successfully found, its coordinates are saved to the variables specified in these options. This occurs before `location-modifiers` is checked for the block. | String |  | `true` |
| `spell` | Defines a sub-spell to cast when a block is successfully found. If the sub-spell supports targeting a location, the block found is supplied as the target. | String | | `false` |
| `point-blank` | When `true`, the spell will be cast on the caster's location. When `false`, the spell will be cast on the [targeted block](/SpellEngine/spell-configuration/#block-target). | Boolean | `false` | `true` |
| `block-coords` | The blocks scanned when casting the spell are reached by applying an offset to the origin location of the spell. When `block-coords: true`, the origin's coordinates are modified to be block coordinates, eliminating the fractional component of the coordinates. | Boolean | `false` | `true` |
| `fail-if-no-targets` | Whether the spell fails when no matching block is found. Its old name, `fail-if-not-found`, still works. | Boolean | `true` | `true` |
| `power-affects-radius` | Whether the spell's power multiplies the radius. | Boolean | `true` | `true` |
| `power-affects-max-blocks` | Whether the spell's power multiplies `max-blocks`. | Boolean | `true` | `true` |
| `blocks` | When defined, any blocks scanned must match at least one of the block data specified. | [Block data](/SpellEngine/other-data-types/#block-data) String List |  | `false` |
| `denied-blocks` | When defined, any blocks scanned must not match any of the block data specified. | [Block data](/SpellEngine/other-data-types/#block-data) String List |  | `false` |
| `scan-modifiers` | Location [modifiers](/SpellEngine/modifiers/) which is checked against each block in the scan. `location-modifiers` are only checked for the initial block. | String List |  | `false` |



## Example:

```yaml
  item-trashcan-areascan:
    spell-class: ".targeted.AreaScanSpell"
    radius: 7
    str-on-cooldown: ""
    point-blank: false
    spell: item-trashcan-buff
    blocks: 
        - tuff_brick_wall
```
