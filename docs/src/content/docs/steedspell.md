---
title: "SteedSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/SteedSpell.java)

```yml
spell-class: ".instant.SteedSpell"
```



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `disabled` - Plays the effect at the caster's location when they dismount.



## Description:

Summons a rideable entity.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `type` | [Entity Type](/SpellEngine/registry/#entity-type) | String | `"horse"` | `true` |
| `gravity` | Whether gravity should be applied to the entity. | Boolean | `true` | `true` |
| `has-chest` | Whether mobs with chests should spawn with them. | Boolean | `false` | `true` |
| `jump-strength` | Jump strength for horses. | Double | `1` | `true` |
| `color` | [Horse Color](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Horse.Color.html) | String |  | `true` |
| `style` | [Horse Style](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/Horse.Style.html) | String |  | `true` |
| `armor` | Armor of the horse defined as a [Magic Item String](/SpellEngine/magic-item-string/). | String |  | `false` |
| `str-invalid-type` | Message sent to the caster when the `type` is not an [Entity Type](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/EntityType.html). | [Rich Text](/SpellEngine/expression/#rich-text) | `"Invalid entity type."` | `true` |
| `str-already-mounted` | Message sent to the caster when they try to use this spell while riding an entity. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You are already mounted!"` | `true` |
| `spell-on-spawn` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) which is cast on spawn with the entity or its location as the target if applicable. | String |  | `false` |



## Example:

```yml
steed1:
    spell-class: ".instant.SteedSpell"
    gravity: true
    type: mule
    color: black
    style: none
    has-chest: true
    jump-strength: 0.3
```
