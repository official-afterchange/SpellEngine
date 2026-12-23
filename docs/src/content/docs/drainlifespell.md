---
title: "DrainlifeSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/DrainlifeSpell.java)

```yml
spell-class: ".targeted.DrainlifeSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `delayed` - Plays the effect at the caster's location every animation tick.
* `special` - Plays the effect at the caster's location at the current location of the animation every tick.



## Description:

This spell is used to drain resources from the target. The caster gets nothing when nothing could be taken: cancelled damage, a mob without hunger, an empty food bar... With `take-amt: 0`, nothing is asked for, so `give-amt` is always given.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports Expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `take-type` | Defines what type is taken from the target. | [Drain Type](#drain-types) | `health_points` | `true` |
| `give-type` | Defines what type should be given to the caster. | [Drain Type](#drain-types) | `health_points` | `true` |
| `take-amt` | Amount to take from the target. | Float | `2` | `true` |
| `give-amt` | The amount to give to the caster. | Float | `2` | `true` |
| `power-affects-amount` | Whether the spell's power multiplies the amount taken. | Boolean | `true` | `true` |
| `instant` | Defines if the caster should receive the effect instantly or wait until the animation brings them to the caster. | Boolean | `true` | `true` |
| `animation-speed` | The speed of the spell effect. A smaller number is faster. | Integer | `2` | `true` |
| `show-spell-effect` | Whether to show the animated smoke moving from target to caster. | Boolean | `true` | `true` |
| `spell-on-animation` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast when the animation reaches the caster. | String |  | `false` |


### Drain Types:

* `health_points`:
  | Option | Description | Type | Default | Supports Expressions |
  |:-------|:------------|:----:|:-------:|:--------------------:|
  | `drain-damage-type` | Damage type to use when draining the target of their health. | [Damage Type](/SpellEngine/registry/#damage-type), the behaviour of which is determined by [Damage Type Tags](/SpellEngine/registry/#damage-type-tags) | `player_attack` for players, `mob_attack` for non-players. | `true` |
  | `spell-damage-type` | This custom damage type can be used with the [`ResistSpell`](/SpellEngine/resistspell/) and similar. | String |  | `true` |

* `mana`
* `hunger`
* `experience`



## Example:

```yml
drainlife:
    spell-class: ".targeted.DrainlifeSpell"
    name: drainlife
    spell-icon: ghast_tear
    description: Drain life from your enemy and give it to you.
    cast-item: blaze_rod
    cooldown: 5
    range: 15
    take-type: health
    take-amt: 2
    give-type: health
    give-amt: 2
    animation-speed: 2
    ignore-armor: false
    instant: false
    can-target: players,monsters
    cost:
        - mana 10
    str-cost: 10 mana
    str-cast-self: You drain life from your enemy.
    str-no-target: No target found.
    effects:
        eff1:
            position: special
            effect: particles
            height-offset: 1
            particle-name: redstone
            color: FF0000
            horiz-spread: 0.25
            vert-spread: 0.25
            count: 10
```
