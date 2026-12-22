---
title: "DestroySpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/DestroySpell.java)

```yml
spell-class: ".targeted.DestroySpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `true` |



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `projectile` - Plays the effect at the falling block's position.
* `casterprojectile` - Plays the effect from the caster towards the falling block's location.



## Description:

This spell causes major destruction at the [targeted location](/SpellEngine/spell-configuration/#block-target) by throwing blocks into the air. If you are concerned about players destroying your world, do NOT use this spell. This spell does NOT obey plugin restrictions such as WorldGuard.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports Expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `vertical-radius` | Vertical radius. Its old name, `vert-radius`, still works. | Integer | `3` | `true` |
| `horizontal-radius` | Horizontal radius. Its old name, `horiz-radius`, still works. | Integer | `3` | `true` |
| `falling-block-damage` | The amount of damage caused when a falling block lands on a player. | Float | `0` | `true` |
| `resolve-damage-per-block` | Defines expression evaluation behaviour. | Boolean | `false` | `true` |
| `falling-block-max-damage` | The maximum damage a falling block deals. `0` means no cap. Its old name, `falling-block-max-height`, still works. | Integer | `0` | `true` |
| `resolve-max-height-per-block` | Defines expression evaluation behaviour. | Boolean | `false` | `true` |
| `velocity` | Speed of the thrown blocks, in the direction `velocity-type` gives. | Double | `0` | `true` |
| `resolve-velocity-per-block` | Defines expression evaluation behaviour. | Boolean | `false` | `true` |
| `velocity-type` | Options: `up`, `random`, `random_up`, `down`, `toward`, `away`, `none` | String | `none` | `true` |
| `resolve-velocity-type-per-block` | Defines expression evaluation behaviour. | Boolean | `false` | `true` |
| `prevent-landing-blocks` | If this is true, blocks will disappear rather than land on the ground. | Boolean | `false` | `false` |
| `block-types-to-throw` | A list of [block materials](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) to throw. If this is not defined, it will throw all solid blocks except bedrock. | String |  | `false` |
| `block-types-to-remove` | A list of [block materials](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) to remove completely. If this is not defined, it will remove all non-solid blocks. | String |  | `false` |
| `check-plugins` | When a player casts the spell, whether a block break event is called for each block, so that protection plugins can keep blocks from being destroyed. | Boolean | `true` | `true` |



## Example:

```yml
destroy:
    spell-class: ".targeted.DestroySpell"
    horizontal-radius: 3
    vertical-radius: 3
    velocity: 1
    velocity-type: randomup
```
