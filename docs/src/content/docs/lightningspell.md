---
title: "LightningSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/LightningSpell.java)

```yml
spell-class: ".targeted.LightningSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that casts a lightning strike on the targeted entity (if `require-entity-target` is `true`) or [targeted block](/SpellEngine/spell-configuration/#block-target).



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `additional-damage` | The amount of damage to deal on the secondary hit that comes with vanilla lightning strikes. | Double | `0` |
| `power-affects-additional-damage` | Whether the spell's power multiplies the additional damage. | Boolean | `true` |
| `zap-pigs` | Defines whether the bolt should be able to turn pigs into zombie pig men. | Boolean | `true` |
| `no-damage` | Defines whether the lightning effect should only be an effect. | Boolean | `false` |
| `check-plugins` | Defines whether the spell should check damage-related plugins. | Boolean | `true` |
| `charge-creepers` | Defines whether the bolt should be able to charge creepers. | Boolean | `true` |
| `transform-entities` | When `false`, the lightning will not transform entities (turn villagers to witches, pigs to zombified piglins, etc.). | Boolean | `true` |
| `require-entity-target` | Defines whether to require a target to strike the lightning bolt on, or to target the ground. | Boolean | `false` |



## Example:

```yml
lightning:
    spell-class: ".targeted.LightningSpell"
    name: lightning
    description: Call down lightning.
    cast-item: blaze_rod
    cooldown: 15
    range: 20
    additional-damage: 0
    no-damage: false
    require-entity-target: false
    check-plugins: true
    cost:
        - mana 15
    str-cost: 15 mana
    str-cast-self: You call down lightning.
    str-cast-others: "%a calls down lightning."
    str-no-target: No target found.
```
