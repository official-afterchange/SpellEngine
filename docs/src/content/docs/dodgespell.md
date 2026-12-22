---
title: "DodgeSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/DodgeSpell.java)

```yml
spell-class: ".buff.DodgeSpell"
```



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `delayed` - Plays the effect at the teleport location.
* `special` - Plays the effect at the caster's location when they doge a projectile.



## Targeting:

This spell can be cast by/on all living entities.



## Description:

A buff spell that makes the entity dodge an incoming [`ParticleProjectileSpell`](/SpellEngine/particleprojectilespell/) by teleportation.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever the entity dodges a projectile.



## Configuration:

* This spell supports [Spell Filter](/SpellEngine/spell-filter/#config) options.
* Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports Expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `distance` | Distance away from the projectile where the player will be teleported. | Double | `2` | `true` |
| `constant-distance` | Defines expression evaluation behaviour. | Boolean | `true` | `true` |
| `spell-before-dodge` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to be cast at the caster location before the dodge. | String |  | `false` |
| `spell-after-dodge` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to be cast at the caster location after the dodge. | String |  | `false` |



## Example:

```yml
dodge:
    spell-class: ".buff.DodgeSpell"
    toggle: true
    duration: 20
    distance: 2
    spells:
        - particleProjectileSpellName
```
