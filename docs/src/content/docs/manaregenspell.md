---
title: "ManaRegenSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/ManaRegenSpell.java)

```yml
spell-class: ".buff.ManaRegenSpell"
```



## Targeting:

This spell can only be cast by/on players.



## Description:

A buff spell that increases the player's mana regen rate.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment on mana regen event.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `regen-mod-amt` | The amount of additional mana to receive each mana regen "tick". | Integer | `3` |
| `constant-regen-mod-amt` | Defines expression evaluation behaviour. | Boolean | `true` |



## Example:

```yml
ManaRegen:
    spell-class: ".buff.ManaRegenSpell"
    description: Increase mana regeneration for a time.
    cooldown: 300
    duration: 60
    regen-mod-amt: 3
    str-cast-self: Your thoughts race and flow with ease!
    str-fade: Your mind returns to normal.
```
