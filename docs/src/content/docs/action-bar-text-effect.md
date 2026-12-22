---
title: "Action Bar Text Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/ActionBarTextEffect.java)

```yml
effect: actionbartext
```



## Description:

Shows a message on your action bar.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `message` | The text shown in the action bar. | [Rich Text](/SpellEngine/expression/#rich-text) |  |
| `broadcast` | Defines if this message should be broadcast to all players. | Boolean | `false` |



## Example:

```yml
actionbar:
    spell-class: ".instant.DummySpell"
    effects:
        eff1:
            position: caster
            effect: actionbartext
            message: "&6&lThis is a test message!"
            broadcast: false
```
