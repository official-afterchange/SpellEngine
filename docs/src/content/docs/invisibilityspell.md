---
title: "InvisibilitySpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/InvisibilitySpell.java)

```yml
spell-class: ".buff.InvisibilitySpell"
```



## Targeting:

This spell can be cast by/on any living entity.



## Description:

A buff spell that makes the entity completely invisible to all entities.



## Buff Uses:

The buff spell doesn't have [Uses](/SpellEngine/buff-spell/#uses).



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `prevent-pickups` | Stop the caster from picking up any items while vanishing. | Boolean | `true` |
| `mob-radius` | If any creature is within the radius and targets you, its target is set to null | Double | `30` |



## Example:

```yml
Vanish:
    spell-class: ".buff.InvisibilitySpell"
    permission-name: assassin
    cooldown: 12
    cost:
        - mana 25
    use-cost:
        - mana 5
    use-cost-interval: 1
    str-cost: 25 mana, plus 5 mana per second
    toggle: true
    prevent-pickups: true
    cancel-on-give-damage: true
    cancel-on-take-damage: true
    cancel-on-logout: true
    cancel-on-spell-cast: true
    str-cast-self: "You vanish!"
    str-cast-others: "%a vanishes!"
    str-fade: "&7You are visible again."
```
