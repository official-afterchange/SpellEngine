---
title: "TreeSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/TreeSpell.java)

```yml
spell-class: ".targeted.TreeSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `special` - Plays the effect at every block placed during the tree growth animation.



## Description:

A targeted spell that makes a tree grow at the [targeted location](/SpellEngine/spell-configuration/#block-target).



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `tree-type` | Type of tree grown. | [Type of the tree](https://jasperlorelai.eu/paperdocs/-/org/bukkit/TreeType.html) | `tree` |
| `animation-speed` | Speed of the tree grow animation. | Integer | `20` |
| `check-plugins` | When a player casts the spell, whether a block place event is called for each block, so that protection plugins can refuse it. One refused block refuses the whole tree. | Boolean | `true` |



## Example:

```yml
growtree:
    spell-class: ".targeted.TreeSpell"
    tree-type: redwood
```
