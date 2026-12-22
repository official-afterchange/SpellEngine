---
title: "Condition Variable String Equals"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/VariableStringEqualsCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `variablestringequals`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` (checks caster's `modifiers`) |



## Description:

Passes if the player's string variable value matches the one specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `varName` - [Variable](/SpellEngine/variables/) name
- `operator` - `:` (`=` may be used)
- `value`:
  - The value must be a string, with no space character. Value can be `null` to check for empty values.
  - It may also be a variable name to match two variables.
```yml
- variablestringequals (varName)(operator)(value) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
