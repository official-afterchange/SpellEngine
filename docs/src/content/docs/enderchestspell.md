---
title: "EnderchestSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/EnderchestSpell.java)

```yml
spell-class: ".instant.EnderchestSpell"
```


## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

An instant spell that opens the ender chest inventory of the caster. If the player has the `spellengine.advanced.<internalSpellName>` permission (none by default), and spell cast arguments are passed either with [the cast command](/SpellEngine/commands/#se-cast-self) or [subspell `args`](/SpellEngine/cast-arguments/#args), then the caster will open the ender chest of the player passed as the first argument.



## Example:

```yml
enderchest:
    spell-class: ".instant.EnderchestSpell"
    cast-item: blaze_rod
    description: Opens your ender chest inventory.
    cooldown: 60
```
