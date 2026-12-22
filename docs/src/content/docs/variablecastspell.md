---
title: "VariableCastSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/VariableCastSpell.java)

```yml
spell-class: ".instant.VariableCastSpell"
```



## Description:

Casts a spell (hard cast) saved in the variable.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `variable-name` | Name of the variable. | String |  |
| `str-doesnt-contain-spell` | Message sent to the caster when the `variable-name` doesn't contain a valid spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You do not have a valid spell in memory"` |



## Example:

```yml
variablecast:
    spell-class: ".instant.VariableCastSpell"
    variable-name: spell_variable
    str-doesnt-contain-spell: "You currently dont have any stored spell."
```
