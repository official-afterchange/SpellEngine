---
title: "ReflectSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/ReflectSpell.java)

```yml
spell-class: ".buff.ReflectSpell"
```



## Targeting:

This spell can be cast by/on all living entities.



## Description:

A buff spell that sends the spells aimed at the entity back to their caster, whatever kind of spell they are:

- **Spells targeting the entity** (Damage, Pain, Stun, spells cast by an area spell on each target...): the caster and the target are swapped, so the spell hits its caster.
- **Projectiles and beams** ([`BeamSpell`](/SpellEngine/beamspell/), [`BlockBeamSpell`](/SpellEngine/blockbeamspell/), [`ProjectileSpell`](/SpellEngine/projectilespell/), [`HomingMissileSpell`](/SpellEngine/homingmissilespell/), [`HomingProjectileSpell`](/SpellEngine/homingprojectilespell/), [`ItemProjectileSpell`](/SpellEngine/itemprojectilespell/), [`ParticleProjectileSpell`](/SpellEngine/particleprojectilespell/), [`VolleySpell`](/SpellEngine/volleyspell/)): redirected towards their caster on impact.
- **Spells aimed at a location** within `location-radius` of the entity (lightning, explosions, spells cast at a block...): the location is moved next to the caster, at the same offset. A spell the caster aims at their own feet (an aura, a nova) is left alone.
- **Spell damage that reaches the entity any other way** (an explosion, a falling block...): the entity takes nothing and the caster takes the damage instead. See `reflect-damage`.

Spells the entity casts itself, spells cast without a caster and the reflect spell itself are never reflected. Beneficial spells (`beneficial: true`) are not reflected unless `reflect-beneficial` is true.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever a spell is reflected.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `reflectable-spells` | [Spell filter](/SpellEngine/spell-filter/) of the spells that can be reflected. Leave it out to reflect every spell. | [Spell Filter](/SpellEngine/spell-filter/) |  | `false` |
| `shield-breakers` | List of spell names that, if aimed at the entity, turn the reflect off instead of being reflected. | String List |  | `false` |
| `delayed-reflection-spells` | List of spells that are let through when they target the entity, to be reflected on impact instead. `HomingMissileSpell` and `HomingProjectileSpell` spells are always handled this way. | String List |  | `false` |
| `delayed-reflection-spells-use-payload-shield-breaker` | Whether a projectile listed in `shield-breakers`, or carrying a spell that is, turns the reflect off on impact. | Boolean | `true` | `true` |
| `location-radius` | How close to the entity a spell's target location must be to be reflected. `0` turns off the reflection of location spells. | Double | `2` | `true` |
| `reflect-damage` | Whether spell damage that reaches the entity without targeting it is dealt to the caster instead. | Boolean | `true` | `true` |
| `reflect-beneficial` | Whether beneficial spells are reflected too. | Boolean | `false` | `true` |
| `reflected-spell-power-multiplier` | Power multiplier for the reflected spell. For reflected damage, multiplies the damage. | Float | `1` | `true` |
| `constant-reflected-spell-power-multiplier` | If false, `reflected-spell-power-multiplier` is evaluated again at each reflection, with the spell's caster as the target. | Boolean | `true` | `true` |
| `power-affects-reflected-power` | Whether the reflected spell power should be multiplied by the Reflect's power. Its old name, `spell-power-affects-reflected-power`, still works. | Boolean | `false` | `true` |
| `spell-on-reflect` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast by the entity at the caster each time a spell is reflected. | String |  | `false` |



## Example:

```yml
reflect:
    spell-class: ".buff.ReflectSpell"
    duration: 10
    num-uses: 5
    reflected-spell-power-multiplier: 0.75
    shield-breakers: [shield_breaker]
    spell-on-reflect: reflect_sound
    reflectable-spells:
        denied-spells: [ultimate]
```
