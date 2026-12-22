---
title: "Condition Spell Cast State"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/SpellCastStateCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `spellcaststate`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

Passes if this spell's cast state matches the one specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `state` - `normal`, `on_cooldown`, `missing_reagents`, `cant_cast`, `no_magic_zone`, or `wrong_world`
```yml
- spellcaststate (state) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
