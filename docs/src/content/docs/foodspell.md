---
title: "FoodSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/FoodSpell.java)

```yml
spell-class: ".instant.FoodSpell"
```



## Description:

Restores Hunger and adds saturation.



## Configuration Options:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `food` | How much hunger to restore. | Integer | `4` |
| `saturation` | How much saturation to add to the player's, like `food`. | Float | `2.5` |
| `max-saturation` | The saturation the spell does not go above. `0` means no cap. | Float | `0` |



## Example:

```yml
Food:
  spell-class: ".instant.FoodSpell"
  cast-item: stick
  cooldown: 10
  food: 4
  saturation: 2.5
```
