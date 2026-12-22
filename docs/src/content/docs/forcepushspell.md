---
title: "ForcepushSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/ForcepushSpell.java)

```yml
spell-class: ".instant.ForcepushSpell"
```



## Description:

Instant spell. Pushes away nearby entities from the caster.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `radius` | Radius of the push. | Double | `3` |
| `pushback-force` | Force of the push. | Double | `30` |
| `additional-vertical-force` | Additional vertical force of the push. | Double | `15` |
| `max-vertical-force` | Max vertical force of the push. | Double | `20` |
| `power-affects-force` | Whether the spell's power multiplies the force. | Boolean | `true` |
| `add-velocity-instead` | Whether the spell should add velocity instead of setting it. | Boolean | `false` |



## Example:

```yml
forcepush:
    spell-class: ".instant.ForcepushSpell"
    name: forcepush
    cast-item: stick
    cooldown: 20
    radius: 8
    pushback-force: 20
    additional-vertical-force: 20
    max-vertical-force: 20
    description: Pushes away nearby enemies.
    cost:
        - mana 75
        - redstone 5
    str-cost: 75 mana, 5 redstone dust.
    str-cast-self: You push everyone away!
```
