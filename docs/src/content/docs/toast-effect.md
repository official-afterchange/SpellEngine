---
title: "Toast Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/ToastEffect.java)

```yml
effect: toast
```




## Description:

The advancement completion message "pops up like a toast".



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `text` | Text of the toast. | [Rich Text](/SpellEngine/expression/#rich-text) |  | `true` |
| `frame` | Frame of the toast icon: `task`, `goal` or `challenge`, like advancements. | [Frame](https://jasperlorelai.eu/paperdocs/-/io/papermc/paper/advancement/AdvancementDisplay.Frame.html) | `"task"` | `true` |
| `icon` | Since `1.20.5` it is invalid to use empty Item stacks (air) as advancement icons. | [Magic Item String](/SpellEngine/magic-item-string/) | `"paper"`  | `false` |
| `broadcast` | Determines whether the toast should be broadcast to all players. | Boolean | `false` | `true` |
| `use-viewer-as-target` | Determines whether the viewer of the toast should be used for targeted replacement. | Boolean | `false` | `true` |
| `use-viewer-as-default` | Determines whether the viewer of the toast should be used for default variable replacement. | Boolean | `true` | `true` |
