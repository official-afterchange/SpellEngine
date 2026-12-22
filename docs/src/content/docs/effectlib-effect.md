---
title: "Effectlib Effect"
---

**Source Code:** https://github.com/Chronoken/EffectLib

```yml
effect: effectlib
```



## Description:

Allows you to use EffectLib effects in your spells (Effectlib is a library that allows you to create things like particle spheres easily).



## Configuration:

* The top-most EffectLib effect (they can have sub-effects) should hold its configuration under the `effectlib` configuration section. `effectlib` should be on the same level as `position` and the rest of [Spell Effects](/SpellEngine/spell-effects/) options.
* Most of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

### Example:

```yml
sphere:
    spell-class: ".instant.DummySpell"
    effects:
      Effect1:
        position: caster
        effect: effectlib 
        effectlib:
          class: SphereEffect
          # . . .
          subEffect:
            subEffectClass: Sphere
            # . . .
```


### Commonly overridden:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `type`| May be: `delayed`, `instant`, and `repeating`.<br>`delayed` effects are delayed once based on the interval of time specified in the `delay` option.<br>`instant` effects are played once instantly.<br>`repeating` effects are played instantly several times based on the interval of time specified in the `period` option and the number of times specified in the `iterations` option.| String | Varies by effect |
| `period` | How many ticks are in between each iteration. | Integer | `1` |
| `iterations` | How many times the effect is played. | Integer | `0` |
| `particle` | The name of the particle that is displayed. An unknown particle is reported in the console, and the effect keeps its default particle. | [Particle](/SpellEngine/registry/#particle) |  |
| `speed` | The speed of the particle. | Float | `0` |
| `asynchronous` | Generally this shouldn't be changed unless you want to make an async effect synchronous. `TurnEffect` & `JumpEffect` do not support this. | Boolean | `true` |


### Other:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `class` | Defines the effectlib class. A list of these classes can be found [here](/SpellEngine/list-of-effectlib-classes/). | String |  |
| `subEffect` | Sub-effect played at the position of particles of the current effect. You can set `particleCount` to `-1` to disable them. Note that this effect uses `subEffectClass` instead of `class`. Sub-effects may have their own sub-effects. Like other options, it may also be written `sub_effect` or `sub-effect`. | Configuration Section containing an [Effectlib Effect](/SpellEngine/effectlib-effect/) |  |
| `subEffectClass` | Same as `class`. Used when defining a `subEffect`. | String |  |
| `particleData` | This is a still-working precursor for `speed`. | Float | `0` |
| `delay` | A delay before the effect is played (in ticks). | Integer | `0` |
| `duration` | Defined with milliseconds. If set, this will adjust iterations to match the defined delay such that the effect lasts a specific duration. | Integer |  |
| `probability` | Probability that this effect will play on each iteration. | Float (0-1) | `1` |
| `visibleRange` | Display particles to players within this radius. | Float | `32` |
| `autoOrient` | If `true`, and a "target" Location or Entity is set, the two Locations will orient to face one another. | Boolean | `false` |
| `offset` | The x,y,z offset relative to the caster, will not follow where you look. | String | `"0,0,0"` |
| `relativeOffset` | The `x,y,z` offset relative to the caster, will follow where you look. | String | `"0,0,0"` |
| `targetOffset` | Will offset the target location. | String | `"0,0,0"` |
| `yaw`, `yawOffset` | Used to modify the direction of the origin location. | Float | `0` |
| `pitch`, `pitchOffset` | Used to modify the direction of the origin location. | Float | `0` |
| `updateLocations` | If `true`, and a "target" Location or Entity is set, the two Locations will orient to face one another. | Boolean | `true` |
| `updateDirections` | If set to `false`, Entity-bound directions will not update during the Effect. | Boolean | `true` |
| `particleCount` | Amount of particles played in one iteration. Set to `-1` to disable particles - this is useful when using sub-effects. | Integer | `1` |
| `particleOffsetX` | This can be used to apply x offset to spawned particles. | Float | `0` |
| `particleOffsetY` | This can be used to apply y offset to spawned particles. | Float | `0` |
| `particleOffsetZ` | This can be used to apply z offset to spawned particles. | Float | `0` |
| `particleForceShow` | If `true`, players see every particle even when they set particles to "Decreased" or "Minimal" in their options, and from further than 32 blocks away when `visibleRange` is larger. | Boolean | `true` |
| `blockData` | A fake block is placed at the location of the particle for `blockDuration` ticks. | [Block data](/SpellEngine/other-data-types/#block-data) |  |
| `blockDuration` | Fake block duration in server ticks. | Long (number) |  |
| `disappearWithOriginEntity` | Should this effect stop playing if the origin entity becomes invalid? | Boolean | `false` |
| `disappearWithTargetEntity` | Should this effect stop playing if the target entity becomes invalid? | Boolean | `false` |

A list of classes and their specific options can be found here:
* In [this documentation](/SpellEngine/list-of-effectlib-classes/)
* On the [EffectLib's official wiki](http://reference.elmakers.com/#effectlib)


#### Color:

The color of a particle, written as one of:
- A name: `white`, `silver`, `gray`, `black`, `red`, `maroon`, `yellow`, `olive`, `lime`, `green`, `aqua`, `teal`, `blue`, `navy`, `fuchsia`, `purple` or `orange`.
- `random` for a random color, or `arandom` for a random color with a random opacity.
- A hex color, which may be prefixed with `#`, followed by hexadecimal digits (0-9 & a-f), either:
  - 6 for RGB (2 per red, green, and blue, e.g. `"#c0ffee"`)
  - 8 for ARGB (2 per alpha (opacity), red, green, and blue, e.g. `"#80c0ffee"`)
- Decimal values from `0` to `255`: `"red,green,blue"` or `"red,green,blue,alpha"` (e.g. `"192,255,238"`).
- A section with `red`, `green`, `blue` and optionally `alpha`, from `0` to `255`:
  ```yaml
  color:
      red: 192
      green: 255
      blue: 238
  ```

Opacity (alpha) is only used by the particles that support it, such as `entity_effect`.

An invalid color is reported in the console, and the effect keeps its default color.



---
#### Particle-specific options:

##### Simple `Color`:

Used by particles:
- `entity_effect`
- `flash`, `tinted_leaves`

| Option | Description | Type |
|:-------|:------------|:----:|
| `color` | Color of the particle. | [Color](#color) | `ff0000` (red) |
| `colors` | String list of [colors](#color) separated by `,` (or by `;` when they are written `red,green,blue`). A random one is chosen instead of `color`. | String |  |


##### `ItemStack`:

Used by particles: `item`

| Option | Description | Type |
|:-------|:------------|:----:|
| `material` | The item shown by the particle. | [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) |
| `materialData` | **Outdated usage.** Sets the durability damage of the item. | Byte (number) |


##### `BlockData`:

Used by particles:
- `block`, `falling_dust`, `dust_pillar`
- `block_crumble`, `block_marker`

| Option | Type |
|:-------|:----:|
| `material` | [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) |


##### `DustOptions`:

Used by particles: `dust`

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `particleSize` | Size of the particle. | Float | `1` |
| `color` | Color of the particle. | [Color](#color) | `ff0000` (red) |
| `colors` | String list of [colors](#color) separated by `,` (or by `;` when they are written `red,green,blue`). A random one is chosen instead of `color`. | String |  |


##### `Spell`:


Used by particles: `effect`, `instant_effect`

| Option | Description | Type |
|:-------|:------------|:----:|
| `spellPower` | Power of the particle. | Float |
| `color` | Color of the particle. | [Color](#color) |
| `colors` | String list of [colors](#color) separated by `,` (or by `;` when they are written `red,green,blue`). A random one is chosen instead of `color`. | String |


##### `DustTransition`:

Used by particles: `dust_color_transition`

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `particleSize` | Size of the particle. | Float | `1` |
| `color` | Starting color of the particle. | [Color](#color) | `ff0000` (red) |
| `colors` | String list of [colors](#color) separated by `,` (or by `;` when they are written `red,green,blue`). A random one is chosen instead of `color`. | String |  |
| `toColor` | The [color](#color) for a `dust_color_transition` particle to transition to. | String |  |
| `toColors` | String list of [colors](#color) separated by `,` (or by `;` when they are written `red,green,blue`). A random one is chosen instead of `toColor`. | String |  |


##### `Trail`:


Used by particles: `trail`

| Option | Description | Type |
|:-------|:------------|:----:|
| `trailDuration` | How long the trail lasts, in ticks. | Integer |
| `color` | Color of the trail. | [Color](#color) |
| `colors` | String list of [colors](#color) separated by `,` (or by `;` when they are written `red,green,blue`). A random one is chosen instead of `color`. | String |


##### `Vibration`:

Used by particles: `vibration`

| Option | Type |
|:-------|:----:|
| `arrivalTime` | Integer |


##### `shriek`:

| Option | Type |
|:-------|:----:|
| `shriekDelay` | Integer |


##### `sculk_charge`:

| Option | Type |
|:-------|:----:|
| `sculkChargeRotation` | Float |


##### `dragon_breath`:


| Option | Type |
|:-------|:----:|
| `dragonBreathPower` | Float |


##### `Geyser`:


Used by particles: `geyser`, `geyser_plume`

| Option | Type |
|:-------|:----:|
| `geyserWaterBlocks` | Integer |


##### `GeyserBase`:


Used by particles: `geyser_base`, `geyser_poof`

| Option | Type |
|:-------|:----:|
| `geyserWaterBlocks` | Integer |
| `geyserBurstImpulse` | Float |
