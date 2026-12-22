---
title: "PurgeSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/PurgeSpell.java)

```yml
spell-class: ".instant.PurgeSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

An instant spell that kills all monsters and animals around you.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `radius` | Radius of the spell. | Double | `15` | `true` |
| `power-affects-radius` | Whether the spell's power multiplies the radius. | Boolean | `true` | `true` |
| `entities` | You can optionally restrict the spell to a list of [entity types](/SpellEngine/registry/#entity-type). | String List |  | `false` |



## Example:

```yml
purge:
    spell-class: ".instant.PurgeSpell"
    cast-item: bone
    cooldown: 60
    radius: 8
    can-target: monsters,animals
    cost:
        - mana 50
    str-cost: 50 mana
    str-cast-self: You purge all life around you.
    str-cast-others: "%a purges all nearby life."
```
