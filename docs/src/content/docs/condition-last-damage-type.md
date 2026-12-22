---
title: "Condition Last Damage Type"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/LastDamageTypeCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `lastdamagetype`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the entity's last damage cause matches the one specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `type` - [Damage Cause](https://jasperlorelai.eu/paperdocs/-/org/bukkit/event/entity/EntityDamageEvent.DamageCause.html)
```yml
- lastdamagetype (type) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
