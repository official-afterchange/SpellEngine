---
title: "BindSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/command/BindSpell.java)

```yml
spell-class: ".command.BindSpell"
```



## Description:

The spell binds the passed spell to the held item so that it would act as a cast item of the passed spell. You can pass a spell using spell cast arguments are passed either with [the cast command](/SpellEngine/commands/#se-cast-self) or [subspell `args`](/SpellEngine/cast-arguments/#args).



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `bindable-items` | Items this spell may be bound to. | [Magic Item String](/SpellEngine/magic-item-string/) List |  | `false` |
| `allowed-spells` | Spells allowed to be bound by this Bind spell. | String List |  | `false` |
| `allow-bind-to-fist` | Whether a spell can be bound to an empty hand. | Boolean | `false` | `true` |
| `check-can-cast-with-item` | When `false`, the `can-cast-with-item` option will no longer prevent binding. | Boolean | `true` | `true` | 
| `str-usage` | Message sent if no cast arguments were passed. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You must specify a spell name and hold an item in your hand."` | `true` |
| `str-no-spell` | Sent when the player does not know the spell given. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You do not know a spell by that name."` | `true` |
| `str-cant-bind-item` | Sent when the held item cannot have spells bound to it. | [Rich Text](/SpellEngine/expression/#rich-text) | `"That spell cannot be bound to that item."` | `true` |
| `str-cant-bind-spell` | Sent when the spell cannot be cast with an item at all (with `check-can-cast-with-item`). | [Rich Text](/SpellEngine/expression/#rich-text) | `"That spell cannot be bound to an item."` | `true` |
| `str-spell-cant-bind` | Sent when the spell is not in this spell's `allowed-spells`. | [Rich Text](/SpellEngine/expression/#rich-text) | `"That spell cannot be bound like this."` | `true` |


### Additional Placeholders:

* `str-cast-self`:
    - `%s`: Spell name.
