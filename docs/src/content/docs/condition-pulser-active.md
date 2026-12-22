---
title: "Condition Pulser Active"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/PulserActiveCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `pulseractive`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Checks how many pulsers the target has.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `pulser` - [`PulserSpell`](/SpellEngine/pulserspell/) internal name
- `operator` - Optional [operator](/SpellEngine/modifiers/#operator)
- `value` - Optional integer value
```yml
- pulseractive (pulser)(operator)(value) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
