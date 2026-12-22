---
title: "ConfusionSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/ConfusionSpell.java)

```yml
spell-class: ".instant.ConfusionSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

Instant spell. Causes nearby monsters to attack each other.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `radius` | The radius of the spell. | Double | `10` |
| `power-affects-radius` | Defines expression evaluation behaviour. | Boolean | `true` |



## Example:

```yml
confusion:
  spell-class: ".instant.ConfusionSpell"
  description: Cause nearby monsters to attack each other.
  cast-item: stick
  cooldown: 20
  radius: 10
  cost:
    - mana 30
  str-cost: 30 mana
  str-cast-self: You cause nearby monsters to become confused and attack each other.
```
