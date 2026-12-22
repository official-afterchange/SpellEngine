---
title: "SwitchSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/SwitchSpell.java)

```yml
spell-class: ".targeted.SwitchSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that switches you with your target.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `switch-back` | Defines should caster swap back with target after some time. Defines in ticks. | Integer | `0` |



## Example:

```yaml
switchspell:
  spell-class: ".targeted.SwitchSpell"
  switch-back: 0
```
