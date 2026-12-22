---
title: "SeeHealthSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/SeeHealthSpell.java)

```yml
spell-class: ".buff.SeeHealthSpell"
```



## Targeting:

This spell can only be cast by/on players.



## Description:

A buff spell that allows players to see their target's health bar.



## Buff Uses:

Buff spell doesn't have [Uses](/SpellEngine/buff-spell/#uses).



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `bar-size` | Size of the health bar | Integer | `20` | `true` |
| `constant-bar-size` | Defines expression evaluation behaviour. | Boolean | `true` | `true` |
| `update-interval` | The interval between the bar update | Integer | `5` | `false` |
| `symbol` | Symbol used to create the bar | String | `"="` | `true` |
| `constant-symbol` | Defines expression evaluation behaviour. | Boolean | `true` | `true` |



## Example:

```yml
SeeHealth:
    spell-class: ".buff.SeeHealthSpell"
    cooldown: 300
    duration: 60
    symbol: "="
    bar-size: 20
    update-interval: 5
    str-fade: You cant see health bars anymore.
```
