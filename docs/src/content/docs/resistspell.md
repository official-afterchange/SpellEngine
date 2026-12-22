---
title: "ResistSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/ResistSpell.java)

```yml
spell-class: ".buff.ResistSpell"
```



## Targeting:

This spell can be cast by/on all living entities.



## Description:

A buff spell that reduces the amount of damage taken from specified sources.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever the entity resists a spell.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `multiplier` | Defines how much to reduce the damage taken. Accepts decimal values; use a number below 1 to make it reduce damage. 0.5, for example, will reduce incoming damage by 50%. | Float | `0.5` | `true` |
| `power-affects-multiplier` | Whether the spell's power multiplies the multiplier. | Boolean | `true` | `true` |
| `constant-multiplier` | Defines expression evaluation behaviour. | Boolean | `true` | `true` |
| `flat-modifier` | Applies a flat modifier to damage. | Double | `0` | `true` |
| `power-affects-flat-modifier` | Whether the spell's power multiplies the flat modifier. | Boolean | `true` | `true` |
| `constant-flat-modifier` | Defines expression evaluation behaviour. | Boolean | `true` | `true` |
| `spell-damage-types` | A filter list of damage tags. You can list `*` to filter all damage types. | String List | | `false` |
| `damage-types` | `true` for all types, otherwise a list of [Damage Types](/SpellEngine/registry/#damage-type) or [Damage Type Tags](/SpellEngine/registry/#damage-type-tags) (prepend with `#`).<br><br>This may be a string [Predicate](/SpellEngine/other-data-types/#predicate) of previously mentioned values. | | `false` | `false` |



## Example:

```yml
Pavise:
    spell-class: ".buff.ResistSpell"
    duration: 6
    toggle: false
    str-cast-self: "**Pavise**"
    str-fade: "&7**Pavise Over**"
    damage-types: [player_attack, mob_attack]
    multiplier: 0.5
```
