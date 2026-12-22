---
title: "TeachSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/command/TeachSpell.java)

```yml
spell-class: ".command.TeachSpell"
```



## Description:

This spell teaches the passed player the passed spell. You can pass the player and the spell to teach using [the cast command](/SpellEngine/commands/#se-cast-self) or [subspell `args`](/SpellEngine/cast-arguments/#args).



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `require-known-spell` | Whether the caster must know a spell to teach it. | Boolean | `true` |
| `str-usage` | Sent if no spell cast arguments are passed. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Usage: /cast teach <target> <spell>"` |
| `str-no-spell` | Sent when the caster does not know the spell given. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You do not know a spell by that name."` |
| `str-no-target` | Sent when the player given is not found. | [Rich Text](/SpellEngine/expression/#rich-text) | `"No such player."` |
| `str-cant-teach` | Sent when the caster is not allowed to teach the spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You can't teach that spell."` |
| `str-cant-learn` | Sent when the target is not allowed to learn the spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"That person cannot learn that spell."` |
| `str-cast-target` | Sent to the target if `str-on-teach` is `null`, which it is by default. | [Rich Text](/SpellEngine/expression/#rich-text) | `"%a has taught you the %s spell."` |
| `str-already-known` | Sent when the target already knows the spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"That person already knows that spell."` |


### Additional Placeholders:

* `str-cast-self/target`:
    - `%s`: Spell name.
