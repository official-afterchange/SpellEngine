---
title: "SpellHasteSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/SpellHasteSpell.java)

```yml
spell-class: ".buff.SpellHasteSpell"
```



## Targeting:

This spell can be cast by/on all living entities.



## Description:

A buff spell that changes cooldown and cast times. It only acts on casts that go ahead: a cast on cooldown, without its reagents or cancelled does not use the buff.



## Buff Uses:

Buff spell doesn't have [Uses](/SpellEngine/buff-spell/#uses).



## Configuration:

* This spell supports [Spell Filter](/SpellEngine/spell-filter/#config) options.
* These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Options | Description | Type | Default |
|:--------|:------------|:----:|:-------:|
| `cast-time-mod-amt` | As a percentage, the amount to change the cast time. A negative number reduces the cast time, while a positive number will increase it. | Float | `-25` |
| `power-affects-cast-time-mod-amt` | Whether the spell's power multiplies the cast time modifier. | Boolean | `true` |
| `constant-cast-time-mod-amt` | Defines expression evaluation behaviour. | Boolean | `true` |
| `cooldown-mod-amt` | The amount to change the cooldown by, as a percentage. A negative number reduces the cooldown, while a positive number will increase it. | Float | `-25` |
| `power-affects-cooldown-mod-amt` | Whether the spell's power multiplies the cooldown modifier. | Boolean | `true` |
| `constant-cooldown-mod-amt` | Defines expression evaluation behaviour. | Boolean | `true` |



## Example:

```yml
SpellHaste:
      spell-class: ".buff.SpellHasteSpell"
      cooldown: 60
      duration: 15
      cast-time-mod-amt: -50
      cooldown-mod-amt: -50
      cost:
        - 331 3
      str-cost: 3 redstone dust
      str-cast-self: Your mind quickens, allowing you to cast faster!
      str-fade: Your mind slows again.
```
