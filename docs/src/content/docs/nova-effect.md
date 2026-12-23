---
title: "Nova Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/NovaEffect.java)

```yml
effect: nova
```



## Description:

Creates an expanding block nova



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `type` | [Block data](/SpellEngine/other-data-types/#block-data) | String | `"fire"` | `true` |
| `types` | [Block data](/SpellEngine/other-data-types/#block-data) that will be randomly appearing. | String List |  | `false` |
| `range` | Display range of the nova. | Integer | `20` | `true` |
| `radius` | Radius of the nova. | Integer | `3` | `true` |
| `start-radius` | The starting radius of the nova. | Integer | `0` | `true` |
| `height-per-tick` | Height per new wave. | Integer | `0` | `true` |
| `expand-interval` | Interval between forming a new wave. | Integer | `5` | `true` |
| `expanding-radius-change` | How big should each wave be, in blocks. | Integer | `1` | `true` |
| `circle-shape` | If set to true, nova will form a circle, if set to false, a square. | Boolean | `false` | `true` |
| `remove-previous-blocks` | Whether it should remove the previous wave of blocks. | Boolean | `true` | `true` |
| `fake-blocks` | If set to `false`, real blocks will be placed instead of "packet" blocks that disappear when right-clicked. | Boolean | `true` | `true` |
| `check-plugins` | With `fake-blocks: false`, when a player casts the spell, whether a block place event is called for each block, so that protection plugins can refuse it. Refused blocks are left out. | Boolean | `true` | `true` |



## Example:

```yml
nova:
    spell-class: ".instant.DummySpell"
    effects:
        eff1:
            position: caster
            effect: nova
            range: 1
            type: stone
            start-radius: 1
            expanding-radius-change: 1
            radius: 10
            circle-shape: true
            expand-interval: 4
```
