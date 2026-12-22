---
title: "EmpowerSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/EmpowerSpell.java)

```yml
spell-class: ".buff.EmpowerSpell"
```



## Targeting:

This spell can be cast by/on all living entities.



## Description:

A buff spell that increases the spell power of spells cast while it's active by a multiplier. It only acts on casts that go ahead: a cast on cooldown, without its reagents or cancelled does not use the buff.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever a spell's power is modified.



## Configuration:

* This spell supports [Spell Filter](/SpellEngine/spell-filter/#config) options.
* These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `power-multiplier` | The amount to multiply spell power by. 1 means the spell power stays the same. | Float | `1.5` |
| `max-power-multiplier` | The maximum you can multiply your spell power to. Useful to prevent stacking. | Float | `1.5` |
| `constant-multiplier` | Defines expression evaluation behaviour. | Boolean | `true` |
| `power-affects-multiplier` | Whether the spell's power multiplies the multiplier. | Boolean | `true` |



## Example:

```yml
Empower:
    spell-class: ".buff.EmpowerSpell"
    power-multiplier: 2.0
    max-power-multiplier: 4.0
    duration: 10
    str-cast-self: "You feel empowered."
    str-cast-others: "%a powers up!"
```
