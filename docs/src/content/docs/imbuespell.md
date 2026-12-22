---
title: "ImbueSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/command/ImbueSpell.java)

```yml
spell-class: ".command.ImbueSpell"
```



## Description:

This spell imbues the handheld item with the passed spell, making it a temporary cast item of that spell, one that can be dropped and given to other players. Using it casts the spell like a normal cast: the player must be able to cast the spell, and its cooldown, no-magic zones and modifiers apply. Only the reagents are skipped, as `charge-reagents-for-spell-per-use` has the imbuing pay for every use. You can pass the spell to imbue using [the cast command](/SpellEngine/commands/#se-cast-self) or [subspell `args`](/SpellEngine/cast-arguments/#args). If `allow-specify-uses` is set to true or the player has the `spellengine.advanced.imbue` permission (none by default), you can also optionally pass the positive integer number of uses this may have. If none are passed, `default-uses` are used for that amount.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `allowed-items` | Allowed items a spell can be imbued to. | [Magic Item String](/SpellEngine/magic-item-string/) List |  | `false` |
| `max-uses` | This helps clip passed uses down to a max value. | Integer | `10` | `true` |
| `default-uses` | If no uses are passed with spell cast arguments, this is how many are used. | Integer | `5` | `true` |
| `str-usage` | Sent if no spell cast arguments are passed. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Usage: /cast imbue <spell> [uses]"` | `true` |
| `str-item-name` | Defines what to rename the item to. | [Rich Text](/SpellEngine/expression/#rich-text) |  | `true` |
| `str-item-lore` | Defines what to set the lore of the item to. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Imbued: %s"` | `true` |
| `str-cant-imbue-item` | Sent when the held item cannot be imbued. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You can't imbue that item."` | `true` |
| `str-cant-imbue-spell` | Sent when the spell cannot be imbued. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You can't imbue that spell."` | `true` |
| `consume-item` | Defines whether to remove the item once its uses are depleted. | Boolean | `false` | `false` |
| `left-click-cast` | Defines whether to allow left-click cast. | Boolean | `true` | `false` |
| `right-click-cast` | Defines whether to allow right-click cast. | Boolean | `false` | `false` |
| `allow-specify-uses` | Defines whether to allow the passing of uses with spell cast arguments. It will otherwise always be allowed if the player has the `spellengine.advanced.imbue` permission. If set to false, it will always imbue with `default-uses` instead. | Boolean | `true` | `true` |
| `require-teach-perm` | Defines whether [`teach` permissions](/SpellEngine/permissions/#teach) for the passed spell are required to imbue their handheld item with that spell. | Boolean | `true` | `true` |
| `charge-reagents-for-spell-per-use` | Defines whether reagents of the passed spell are charged per use. | Boolean | `true` | `true` |


### Additional Placeholders:

* `str-item-name/lore`:
    - `%s`: Spell name.
    - `%u`: Uses left.
