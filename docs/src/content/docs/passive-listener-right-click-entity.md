---
title: "Passive Listener Right Click Entity"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/RightClickEntityListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `rightclickentity`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | If it is a [LivingEntity](https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/LivingEntity.html) |
| Has Location Target | If it's not a [LivingEntity](https://jasperlorelai.eu/paperdocs/org.bukkit.entity/org/bukkit/entity/class-use/LivingEntity.html) |



## Description:

The listener activates whenever a player right-clicks an entity.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may be a comma-separated list of [entity types](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/EntityType.html) to listen to.
```yml
triggers:
    - rightclickentity (entity types)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
