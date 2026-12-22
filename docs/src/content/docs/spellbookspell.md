---
title: "SpellbookSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/command/SpellbookSpell.java)

```yml
spell-class: ".command.SpellbookSpell"
```



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `delayed` - Plays the effect on the player who used the SpellBook.



## Description:

This spell creates a SpellBook block at the [targeted block](/SpellEngine/spell-configuration/#block-target). The "Spell Book" block teaches players which right-click it a specific spell. You can pass a spell to be bound to the block using [the cast command](/SpellEngine/commands/#se-cast-self) or [subspell `args`](/SpellEngine/cast-arguments/#args). You can also optionally pass the number of uses this SpellBook provides. If none are passed, `default-uses` are used for that amount. Uses may be a negative number to specify infinite uses.

A created SpellBook block can only be destroyed by opped players or players with the `spellengine.advanced.spellbook` permission (nobody has it by default).



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `spellbook-block` | Block type required for this spell to bind it to. | String | `"bookshelf"` | `false` |
| `default-uses` | If no uses are passed with spell cast arguments, this is the amount used. | Integer | `-1` | `false` |
| `destroy-when-used-up` | Defines whether to destroy the SpellBook block (set to an air block) when uses are depleted. | Boolean | `false` | `false` |
| `str-usage` | Sent if no spell cast arguments are passed. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Usage: /cast spellbook <spell> [uses]"` | `true` |
| `str-no-spell` | Sent when the caster does not know the spell given. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You do not know a spell by that name."` | `true` |
| `str-learned` | Sent when a player learns the spell from a spellbook. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You have learned the %s spell!"` | `true` |
| `str-no-target` | Sent when the caster is not looking at a bookcase. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You must target a bookcase to create a spellbook."` | `true` |
| `str-cant-teach` | Sent when the spell cannot be put in a spellbook. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You can't create a spellbook with that spell."` | `true` |
| `str-cant-learn` | Sent when the player is not allowed to learn the spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You cannot learn the spell in this spellbook."` | `true` |
| `str-learn-error` | Sent when the spell of the spellbook no longer exists. | [Rich Text](/SpellEngine/expression/#rich-text) |  | `true` |
| `str-cant-destroy` | Sent when a player tries to break a bookcase holding a spellbook. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You cannot destroy a bookcase with a spellbook."` | `true` |
| `str-has-spellbook` | Sent when the bookcase already holds a spellbook. | [Rich Text](/SpellEngine/expression/#rich-text) | `"That bookcase already has a spellbook."` | `true` |
| `str-already-known` | Sent when the player already knows the spell. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You already know the %s spell."` | `true` |


### Additional Placeholders:

* `str-cast-self`, `str-cant-learn`, `str-already-known`, and `str-learned`:
    - `%s`: Spell name.
