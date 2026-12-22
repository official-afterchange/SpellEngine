---
title: "DiscoverRecipeSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/DiscoverRecipeSpell.java)

```yml
spell-class: ".targeted.DiscoverRecipeSpell"
```




## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A spell that discovers or undiscovers recipes for a targeted player.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `discover` | When `true`, the player will discover the recipe. When `false`, they will un-discover it. | Boolean | `true` |
| `recipe` | Key of the recipe the target discovers. | [Namespace Key](https://minecraft.wiki/w/Resource_location) |  |
