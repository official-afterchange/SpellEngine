---
title: "Passive Listener Damage"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/DamageListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `damage`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

The listener activates on damage events.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

(Unsupported.)



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

| Option | Description | Type | Default | Supports [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions |
|:-------|:------------|:----:|:-------:|:-:|
| `mode` | Must be `give` or `take`. | String |  | `false` |
| `damage-types` | List of [Damage Types](/SpellEngine/registry/#damage-type) or [Damage Type Tags](/SpellEngine/registry/#damage-type-tags) (prepend with `#`).<br><br>This may be a string [Predicate](/SpellEngine/other-data-types/#predicate) of previously mentioned values. | | | `false` |
| `indirect-damager` | If true, if the damage is indirect, the causing entity (i.e. an entity that shoots a projectile) is used instead of the direct damaging entity (i.e. a projectile, such as an arrow). | Boolean | `true` | `false` |
| `minimum-damage` | Specifies the minimum damage (inclusive) needed to fire the trigger. | Double | `-1` | `true` |
| `weapon-items` | List of magic item filters for the weapon item. | List of [Magic Items](/SpellEngine/magic-item-string/) |  | `false` |
| `projectile-items` | List of magic item filters for a projectile's item. | List of [Magic Items](/SpellEngine/magic-item-string/) |  | `false` |

```yml
triggers:
    - trigger: damage
      mode: give
      damage-types: ["player_attack", "#bypasses_armor"]
      indirect-damager: true
      minimum-damage: -1
      weapon-items: [diamond_sword]
      projectile-items: [arrow]
```
