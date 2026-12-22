---
title: "Passive Listener Potion Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/PotionEffectListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `potioneffect`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever the state of an entity's potion effect status changes.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Each option is a comma-separated list but can be replaced with a wildcard (`*`):
- `(type)` - List of [potion effect types](https://jasperlorelai.eu/paperdocs/-/org/bukkit/potion/PotionEffectType.html).
- `(action)` - List of [actions](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/entity/EntityPotionEffectEvent.Action.html) that caused the change in status of the potion effect.
- `(cause)` - The [cause](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/entity/EntityPotionEffectEvent.Cause.html) of why the potion effect status changed.
```yml
triggers:
    - potioneffect (type) (action) (cause)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
