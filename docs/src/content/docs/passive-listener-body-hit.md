---
title: "Passive Listener Body Hit"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/BodyHitListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `bodyhit`

Since `1.0-Beta-9`.



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

The listener activates when an entity is hit, and knows **which part of the body** was hit and **from which side** the hit came. Use one trigger per part and side to react differently (a shield on the left arm, a weak spot on the back, a headshot...).

Minecraft gives an entity a single box, so the parts are zones of that box, in the entity's own frame (it turns with the entity):

| Part | Zone |
|:-----|:-----|
| `head` | Top quarter of the box. |
| `left-leg`, `right-leg` | Bottom 3/8 of the box, split by the entity's left and right. |
| `left-arm`, `right-arm` | Between the legs and the head, the outer half of each side. A hit from the side lands on the arm of that side. |
| `torso` | Between the legs and the head, the middle half. |

The side is where the hit comes from, seen by the hit entity: `front`, `back`, `left` or `right` (90 degrees each). A hit from straight above or below counts as `front`.

Where the hit lands:
* **Melee**: where the attacker's line of sight enters the box (the closest point of the box if it does not).
* **Projectiles** (arrows, tridents, snowballs...): where the projectile enters the box, along its flight. The side is where it comes from, not where the shooter stands.
* **Spells**: when a spell targets the entity. For a [particle projectile](/SpellEngine/particleprojectilespell/), where the projectile enters the box, like other projectiles; for other spells, along the line from the caster's eyes to the entity. Passive spells are ignored, so that two `bodyhit` passives never trigger each other.

A hit triggers once: a spell that targets an entity and then damages it is one `spell` hit, never also a `melee` one. Damage dealt by spells never counts as melee.

The passive spell is activated with:
* the caster and target of the [`damage`](/SpellEngine/passive-listener-damage/) trigger: with `mode: take`, the hit entity is the caster and the attacker the target; with `mode: give`, the attacker is the caster and the hit entity the target;
* the **impact point** as location, so that effects and spells can be played where the hit landed;
* three [arguments](/SpellEngine/cast-arguments/): the part (`%arg:1%`), the side (`%arg:2%`) and the source (`%arg:3%`), such as `left-arm`, `back`, `projectile`.

With `cancel-default-action`, a cancelled melee or projectile hit deals no damage, and a cancelled spell target makes the spell miss.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

(Unsupported.)



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

| Option | Description | Type | Default | Supports [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions |
|:-------|:------------|:----:|:-------:|:-:|
| `mode` | `take` (the owner of the passive is hit) or `give` (the owner hits someone). | String |  | `false` |
| `parts` | Parts that trigger: `head`, `torso`, `left-arm`, `right-arm`, `left-leg`, `right-leg`, or `arms` / `legs` for both. All of them when left out. | String List | | `false` |
| `directions` | Sides that trigger: `front`, `back`, `left`, `right`. All of them when left out. | String List | | `false` |
| `sources` | Kinds of hit that trigger: `melee`, `projectile`, `spell`. All of them when left out. | String List | | `false` |
| `relative-to` | Which way the hit entity faces, for the parts and the side: `body` (where its body faces) or `head` (where it looks). | String | `body` | `false` |
| `spell-filter` | [Spell Filter](/SpellEngine/spell-filter/) of the spells that trigger as `spell` hits. | [Spell Filter](/SpellEngine/spell-filter/) | | `false` |

```yml
backstab:
    spell-class: ".PassiveSpell"
    triggers:
        - trigger: bodyhit
          mode: take
          directions: [back]
          sources: [melee, spell]
    spells: [backstab_pain]

left_arm_shield:
    spell-class: ".PassiveSpell"
    triggers:
        - trigger: bodyhit
          mode: take
          parts: [left-arm]
          directions: [front, left]
          sources: [projectile, spell]
    cancel-default-action: true     # the hit is blocked
    spells: [shield_spark]

headshot_message:
    spell-class: ".PassiveSpell"
    triggers:
        - trigger: bodyhit
          mode: give
          parts: [head]
    spells: [headshot_title]
```
