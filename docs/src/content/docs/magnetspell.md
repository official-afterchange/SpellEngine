---
title: "MagnetSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/MagnetSpell.java)

```yml
spell-class: ".instant.MagnetSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `projectile` - Plays the effect at the item's position.



## Description:

A spell that pulls nearby items to you.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `radius` | Radius of the magnet spell. | Double | `5` |
| `power-affects-radius` | Whether the spell's power multiplies the radius. | Boolean | `true` |
| `velocity` | The velocity the items are being pulled at. | Double | `1` |
| `power-affects-velocity` | Whether the spell's power multiplies the velocity. | Boolean | `true` |
| `resolve-velocity-per-item` | Defines expression evaluation behaviour. | Boolean | `true` |
| `teleport-items` | Whether to teleport the items to you or not (ignores velocity). | Boolean | `false` |
| `force-pickup` | Whether to force the pickup of the items or not. | Boolean | `false` |
| `remove-item-gravity` | Whether to remove gravity from items or not. | Boolean | `false` |
| `remove-item-friction` | Removes friction experienced with the air and ground. | Boolean | `false` |



## Example:

```yml
magnet:
  spell-class: ".instant.MagnetSpell"
  name: magnet
  cooldown: 2
  cast-item: stick
  cost:
    - mana 20
    - coal 1
  str-cost: "20 mana, 1 coal"
  radius: 5
  velocity: 1
  teleport-items: false
  force-pickup: false
  remove-item-gravity: false
```
