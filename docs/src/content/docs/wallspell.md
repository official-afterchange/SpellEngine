---
title: "WallSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/WallSpell.java)

```yml
spell-class: ".targeted.WallSpell"
```

:::note
Until `1.1.0`, WallSpell was `.instant.WallSpell`. That name was removed in `2.0.0`: use `.targeted.WallSpell`.
:::



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

A spell used to create walls. The spell determines that a wall can be made if the only blocks within `range` are [transparent blocks](/SpellEngine/spell-configuration/#block-target).



## Configuration:

* Use [general `range` options](/SpellEngine/spell-configuration/#targeting-options) to control distance of the wall.
* Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports Expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `wall-types` | List of [block types](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) the wall is made of. | String List |  | `false` |
| `str-no-target` | Message sent to the caster when it's unable to create a wall. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Unable to create a wall."` | `true` |
| `str-at-cap` | Message sent to the caster when they have reached `cap-per-entity`. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You have too many effects at once."` | `true` |
| `spell-on-break` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) which is casted at the broken wall block. | String |  | `false` |
| `y-offset` | Start height location | Integer | `-1` | `true` |
| `wall-width` | How many blocks wide? | Integer | `5` | `true` |
| `power-affects-wall-width` | Whether the spell's power multiplies the wall width. | Boolean | `true` | `true` |
| `wall-depth` | How thick the wall is. | Integer | `1` | `true` |
| `wall-height` | Height of the wall. | Integer | `3` | `true` |
| `power-affects-wall-height` | Whether the spell's power multiplies the wall height. | Boolean | `true` | `true` |
| `wall-duration` | how many ticks the wall is activated for. | Integer | `15` | `true` |
| `power-affects-wall-duration` | Whether the spell's power multiplies the wall duration. | Boolean | `true` | `true` |
| `cap-per-entity` | If too many walls are placed, the spell fails with the message from `str-at-cap`. | Integer | `1` | `false` |
| `check-plugins` | Whether it should check world-related plugins. | Boolean | `true` | `true` |
| `prevent-drops` | Whether it should prevent block drops from the wall, broken by a player or by an explosion. | Boolean | `true` | `true` |
| `always-on-ground` | Whether the wall should always be spawned at the ground. | Boolean | `false` | `true` |
| `prevent-breaking` | Whether the wall is unable to break, also by an explosion. | Boolean | `false` | `true` |
| `check-plugins-per-block` | Whether it should check world-related plugins. | Boolean | `true` | `true` |



## Example:

```yml
wall:
    spell-class: ".targeted.WallSpell"
    description: Creates a temporary wall to block your enemies.
    cast-item: stick
    cooldown: 15
    range: 3
    wall-width: 5
    wall-height: 3
    wall-types:
        - stone
        - cobblestone
    wall-duration: 100
    cost:
        - mana 12
        - stone 2
    str-cost: 12 mana and 2 stone
    str-no-target: Unable to create a wall.
```
