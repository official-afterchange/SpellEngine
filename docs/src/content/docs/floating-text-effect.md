---
title: "Floating Text Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/FloatingTextEffect.java)

```yml
effect: floatingtext
```



## Description:

Shows a text that pops up, rises and fades out, with a text display: damage numbers, heals, "Dodged!"... It can be shown to everyone, or only to the caster or the target.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `text` | Text to show, with [MiniMessage](https://docs.advntr.dev/minimessage/format.html) formatting and variables. | String | |
| `duration` | Ticks the text stays. | Integer | `30` |
| `rise` | Blocks the text rises during its duration, fast at first, then slowing down. Negative to fall. The text rises along its own up direction: with the `center` billboard, towards the top of each player's screen. | Float | `1` |
| `spread` | The text starts at a random point up to this distance away, horizontally, so that several texts do not overlap. | Float | `0` |
| `scale` | Size of the text. | Float | `1` |
| `pop-duration` | Ticks for the text to grow from nothing to `pop-scale` times its size, then settle to its size. `0` to show it at once. | Integer | `4` |
| `pop-scale` | How much bigger the text gets during its pop. | Float | `1.3` |
| `fade-duration` | Ticks at the end of the duration during which the text fades out. | Integer | `10` |
| `billboard` | How the text faces the players: `center` (always facing them), `vertical`, `horizontal` or `fixed`. | String | `center` |
| `background` | ARGB color of the background, such as `80000000` for a translucent black. | String | `00000000` (none) |
| `shadow` | Whether the text has a shadow. | Boolean | `true` |
| `see-through` | Whether the text can be seen through blocks. | Boolean | `false` |
| `full-bright` | Whether the text is lit as in full daylight, even in the dark. | Boolean | `true` |
| `visible-to` | `everyone`, `caster` (only the caster) or `target` (only the target). | String | `everyone` |



## Example:

A damage number above the target, only the caster sees.

```yml
effects:
  damage:
    position: target
    effect: floatingtext
    text: "<red><bold>-4"
    height-offset: 2
    spread: 0.4
    visible-to: caster
```
