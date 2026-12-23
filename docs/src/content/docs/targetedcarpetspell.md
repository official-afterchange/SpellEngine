---
title: "TargetedCarpetSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/CarpetSpell.java)

```yml
spell-class: ".targeted.CarpetSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

Summon a block at the [targeted location](/SpellEngine/spell-configuration/#block-target) which when stepped on will be restored and cast the spell on the target that stepped on it. It can be used to make spells like landmines.


## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `block` | [Block material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) the platform is made of. | String | `"white_carpet"` | `true` |
| `radius` | Radius of the platform (in blocks). | Integer | `1` | `true` |
| `duration` | Duration of the platform (int ticks). | Integer | `0` | `true` |
| `touch-check-interval` | Defines how often in server ticks it should check players touching the carpet. | Integer | `3` | `false` |
| `circle` | Defines whether the carpets should form a circle. | Boolean | `false` | `true` |
| `check-plugins` | When a player casts the spell, whether a block place event is called for each block, so that protection plugins can refuse it. Refused blocks are left out. | Boolean | `true` | `true` |
| `remove-on-touch` | Defines whether the carpets should disappear when someone touches it. | Boolean | `true` | `true` |
| `power-affects-radius` | Whether the spell's power multiplies the radius. | Boolean | `true` | `true` |
| `spell-on-touch` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast when someone touches the carpet. | String | `""` | `false` |



## Example:

```yml
carpet:
    spell-class: ".targeted.CarpetSpell"
    range: 100
    block: white_carpet
    radius: 2
    duration: 200
    touch-check-interval: 20
    remove-on-touch: true
    circle: true
```
