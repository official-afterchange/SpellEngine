---
title: "DamageSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/DamageSpell.java)

```yml
spell-class: ".targeted.DamageSpell"
```




## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `true` |



## Description:

Damage spell, utilising Vanilla damage types to control aspects of how the damage is applied to the target.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `damage` | Specifies the amount of damage to deal. | Double | `4` |
| `damage-type` | Specifies which **damage type** to deal damage with. Its side effects are determined by what [damage type tag](/SpellEngine/registry/#damage-type-tags) it's in, which [you can edit with a data pack](/SpellEngine/damage-side-effects/). | [Damage Type](/SpellEngine/registry/#damage-type) | `player_attack` for players, `mob_attack` for non-players, and `generic` for no caster. |
| `credit-caster` | Specifies if the damage should be credited to the caster. | Boolean | `true` |
| `spell-damage-type` | Optional tag used in other spells. | String |  |



## Example:

```yml
damage:
    spell-class: ".targeted.DamageSpell"
    damage: 4
    damage-type: player_attack
    credit-caster: true
    spell-damage-type: ""
```
