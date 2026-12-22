---
title: "StealItemSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/StealItemSpell.java)

```yml
spell-class: ".targeted.StealItemSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Targeted spell that steals the item held by the target (a player or a mob) and gives it to the caster.

A player caster gets the item in their inventory; if it is full, the rest drops at their feet (see `drop-if-full`). A mob caster holds the item if its main hand is empty, otherwise it drops at its feet.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `stealable-items` | List every item with the [Magic Item String](/SpellEngine/magic-item-string/) format you want to be stealable via this spell. Leave blank to steal any item. | String List |  | `false` |
| `amount` | How many items of the held stack to steal. `0` or less steals the whole stack. | Integer | `0` | `true` |
| `off-hand` | If true, steals the item in the target's off hand instead of their main hand. | Boolean | `false` | `true` |
| `drop-if-full` | If true, the items that don't fit in the caster's inventory drop at their feet. If false, the spell fails when the caster's inventory has no room. | Boolean | `true` | `true` |
| `steal-cast-items` | If false, items that cast a spell cannot be stolen: the cast items of every spell, and for a player target, the items bound in their spellbook. | Boolean | `true` | `true` |
| `str-invalid-item` | String message, sent to the caster if the target holds nothing, or an item that cannot be stolen (not in `stealable-items`, or a cast item with `steal-cast-items: false`). | [Rich Text](/SpellEngine/expression/#rich-text) | `"Your target's item could not be stolen."` | `true` |
| `str-no-room` | String message, sent to the caster if `drop-if-full` is false and their inventory has no room. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You have no room for that item."` | `true` |



## Example:

```yml
StealItem:
    spell-class: ".targeted.StealItemSpell"
    range: 5
    amount: 1
    steal-cast-items: false
    cooldown: 20
    str-no-target: "No target."
    str-invalid-item: "Your target is not holding anything you can steal."
    str-cast-self: "You stole from %t."
    str-cast-target: "%a stole your item."
```
