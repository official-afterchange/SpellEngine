---
title: "Start Using Item Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/StartUsingItemEffect.java)

```yml
effect: startusingitem
```




## Description:

This effect starts "using" the item in the specified hand of a living entity, making it the currently active item. When, for example, it is used on a skeleton, it will cause the bow to start drawing. When used on a player, the client will stop using the item if the right-click ("use item" keybind) is held down. This effect does not guarantee any action, as it depends on the entity and its state.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `hand` | Can be `mainhand` or `offhand`. | String | `mainhand` |
