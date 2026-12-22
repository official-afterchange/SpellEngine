---
title: "DamageEmpowerSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/DamageEmpowerSpell.java)

```yml
spell-class: ".buff.DamageEmpowerSpell"
```



## Targeting:

This spell can be cast by/on all living entities.



## Description:

A buff spell that modifies the damage of spells.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever a damage spell is cast with the buff active.



## Configuration:

* This spell supports [Spell Filter](/SpellEngine/spell-filter/#config) options.
* These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `damage-multiplier` | A number to multiply spell damage by. If you want to reduce spell damage, this number should be less than 1. | Float | `1.5` |
| `constant-damage-multiplier` | Defines expression evaluation behaviour. | Boolean | `true` |
| `flat-modifier` | Applies a flat modifier to damage. | Double | `0` |
| `constant-flat-modifier` | Defines expression evaluation behaviour. | Boolean | `true` |



## Example:

```yml
Damage-Empower:
    spell-class: ".buff.DamageEmpowerSpell"
    damage-multiplier: 1.5
    duration: 60
```
