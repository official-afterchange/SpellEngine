---
title: "ListSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/command/ListSpell.java)

```yml
spell-class: ".command.ListSpell"
```



## Description:

This spell lists the player's known spells, which may be filtered with options. If the caster has the `spellengine.advanced.list` permission (none by default), they may pass a player whose spells would be listed using [the cast command](/SpellEngine/commands/#se-cast-self) or [subspell `args`](/SpellEngine/cast-arguments/#args).



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `spells-to-hide` | Internal names of spells never listed. | String List |  | `false` |
| `reload-granted-spells` | Whether the player gets the spells they are granted (by permission or `always-granted`) before the list is made. | Boolean | `true` | `true` |
| `only-show-castable-spells` | Whether only the spells the player can cast are listed: passive spells and spells they cannot cast are left out. | Boolean | `false` | `true` |
| `str-prefix` | Shown before the spell names. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Known spells:"` | `false` |
| `str-no-spells` | Sent when there is no spell to list. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You do not know any spells."` | `true` |
| `filter` | Which spells are listed. | [Spell Filter Config](/SpellEngine/spell-filter/#config) or [Spell Filter String](/SpellEngine/spell-filter/#string) |  | `false` |
