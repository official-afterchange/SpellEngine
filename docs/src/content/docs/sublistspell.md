---
title: "SublistSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/command/SublistSpell.java)

```yml
spell-class: ".command.SublistSpell"
```



## Description:

This spell lists the player's known spells, like the [`ListSpell`](/SpellEngine/listspell/), but with `spells-to-show` instead of its `filter`: only the spells it names are listed. Helper spells are never listed.

If the caster has the `spellengine.advanced.list` permission (none by default), they may pass a player whose spells would be listed using [the cast command](/SpellEngine/commands/#se-cast-self) or [subspell `args`](/SpellEngine/cast-arguments/#args). Cast from the console, it lists every spell, or the spells of the player passed.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `spells-to-show` | Internal names of the spells to list. Without it, every known spell is listed. | String List |  | `false` |
| `spells-to-hide` | Internal names of spells never listed. | String List |  | `false` |
| `reload-granted-spells` | Whether the player gets the spells they are granted (by permission or `always-granted`) before the list is made. | Boolean | `true` | `true` |
| `only-show-castable-spells` | Whether only the spells the player can cast are listed: passive spells and spells they cannot cast are left out. | Boolean | `false` | `true` |
| `str-prefix` | Shown before the spell names. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Known spells:"` | `false` |
| `str-no-spells` | Sent when there is no spell to list. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You do not know any spells."` | `true` |



## Example:

```yml
list_combat:
    spell-class: ".command.SublistSpell"
    always-granted: true
    spells-to-show:
        - fireball
        - lightning
        - heal
    only-show-castable-spells: true
    str-prefix: "<gold>Combat spells:"
    str-no-spells: "<red>You do not know any combat spell."
```
