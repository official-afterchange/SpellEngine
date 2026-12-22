---
title: "CaptureSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/CaptureSpell.java)

```yml
spell-class: ".targeted.CaptureSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that allows the caster to capture a mob and a Mob Egg is dropped in its place



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `item-name` | The name of the spawned item. | [Rich Text](/SpellEngine/expression/#rich-text) |  |
| `item-lore` | The lore (tooltip) of the spawned item. | [Rich Text](/SpellEngine/expression/#rich-text) List |  |
| `gravity` | Whether gravity should be enabled | Boolean | `true` |
| `add-to-inventory` | Whether to add the egg to the caster's inventory rather than dropping it on the ground. | Boolean | `false` |
| `power-affects-quantity` | Whether the Spell Power can affect the quantity of eggs dropped. | Boolean | `true` |


### Additional Placeholders:

* `item-name` & `item-lore`:
  - `%name%`: Returns target's [Entity Name](/SpellEngine/expression/#entity-name).



## Example:

```yml
capture:
    spell-class: ".targeted.CaptureSpell"
    range: 100
    item-name: "&6Mob Egg"
    can-target: animals
    add-to-inventory: true
```
