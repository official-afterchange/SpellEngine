---
title: "Title Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/TitleEffect.java)

```yml
effect: title
```



## Description:

Plays a title on your screen.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `title` | The title shown. | [Rich Text](/SpellEngine/expression/#rich-text) |  |
| `subtitle` | The subtitle shown under the title. | [Rich Text](/SpellEngine/expression/#rich-text) |  |
| `fade-in` | Time it takes in ticks for the effect to fade in. | Integer | `10` |
| `stay` | Duration of the effect in ticks. | Integer | `40` |
| `fade-out` | Time it takes in ticks for the effect to fade out. | Integer | `10` |
| `broadcast` | Defines if this message should be broadcast to all players. | Boolean | `false` |



## Example:

```yml
title:
    spell-class: ".instant.DummySpell"
    effects:
        titleeffect:
          position: caster
          effect: title
          title:
          subtitle: "&4> &c&lYou have been killed. &4<"
          fade-in: 5
          stay: 40
          fade-out: 5
```
