---
title: "TagEntitySpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/TagEntitySpell.java)

```yml
spell-class: ".targeted.TagEntitySpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Manages scoreboard tags of the targeted entity.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `tag` | Defines the tag name. Supports variable replacement (of caster's variables). | String |  |
| `operation` | Valid operations: `add` (or `insert`), `remove` (or `take`), and `clear`. | String | `"add"` |
