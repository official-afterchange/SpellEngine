---
title: "Condition Spell Selected"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/SpellSelectedCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `spellselected`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` (checks caster's `modifiers`) |



## Description:

Passes if the currently selected spell of the player's cast/bound item passes the filter.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `filter` - [Spell Filter](/SpellEngine/spell-filter/#legacy-string)
```yml
- spellselected (filter) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
