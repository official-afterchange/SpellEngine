---
title: "ClaritySpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/ClaritySpell.java)

```yml
spell-class: ".buff.ClaritySpell"
```


## Targeting:

This spell can be cast by/on all living entities.



## Description:

A buff spell that modifies the reagent cost of spells cast while it's active. It only acts on casts that go ahead: a cast on cooldown, without its reagents or cancelled does not use the buff.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever a spell is cast with the buff active.



## Configuration:

* This spell supports [Spell Filter](/SpellEngine/spell-filter/#config) options.
* These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `multiplier` | A number to multiply spell costs by. If you want to reduce spell costs, this number should be less than 1. | Float | `0.5` |
| `power-affects-multiplier` | Whether the spell's power multiplies the multiplier. | Boolean | `true` |
| `constant-multiplier` | Defines expression evaluation behaviour. | Boolean | `true` |



## Example:

```yml
Clarity:
    spell-class: ".buff.ClaritySpell"
    multiplier: 0.5
    duration: 60
```
