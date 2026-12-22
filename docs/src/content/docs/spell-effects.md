---
title: "Spell Effects"
---

## Description:

Spell effects can be played at selected positions to make the effect play at the start, during or after a spell is cast. For example, you could make lightning strike you when you cast a particle projectile, you could make it cast at the position of the projectile throughout its flight at a set interval, you could make it strike where the projectile lands, etc.

You can define spell effects in the spell option `effects`. This is not where the effect options go, but the effect name section includes all the effect options.

```yml
spell:
    spell-class: ".targeted.DummySpell"
    effects: # <-- Here
      1:
        position: target
        effect: lightning
      2:
        position: caster
        effect: particles
        particle-name: end_rod
        horiz-spread: .5
        vert-spread: .5
        speed: .1
        count: 10
```

The map keys `1` and `2` are the names of the effects. The name of the effect does not matter. You could use them to describe the effect - you could rename `2` to `Particles` if you want. It's just important you don't have two same map keys in a map.

You don't need to map effects to keys, but `effects` may be a list of effect configuration sections:
```yml
spell:
    spell-class: ".targeted.DummySpell"
    effects:
      - position: target
        effect: lightning
      - position: caster
        effect: particles
        particle-name: end_rod
        horiz-spread: .5
        vert-spread: .5
        speed: .1
        count: 10
```



## Configuration:

For a spell effect to load successfully, it needs to have at least a defined [`position`](#effect-positions) and [`effect`](#effect-types) with valid values.

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/SpellEffect.java)

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.


### General Configuration:

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `delay` | Defines delay in ticks before the effect is played. | Integer | `0` | `true` |
| `chance` | Defines the chance of the effect playing, ranging from `(0, 1)`. | Double |  | `true` |
| `z-offset` | Defines offset of the effect location on the Z axis. | Double | `0` | `true` |
| `height-offset` | Same as above, but for the Y axis. | Double | `0` | `true` |
| `forward-offset` | Same as above, but for the X-axis. | Double | `0` | `true` |
| `offset` | Vector offset instead of the above properties. | [Vector](/SpellEngine/other-data-types/#vector) | `"0,0,0"` | `true` |
| `relative-offset` | Same as above, but it's relative. | [Vector](/SpellEngine/other-data-types/#vector) | `"0,0,0"` | `true` |
| `yaw` | Yaw of the effect location. `~` makes it relative to the current yaw. | [Angle](/SpellEngine/other-data-types/#angle) | `~0` | `true` |
| `pitch` | Pitch of the effect location. `~` makes it relative to the current pitch. | [Angle](/SpellEngine/other-data-types/#angle) | `~0` | `true` |
| `modifiers` | [Modifiers](/SpellEngine/modifiers/) which determine whether the spell effect should be played or not. |  |  | `false` |
| `caster-modifiers` | Same as above, but it exclusively checks against the caster of the spell. |  |  | `false` |
| `target-modifiers` | Same as above, but it exclusively checks against the target of the spell. |  |  | `false` |
| `location-modifiers` | Same as above, but it exclusively checks against the targeted location of the spell. |  |  | `false` |


### Effect Positions:

- General positions:

| Position | Description |
|:---------|:------------|
| `start` or `startcast` | Plays when the spell starts casting. This position does not wait for `cast-time` to finish. |
| `caster` or `actor` | Plays the effect at the caster's position on the successful cast. |
| `target` | Plays the effect at the target's position or targeted location if either is found. |
| `startposition`, `startpos`, `pos1`, `position1` | Start the position of a spell which might not be the caster's location. |
| `endposition`, `endpos`, `pos2`, `position2` | Start the position of a spell which might not be the target's location. |
| `line` or `trail` ([Options](#line-position-specific-options)) | If a target or targeted location is present, this position plays the effect as a trail between the caster and the target (or targeted location) in that order. |
| `reverse_line`, `reverseline` or `rline` ([Options](#line-position-specific-options)) | A reverse version of the above. |
| `buff` or `active` ([Options](#buff-position-specific-options)) | Plays the effect at the affected entity until the buff ends. |
| `buffeffectlib` | For EffectLib `effect` types, using this position instead of the one above is highly recommended because instead of recreating the effect every iteration, it asynchronously creates the effect once and updates its location. |
| `orbit` ([Options](#orbit-position-specific-options)) | Plays the effect at the orbit's location until the buff ends. |
| `orbiteffectlib` | For EffectLib `effect` types, using this position instead of the one above is highly recommended because instead of recreating the effect every iteration, it asynchronously creates the effect once and updates its location. |
| `cooldown` | Played if the spell is on cooldown. |
| `missingreagents` | Played if the caster is missing reagents for the spell. |
| `chargeuse` | Played when the spell's `charges` are consumed. |


- Spell-specific positions (supported ones are listed on spell pages):
  - `disabled`
  - `delayed`
  - `special`
  - `projectile`
  - `casterprojectile`/`casterprojectileline` - This position only works with the `effectlibline` effect.
  - `blockdestroy`/`blockdestruction`



#### Line position-specific options:

| Options | Description | Type | Default | Supports expressions |
|:--------|:------------|:----:|:-------:|:--------------------:|
| `max-distance` | If the distance between the two points is greater than the distance defined by this option the effect will not play. | Double | `100` | `true` |
| `distance-between` | Defines the distance before the next effect should be played - until the second point is reached. | Double | `1` | `true` |
| `start-location-height-offset` | Height offset added to the start point of the line. | Double | `0` | `true` |
| `end-location-height-offset` | Height offset added to the end point of the line. | Double | `0` | `true` |


#### Buff position-specific options:

| Options | Description | Type | Default | Supports expressions |
|:--------|:------------|:----:|:-------:|:--------------------:|
| `effect-interval` | The interval in ticks for the effect - the delay to wait before playing it again until the buff ends. | Integer | `20` | `true` |
| `drag-entity` | When using `effect: entity`, it will spawn the entity for each defined tick. If you set this to `true`, it will spawn the entity once and then teleport it until the buff ends. | Boolean | `false` | `true` |
| `mount-entity` | When using `effect: entity` with the `buff` position, spawns the entity once and makes it ride the buffed entity until the buff ends, instead of teleporting it. On another position played on an entity, such as `caster` or `target`, the entities ride that entity for `mount.duration` ticks. The client moves it with the entity, so it never lags behind, even when sprinting or flying. Display entities can be placed and animated with the [mount options](#mount-options). If the entity is dismounted (death, logout, change of world), a new one is spawned and mounted. Takes priority over `drag-entity`. Note: a player who has a passenger cannot be teleported to another world by a plugin, so cross-world teleports fail while such an effect is active. | Boolean | `false` | `true` |


#### Mount options:

Options of the `mount` section, used with `mount-entity: true`. `count` and `visible-to` apply to any entity. The other options only work on display entities (`block_display`, `item_display`, `text_display`), which they move through their transformation.

:::caution
Do not combine `offset` (or an orbit) with a `billboard` other than `fixed`: the client turns the whole transformation of a billboarded display towards the camera, its translation included, so the entity would circle around the player as the camera moves. Use `billboard: fixed` with a model that reads from every side.
:::

Positions are relative to the point where passengers sit, just above the head, unless `anchor` moves it. The entity's own `transformation` from its [entity data](/SpellEngine/entity-data/) is applied first, so a translation that centers a block display (`-0.5,-0.5,-0.5` at scale `1`) keeps it centered while it rotates and scales.

The effect is updated every `effect-interval` ticks, and the client moves the displays smoothly between two updates. For a fluid animation, use an `effect-interval` of `1` or `2`. Keep each update under half a turn: with a speed of `S` degrees per second (variations and multipliers included), `S * effect-interval / 20` must stay below `180`, or the entity turns the wrong way. Brightness, opacity and glow color are not smoothed by the client: they change at each update.

Options are evaluated when the effect starts, and again every `refresh-interval` ticks if it is set. Random values (`random-axis`, `*-variation`) are drawn once per entity: each entity keeps its own when the options are evaluated again.

##### Placement

| Options | Description | Type | Default | Supports expressions |
|:--------|:------------|:----:|:-------:|:--------------------:|
| `count` | Number of entities spawned and mounted. | Integer | `1` | `true` |
| `anchor` | Origin of `offset` and `pivot`: `head` (where passengers sit), `eyes`, `center` (half the entity's height lower) or `feet` (the entity's height lower). Follows the height when the player sneaks or swims. | String | `head` | `true` |
| `offset` | Position of the entity, as `x,y,z`. | Vector | `0,0,0` | `true` |
| `offset-variation` | Moves each entity by a random distance up to this one, in a random direction. | Float | `0` | `true` |
| `pivot` | Point the entities orbit around, as `x,y,z`. | Vector | `0,0,0` | `true` |
| `layout` | `circle`: the entities are spread around the orbit, `orbit.angle-step` apart. `sphere`: they are spread evenly on a sphere around `pivot`, at the distance of `offset`, and the whole sphere turns with the orbit. | String | `circle` | `true` |
| `scale-variation` | Each entity's size is multiplied by `1` plus a random value between minus and plus this one. | Float | `0` | `true` |

##### Following the entity

| Options | Description | Type | Default | Supports expressions |
|:--------|:------------|:----:|:-------:|:--------------------:|
| `follow` | `none`: the axes are the world's. `body` or `head`: the whole animation turns with the body or the head of the buffed entity, and `+z` is in front of it. | String | `none` | `true` |
| `follow-pitch` | With `follow`, also tilts the animation when the entity looks up or down, around its eyes. | Boolean | `false` | `true` |

##### Visibility and appearance

| Options | Description | Type | Default | Supports expressions |
|:--------|:------------|:----:|:-------:|:--------------------:|
| `visible-to` | `everyone`, `owner` (only the buffed player) or `others` (everyone but the buffed player, so the entities never block their view). | String | `everyone` | `true` |
| `items` | List of items given to item displays instead of the entity data's, one per entity. Vanilla item strings or magic items. | String list | | `false` |
| `blocks` | List of blocks given to block displays instead of the entity data's, one per entity. | String list | | `false` |
| `texts` | List of texts given to text displays instead of the entity data's, one per entity, with [MiniMessage](https://docs.advntr.dev/minimessage/format.html) formatting and variables. With `refresh-interval`, the texts are evaluated again, so they can show values that change. | String list | | `false` |
| `appearance-order` | How `items`, `blocks` and `texts` are given: `cycle` (first entity the first value, second the second, and so on) or `random`. | String | `cycle` | `true` |
| `appear-duration` | Ticks for each entity to grow from nothing to its size when it is spawned. | Integer | `0` | `true` |
| `appear-delay-step` | Ticks between the appearance of two entities, so that they appear one after the other. | Integer | `0` | `true` |
| `disappear-duration` | Ticks for the display entities to shrink away when the buff ends. Not played if the buffed entity died or logged out, or when SpellEngine reloads. | Integer | `0` | `true` |
| `disappear-delay-step` | Ticks between the disappearance of two entities, so that they disappear one after the other. | Integer | `0` | `true` |
| `glow-colors` | List of ARGB colors, such as `FFAA00FF`, the glow outline goes through, blending from one to the next. Makes the entities glow. | String list | | `false` |
| `glow-color-period` | Ticks to go from one glow color to the next. | Integer | `40` | `true` |
| `glow-color-step` | Ticks each entity is ahead of the previous one in the glow colors. | Integer | `0` | `true` |

##### Updates

| Options | Description | Type | Default | Supports expressions |
|:--------|:------------|:----:|:-------:|:--------------------:|
| `when-inactive` | What the entities do while the effect's `modifiers` fail: `freeze` (they stop moving), `hide` (they disappear, with the disappear animation, and appear again when the modifiers pass) or `continue` (they keep moving). | String | `freeze` | `true` |
| `duration` | Ticks the entities ride the entity when the effect is played on another position than `buff`, such as `caster` or `target`: for example stars turning above a stunned target. They then disappear with the disappear animation. `when-inactive` does not apply there: the effect's `modifiers` are checked once, when it is played. | Integer | `100` | `true` |
| `refresh-interval` | Ticks between two evaluations of the options, so that options using variables or expressions follow them while the buff lasts: a radius that grows with a variable, a count that changes, a text showing a value... `0` evaluates them once, when the effect starts. `visible-to`, `items` and `blocks` only apply to entities spawned after the change. | Integer | `0` | `true` |

##### Orbit and spin

| Options | Description | Type | Default | Supports expressions |
|:--------|:------------|:----:|:-------:|:--------------------:|
| `orbit.speed` | Speed at which the entities turn around `pivot`, in degrees per second. Negative to turn the other way. | Float | `0` | `true` |
| `orbit.axis` | Axis of the orbit, as `x,y,z`. | Vector | `0,1,0` | `true` |
| `orbit.start-angle` | Angle of the first entity on the orbit, in degrees. | Float | `0` | `true` |
| `orbit.angle-step` | Angle between two entities on the orbit, in degrees, with the `circle` layout. | Float | `360 / count` | `true` |
| `orbit.rotate-entity` | Whether the entity turns with the orbit, like an object fixed to a rotating arm. If `false`, it keeps facing the same way. | Boolean | `true` | `true` |
| `orbit.random-axis` | Gives each entity its own random orbit axis and start angle, at the same distance from `pivot` as `offset`. `orbit.axis`, `orbit.start-angle`, `orbit.angle-step` and `layout` are then not used. | Boolean | `false` | `true` |
| `orbit.speed-variation` | Each entity orbits at `orbit.speed` plus a random value between minus and plus this one, in degrees per second. | Float | `0` | `true` |
| `orbit.stretch` | Multiplies the position on the orbit, as `x,y,z`, to make an ellipse: `1,1,0.5` halves its depth. | Vector | `1,1,1` | `true` |
| `orbit.expand-speed` | Blocks per second added to the distance to the pivot. Negative to shrink, down to the pivot. | Float | `0` | `true` |
| `orbit.max-radius` | Largest distance to the pivot `orbit.expand-speed` can reach. `0` for no limit. | Float | `0` | `true` |
| `spin.speed` | Speed at which the entity turns on itself, in degrees per second. | Float | `0` | `true` |
| `spin.axis` | Axis of the spin, as `x,y,z`. | Vector | `0,1,0` | `true` |
| `spin.random-axis` | Gives each entity its own random spin axis. | Boolean | `false` | `true` |
| `spin.speed-variation` | Each entity spins at `spin.speed` plus a random value between minus and plus this one, in degrees per second. | Float | `0` | `true` |

##### Speed

These multiply the orbit and spin speeds.

| Options | Description | Type | Default | Supports expressions |
|:--------|:------------|:----:|:-------:|:--------------------:|
| `ramp-up` | Ticks for the speeds to grow from `0` to their full value when the effect starts. | Integer | `0` | `true` |
| `sprint-speed-multiplier` | Multiplies the speeds while the buffed player sprints. | Float | `1` | `true` |
| `sneak-speed-multiplier` | Multiplies the speeds while the buffed entity sneaks. | Float | `1` | `true` |

##### Oscillations

`oscillations` is a list of sine waves added to the animation, with these options:

| Options | Description | Type | Default | Supports expressions |
|:--------|:------------|:----:|:-------:|:--------------------:|
| `type` | `position` moves the entity along the axis, by up to `amplitude` blocks. `rotation` tilts it around the axis, by up to `amplitude` degrees. `scale` grows and shrinks it, by up to `amplitude` times its size. `radius` moves it away from and closer to the pivot, by up to `amplitude` blocks. `brightness` changes its light level, by up to `amplitude` levels, from its own `brightness` (`15` if it has none). `opacity` changes the opacity of a text display's text, by up to `amplitude` out of `255`. | String | `position` | `true` |
| `axis` | Axis of the wave, as `x,y,z`. Only for `position` and `rotation`. | Vector | `0,1,0` | `true` |
| `amplitude` | How far the wave goes, in the unit of its `type` (blocks, degrees, times the size...). | Float | `0` | `true` |
| `period` | Duration of a full wave, in ticks. | Float | `40` | `true` |
| `phase` | Start of the wave, in degrees (`90` starts at the top). | Float | `0` | `true` |
| `phase-step` | Added to `phase` for each entity after the first, in degrees, so that they do not all move together. | Float | `0` | `true` |
| `phase-variation` | Each entity's phase is moved by a random value between minus and plus this one, in degrees. | Float | `0` | `true` |

##### Example

Twenty small black concrete cubes swarming around the body, each on its own orbit, faster when sprinting; and a crown of gold nuggets that turns and tilts with the head.

```yaml
effects:
  cubes:
    position: buff
    effect: entity
    mount-entity: true
    effect-interval: 1
    entity:
      entity: block_display
      block: black_concrete
      transformation:
        translation: "-0.075,-0.075,-0.075"
        scale: "0.15,0.15,0.15"
    mount:
      count: 20
      anchor: center
      offset: "1.3,0,0"
      offset-variation: 0.3
      scale-variation: 0.4
      appear-duration: 20
      disappear-duration: 15
      ramp-up: 40
      sprint-speed-multiplier: 2
      orbit:
        speed: 120
        speed-variation: 50
        random-axis: true
      spin:
        speed: 200
        speed-variation: 100
        random-axis: true
  crown:
    position: buff
    effect: entity
    mount-entity: true
    effect-interval: 1
    entity:
      entity: item_display
      item: gold_nugget
      transformation:
        scale: "0.25,0.25,0.25"
    mount:
      count: 8
      offset: "0.3,0.1,0"
      follow: head
      follow-pitch: true
      orbit:
        speed: 50
      oscillations:
        - type: position
          amplitude: 0.04
          period: 20
          phase-step: 45
```

#### Orbit position-specific options:

These options extend [Buff position options](#buff-position-specific-options).

| Options | Description | Type | Default | Supports expressions |
|:--------|:------------|:----:|:-------:|:--------------------:|
| `orbit-x-axis` | Rotate the orbit around this angle on the x-axis. | Float | `0` | `true` |
| `orbit-y-axis` | Rotate the orbit around this angle on the y-axis. | Float | `0` | `true` |
| `orbit-z-axis` | Rotate the orbit around this angle on the z-axis. | Float | `0` | `true` |
| `orbit-radius` | The starting radius of the orbit. | Float | `1` | `true` |
| `orbit-y-offset` | The starting height offset. | Float | `0` | `true` |
| `orbit-horiz-offset` | The starting horizontal offset. | Float | `0` | `true` |
| `orbit-horiz-expand-radius` | The horizontal radius to expand on interval defined by ` orbit-horiz-expand-delay`. | Float | `0` | `true` |
| `orbit-horiz-expand-delay` | The interval in ticks at which to expand the horizontal radius of the orbit - distance is defined by `orbit-horiz-expand-radius`. | Integer | `0` | `true` |
| `orbit-vert-expand-radius` | The vertical radius to expand on interval defined by `orbit-vert-expand-delay`. | Float | `0` | `true` |
| `orbit-vert-expand-delay` | The interval in ticks at which to expand the vertical radius of the orbit. Distance is defined by `orbit-vert-expand-radius`. | Integer | `0` | `true` |
| `orbit-seconds-per-revolution` | Duration of one full cycle of the orbit defined in seconds. | Float | `3` | `true` |


### Effect Types:

* [`armorstand`](/SpellEngine/armorstand-effect/)
* [`beam`](/SpellEngine/beam-effect/) - Use this with `position: line`.
* [`actionbartext`](/SpellEngine/action-bar-text-effect/)
* [`blockbreak`](/SpellEngine/block-break-effect/)
* [`bossbar`](/SpellEngine/boss-bar-effect/)
* [`broadcast`](/SpellEngine/broadcast-effect/)
* [`cloud`](/SpellEngine/cloud-effect/)
* [`completeusingitem`](/SpellEngine/complete-using-item-effect/)
* `dragondeath` - Creates the visual of an ender dragon death.
* [`ender`](/SpellEngine/ender-effect/)
* [`entity`](/SpellEngine/entity-effect/)
* [`experience`](/SpellEngine/experience-effect/)
* [`explosion`](/SpellEngine/explosion-effect/)
* [`fireworks`](/SpellEngine/firework-effect/)
* [`floatingtext`](/SpellEngine/floating-text-effect/)
* [`itemcooldown`](/SpellEngine/item-cooldown-effect/)
* [`itemspray`](/SpellEngine/item-spray-effect/)
* [`light`](/SpellEngine/light-effect/)
* [`lightning`](/SpellEngine/lightning-effect/)
* [`nova`](/SpellEngine/nova-effect/)
* [`particles`](/SpellEngine/particles-effect/)
* [`particlespersonal`](/SpellEngine/particles-personal-effect/)
* [`particlecloud`](/SpellEngine/particle-cloud-effect/)
* [`potion`](/SpellEngine/potion-effect/)
* [`smokeswirl`](/SpellEngine/smoke-swirl-effect/)
* [`smoketrail`](/SpellEngine/smoke-trail-effect/)
* [`sound`](/SpellEngine/sound-effect/)
* [`soundpersonal`](/SpellEngine/sound-personal-effect/)
* [`spawn`](/SpellEngine/spawn-effect/)
* [`splash`](/SpellEngine/splash-potion-effect/)
* [`startusingitem`](/SpellEngine/start-using-item-effect/)
* [`stopusingitem`](/SpellEngine/stop-using-item-effect/)
* [`swinghand`](/SpellEngine/swing-hand-effect/)
* [`title`](/SpellEngine/title-effect/)
* [`toast`](/SpellEngine/toast-effect/)
* [`effectlib`](/SpellEngine/effectlib-effect/)
* [`effectlibline`](/SpellEngine/effectlib-line-effect/) - Use this when you're using `position: line` or `casterprojectile`.
* `effectlibentity` - Use this effect when you want the effect to follow the entity while playing.
