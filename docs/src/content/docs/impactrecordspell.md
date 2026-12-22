---
title: "ImpactRecordSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/ImpactRecordSpell.java)

```yml
spell-class: ".buff.ImpactRecordSpell"
```

## Targeting:
This spell can be cast by/on all living entities.

## Description:
While active, the spell saves the internal spell name of spells that the entity gets targeted by in a string variable.

## Buff Uses:
Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever the entity is targeted.

## Configuration:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `variable-name` | Variable that stores the internal name of the last spell that hit the player. | String |  |
| `record-cancelled` | Defines whether the spell should record cancelled spells too. | Boolean | `false` |
| `filter` | Which spells are recorded. | [Spell Filter Config](/SpellEngine/spell-filter/#config) and, [Spell Filter String](/SpellEngine/spell-filter/#string) | |

## Example:
```yml
variables:
    recordedSpell:
        type: playerstring

record:
    spell-class: ".buff.ImpactRecordSpell"
    duration: 100
    variable-name: recordedSpell
    filter:
        denied-spell-tags:
            - NotRecordable
```
