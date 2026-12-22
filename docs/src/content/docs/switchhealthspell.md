---
title: "SwitchHealthSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/SwitchHealthSpell.java)

```yml
spell-class: ".targeted.SwitchHealthSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that allows you to switch health with an enemy.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `require-greater-health-percent` | Defines whether to require that the caster have a higher health percentage than the target. | Boolean | `false` |
| `require-lesser-health-percent` | Defines whether to require that the caster have a lower health percentage than the target. | Boolean | `false` |



## Example:

```yml
switchhealth:
    spell-class: ".targeted.SwitchHealthSpell"
    range: 10
    can-target: players,nonplayers
```
