---
title: "FrostWalkSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/FrostwalkSpell.java)

```yml
spell-class: ".buff.FrostwalkSpell"
```



## Targeting:

This spell can be cast by/on all living entities.



## Description:

A buff spell that turns water source blocks beneath the entity into ice, similar to Frost Walker enchants, only customizable size.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever the entity moves.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `size` | The size of the circle that freezes. | Integer | `2` |
| `leave-frozen` | Whether to make the ice the caster creates permanent. | Boolean | `false` |
| `check-plugins` | When a player has the buff, whether a block place event is called for each block, so that protection plugins can refuse it. Refused blocks are left out. | Boolean | `true` |



## Example:

```yml
Frostwalker:
    spell-class: ".buff.FrostwalkSpell"
    size: 2
    leave-frozen: true
    duration: 5
```
