---
title: "ExplodeSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/ExplodeSpell.java)

```yml
spell-class: ".targeted.ExplodeSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

This spell creates an explosion at the [targeted block](/SpellEngine/spell-configuration/#block-target).



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `explosion-size` | Size of the explosion. | Float | `4` |
| `power-affects-explosion-size` | Whether the spell's power multiplies the explosion size. | Boolean | `true` |
| `backfire-chance` | Chance, out of `10000`, that the explosion happens at the caster instead of the target. `0` never backfires. | Integer | `0` |
| `damage-multiplier` | Multiplies the damage the explosion deals. `0` keeps the vanilla damage. | Float | `0` |
| `power-affects-damage-multiplier` | Whether the spell's power multiplies the damage multiplier. | Boolean | `true` |
| `add-fire` | Whether fire should be added into the explosion. | Boolean | `false` |
| `simulate-tnt` | Whether the explosion should simulate tnt. | Boolean | `true` |
| `ignore-cancelled` | Whether a cancelled explosion should be ignored. | Boolean | `false` |
| `prevent-block-damage` | Whether the explosion should prevent blocks from taking damage. | Boolean | `false` |
| `prevent-player-damage` | Whether the explosion should prevent players from taking damage. | Boolean | `false` |
| `prevent-animal-damage` | Whether the explosion should prevent animals from taking damage. | Boolean | `false` |



## Example:

```yml
explode:
    spell-class: ".targeted.ExplodeSpell"
    name: explode
    spell-icon: tnt
    description: Create an explosion.
    cast-item: blaze_rod
    cooldown: 30
    range: 25
    explosion-size: 4
    backfire-chance: 3
    prevent-block-damage: false
    prevent-player-damage: false
    damage-multiplier: 10
    add-fire: false
    simulate-tnt: true
    ignore-cancelled: false
    cost:
        - mana 40
        - gunpowder 1
    str-cost: 40 mana and 1 gunpowder
    str-no-target: You cannot create an explosion there.
    str-cast-self: Boom!
    str-cast-others: Boom!
```
