---
title: "Item Cooldown Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/ItemCooldownEffect.java)

```yml
effect: itemcooldown
```



## Description:

Displays the vanilla item cooldown (like the Ender Pearl cooldown).



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `duration` | In server ticks. | Integer | `20` |
| `key` | Namespaced key referring to all items with the cooldown group of the same key. This option takes precedence over `item`. | [Namespaced Key](https://minecraft.wiki/w/Resource_location) |  |
| `item` | For items, the effect uses the item's "cooldown group" key under its `use_cooldown` item component. If the cooldown group is unspecified, the item cooldown applies to all items of the same material. | [Magic Item String](/SpellEngine/magic-item-string/) | `"stone"` |
