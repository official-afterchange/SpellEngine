---
title: "ReplaceSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/ReplaceSpell.java)

```yml
spell-class: ".targeted.ReplaceSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `special` - Plays the effect at every block placed.
* `blockdestruction` - Plays the effect at the block's location after `duration` (if it was used).



## Description:

A targeted spell - replaces the targeted block.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `y-offset` | Modifies the start height location. | Integer | `0` | `true` |
| `radius-up` | Radius of the spell up. | Integer | `1` | `true` |
| `radius-down` | Radius of the spell down. | Integer | `1` | `true` |
| `radius-horiz` | Horizontal radius of the spell. | Integer | `1` | `true` |
| `duration` | Duration of the block replacement. | Integer | `0` | `true` |
| `resolve-duration-per-block` | Defines expression evaluation behaviour. | Boolean | `false` | `true` |
| `point-blank` | When `true`, the spell will be cast on the caster's location. When `false`, the spell will be cast on the [targeted block](/SpellEngine/spell-configuration/#block-target). | Boolean | `false` | `true` |
| `check-plugins` | Let plugins recognise the modification of this block by the player. | Boolean | `true` | `true` |
| `apply-physics` | Defines whether to make the summoned block use normal physics. (Sand and gravel would fall, sugar cane would require sand/grass and water, etc.) | Boolean | `true` | `true` |
| `replace-random` | Should it replace blocks with random blocks from replace-with? | Boolean | `true` | `true` |
| `power-affects-radius` | Should spell power affect radius? | Boolean | `false` | `true` |
| `replace-blocks` | List of [blocks](/SpellEngine/other-data-types/#block-data) which can be replaced by other blocks. List `all` to allow all blocks. | String List |  | `false` |
| `replace-blacklist` | List of [blocks](/SpellEngine/other-data-types/#block-data) which are irreplaceable. | String List |  | `false` |
| `replace-with` | List of [blocks](/SpellEngine/other-data-types/#block-data) which should replace blocks from the `replace-blocks` list. | String List |  | `false` |



## Example:

```yml
replace:
    spell-class: ".targeted.ReplaceSpell"
    point-blank: true
    duration: 60
    replace-blocks: 
        - grass_block
    replace-with:
        - stone
```

Place a single block:
```yml
replace_single:
    spell-class: ".targeted.ReplaceSpell"
    point-blank: true
    duration: 60
    radius-up: 0
    radius-down: 0
    radius-horiz: 0
    replace-blocks: [all]
    replace-with: [stone]
```
