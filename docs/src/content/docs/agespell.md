---
title: "AgeSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/AgeSpell.java)

```yml
spell-class: ".targeted.AgeSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A spell that sets the age of animals.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `age` | The age negative values will give you a baby. | Integer | `0` |
| `set-maturity` | If set to false won't change the state of the animal. | Boolean | `true` |
| `apply-age-lock` | If set to true locks the animal at the set age. | Boolean | `false` |



## Example:

```yml
age:
    spell-class: ".targeted.AgeSpell"
    age: 0
    set-maturity: true
    apply-age-lock: false
```
