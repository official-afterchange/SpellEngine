---
title: "Condition On Cooldown"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/OnCooldownCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `oncooldown`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the player has the spell specified is currently on cooldown.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `spell` - Spell internal name
```yml
- oncooldown (spell) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
