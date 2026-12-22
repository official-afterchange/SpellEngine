---
title: "TomeSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/command/TomeSpell.java)

```yml
spell-class: ".command.TomeSpell"
```



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `delayed` - Plays the effect on the player who used the tome.



## Description:

This spell creates a tome book that can be read right-clicked to learn a spell. The caster must hold a written book for it to become a tome. You can pass a spell to bind using [the cast command](/SpellEngine/commands/#se-cast-self) or [subspell `args`](/SpellEngine/cast-arguments/#args). You can also optionally pass a number of uses that define how many times the tome can be used to teach this spell. If none are defined, `default-uses` is the amount used. Uses may be negative to define an infinite amount.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `tome-items` | List of items that can be turned into a tome. | String List | `[written_book]` | `false` |
| `consume-book` | Defines whether the tome book should be removed from the player's inventory once depleted. | Boolean | `false` | `false` |
| `allow-overwrite` | Defines whether a held tome can be overwritten to be a different one. | Boolean | `false` | `true` |
| `require-teach-perm` | Defines whether the player must have the [`teach` permissions](/SpellEngine/permissions/#teach) for that spell to bind it to the tome. | Boolean | `true` | `true` |
| `cancel-read-on-learn` | Defines whether the book reading should be cancelled when the spell is learned. | Boolean | `true` | `false` |
| `max-uses` | This helps clip pass uses down to a maximum value. | Integer | `5` | `true` |
| `default-uses` | Defines the number of uses this tome has to teach players its spell. This amount may be negative to define an infinite amount of uses. | Integer | `-1` | `true` |
| `str-usage` | Sent if no spell cast arguments are passed. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Usage: While holding a written book, /cast tome <spell> [uses]"` | `true` |
| `str-no-book` | Sent when the caster is not holding a written book. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You must be holding a written book."` | `true` |
| `str-no-spell` | Sent when the caster does not know the spell given. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You do not know a spell with that name."` | `true` |
| `str-learned` | Sent when a player learns the spell from a tome. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You have learned the %s spell."` | `true` |
| `str-cant-learn` | Sent when the player is not allowed to learn the spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You cannot learn the spell in this tome."` | `true` |
| `str-cant-teach` | Sent when the spell cannot be put in a tome. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You cannot create a tome with that spell."` | `true` |
| `str-already-known` | Sent when the player already knows the spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You already know the %s spell."` | `true` |
| `str-already-has-spell` | Sent when the book already holds a spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"That book already contains a spell."` | `true` |


### Additional Placeholders:

* `str-cast-self/target`:
    - `%s`: Spell name.
