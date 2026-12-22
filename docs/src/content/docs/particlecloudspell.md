---
title: "ParticleCloudSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/ParticleCloudSpell.java)

```yml
spell-class: ".targeted.ParticleCloudSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

Targeted Spell that creates a particle cloud at the target location, applying potion effects to what `can-target` allows.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:------:|:------------|:----:|:-------:|:--------------------:|
| `custom-name` | Name that displays above the cloud. | [Rich Text](/SpellEngine/expression/#rich-text) |  | `true` |
| `particle-name` | [Particle](/SpellEngine/registry/#particle) used to make the cloud. `particle` also works. | String | `"poof"` | `true` |
| `wait-time-ticks` | Defines the wait time before the cloud is applied. During this time, the particles only spawn at the center of the cloud. | Integer | `10` | `true` |
| `duration-ticks` | Defines the maximum cloud age after `wait-time-ticks`. | Integer | `60` | `true` |
| `duration-ticks-on-use` | Defines the number of ticks the duration of the cloud is reduced when the potion effects are applied. | Integer | `0` | `true` |
| `reapplication-delay-ticks` | Defines the number of ticks before applying the potion effects. | Integer | `60` | `true` |
| `radius` | Defines the radius of the cloud. | Float | `5` | `true` |
| `radius-on-use` | Defines the amount the radius changes upon applying the effect. Normally negative. | Float | `0` | `true` |
| `radius-per-tick` | Defines the amount the radius changes per tick. Normally negative. | Float | `0` | `true` |
| `remove-cloud` | Allows you to remove spawned clouds during plugin reload. | Boolean | `false` | `false` |
| `use-gravity` | Defines whether the cloud should respect gravity. | Boolean | `false` | `true` |
| `relative-offset` | Offset of the cloud from the target location, relative to the direction it faces. | [Vector](/SpellEngine/other-data-types/#vector) | `0,0.5,0` | Depends on vector format. |
| `can-target-entities` | Defines whether the spell should only spawn on a targeted entity. This is checked before `can-target-location`. | Boolean | `true` | `true` |
| `can-target-location` | Defines whether this spell should only spawn on a [targeted location](/SpellEngine/spell-configuration/#block-target). This is checked after `can-target-entities`. | Boolean | `true` | `true` |
| `potion-effects` | Potion effects applied to entities inside the cloud. | [Potion Effect List](/SpellEngine/potion-effect-list/) | | `true` |


### Particle-specific options:

#### `Trail`:


Used by particles: `trail`

The following options should be under a `trail` section.

| Option | Type | Default |
|:-------|:----:|:-------:|
| `color` | [Color](/SpellEngine/other-data-types/#color) |  |
| `duration` | Integer |  |
| `target-offset` | [Vector](/SpellEngine/other-data-types/#vector) | `0,0,0` |
| `target-relative-offset` | [Vector](/SpellEngine/other-data-types/#vector) | `0,0,0` |


#### `DustOptions`:

Used by particles: `dust`

| Option | Type | Default |
|:-------|:----:|:-------:|
| `size` | Float | `1` |
| `dust-color` | [Color](/SpellEngine/other-data-types/#color) | `"#FF0000"` |


#### `DustTransition`:


Used by particles: `dust_color_transition`

Options under a `dust-transition` section.

| Option | Type | Default |
|:-------|:----:|:-------:|
| `color` | [Color](/SpellEngine/other-data-types/#color) | `ff0000` (red) |
| `to-color` | [Color](/SpellEngine/other-data-types/#color) | `000000` (black) |
| `size` | Integer | `1` |


#### `Spell`:


Used by particles: `effect`, `instant_effect`

| Option | Type |
|:-------|:----:|
| `power` | Float | `true` |
| `color` | [Color](/SpellEngine/other-data-types/#color) |


#### `Geyser`:


Used by particles: `geyser`, `geyser_plume`

Options under a `geyser` section.

| Option | Type |
|:-------|:----:|
| `water-blocks` | Integer |


#### `GeyserBase`:


Used by particles: `geyser_base`, `geyser_poof`

Options under a `geyser` section.

| Option | Type |
|:-------|:----:|
| `water-blocks` | Integer |
| `burst-impulse` | Float |


#### `ItemStack`:

Used by particles: `item`

| Option | Type |
|:-------|:----:|
| `material` | [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) |


#### `BlockData`:

Used by particles: `block`, `falling_dust`, `dust_pillar`, `block_crumble`, `block_marker`

| Option | Type |
|:-------|:----:|
| `material` | [Block Data](/SpellEngine/other-data-types/#block-data) |


#### `Color`:


Used by particles:
- `entity_effect` (supports Alpha)
- `tinted_leaves` - since `1.21.5`
- `flash` - since `1.21.9`

| Option | Type | Default |
|:------:|:----:|:-------:|
| `color` | Integer | `0xff0000` |
| `color` | [Color](/SpellEngine/other-data-types/#color) | `color` (1st) |
| `argb-color` | [ARGB color](/SpellEngine/other-data-types/#argb-color) | `color` (2nd) |


#### `shriek`:


| Option | Type | Default |
|:-------|:----:|:-------:|
| `shriek-delay` | Integer | `0` |


#### `sculk_charge`:


| Option | Type | Default |
|:-------|:----:|:-------:|
| `sculk-charge-rotation` | Float | `0` |


#### `dragon_breath`:


| Option | Type | Default |
|:-------|:----:|:-------:|
| `dragon-breath-power` | Float | `1` |



## Example:

```yml
particlecloud:
    spell-class: ".targeted.ParticleCloudSpell"
    particle-name: explosion_normal
    wait-time-ticks: 10
    duration-ticks: 100
    duration-ticks-on-use: 0
    reapplication-delay-ticks: 10
    radius: 3
    radius-on-use: 0
    radius-per-tick: 0.01
    potion-effects:
        - slowness 40 1 true true true
```
