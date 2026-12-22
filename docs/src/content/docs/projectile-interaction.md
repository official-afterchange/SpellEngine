---
title: "Projectile Interaction"
---

:::note
Currently only spells of the same spell class can interact with each other.
:::

Interactions are an `interaction` list defining what happens when the spell collides.



Interactions can either be in string or config form, the latter giving more control over the behaviour of the interaction.


#### String:

Follows format <code>[\<interactSpellFilter\>](/SpellEngine/spell-filter/#legacy-string) [\<collisionSpell\>](/SpellEngine/spell-chaining/#sub-spells)</code>.


#### Config:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `with` | A spell filter determining which spells this spell may interact with. | Spell Filter [Legacy String](/SpellEngine/spell-filter/#legacy-string) or [Config](/SpellEngine/spell-filter/#config) |  |
| `collision-spell` | Sub-spell to cast on collision. | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) |  |
| `stop-causing` | Stop the spell that caused the interaction (this spell). | Boolean | `true` |
| `stop-with` | Stop the spell that was interacted with. | Boolean | `true` |
| `can-interact` | List of valid projectile casters this spell interacts with. Overrides `allow-caster-interact` on `ParticleProjectileSpell` if defined. | [Valid Target List](/SpellEngine/valid-target-list/#mixed) |  |


### Example:

```yml
 interactions:
    # String-based
    - otherProjectile collisionSpell
    # Config-based:
    - with: otherProjectile
      collision-spell: collisionSpell
      can-interact: self
 ```
