---
title: "Broadcast Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/BroadcastEffect.java)

```yml
effect: broadcast
```



## Description:

Broadcasts a message.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `message` | The message broadcast to players. | [Rich Text](/SpellEngine/expression/#rich-text) |  |
| `range` | Range of the broadcast. (0 is global) | Double | `0` |
| `targeted` | Defines whether the message should be broadcast to the target instead. | Boolean | `false` |


### Additional Placeholders:

* `message`:
    - `%n`: Receiver's name.



## Example:

```yaml
broadcast:
    spell-class: ".instant.DummySpell"
    effects:
        eff1:
            position: caster
            effect: broadcast
            message: "&bTest Broadcast!"
            range: 25
```
