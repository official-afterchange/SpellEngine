---
title: "ModifyCooldownSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/ModifyCooldownSpell.java)

```yml
spell-class: ".targeted.ModifyCooldownSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description

A targeted spell that changes the cooldown of specified spells. 



## Configuration:

* This spell supports [Spell Filter](/SpellEngine/spell-filter/#config) options.
* These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `seconds` | Amount of seconds to remove from cooldowns. This applies before the multiplier is used. | Float | `1` |
| `power-affects-seconds` | Whether the spell's power multiplies `seconds`. | Boolean | `true` |
| `multiplier` | A number to multiply the cooldown by. Accepts decimal inputs. Applied after the seconds have been removed from the cooldown. | Float | `0` |
| `power-affects-multiplier` | Whether the spell's power multiplies the multiplier. | Boolean | `true` |



## Example:

```yml
ModifyCooldown:
    spell-class: ".targeted.ModifyCooldownSpell"
    seconds: 5
    multiplier: 0.3
    spells:
        - Silence
        - Disarm
        - Cleanse
```
