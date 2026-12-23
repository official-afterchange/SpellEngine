---
title: "RecallSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/RecallSpell.java)

```yml
spell-class: ".instant.RecallSpell"
```


## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

An instant spell that teleports the caster to the location they marked with the Mark Spell. To bring the entity the caster looks at to the mark instead, use the targeted variant, [`.targeted.RecallSpell`](/SpellEngine/targetedrecallspell/). If the player has the permission `spellengine.advanced.<internalSpellName>` and spell cast arguments are passed either with [the cast command](/SpellEngine/commands/#se-cast-self) or [subspell `args`](/SpellEngine/cast-arguments/#args) then the player is instead teleported to the player who's name is passed as the first argument.



## Configuration:

Every option except `mark-spell` supports dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `mark-spell` | Mark Spell that this spell is associated with. | String | `"mark"` | `false` |
| `max-range` | The max range a player can be from their mark to teleport to it. A value of 0 is infinite range. With a range, a mark in another world is too far. | Double | `0` |     |
| `use-respawn-location` is a better-named alias for `use-bed-location`, which still works. | If this is true, the caster will be teleported to their bed location instead of a location marked with the Mark Spell. | Boolean | `false` | |
| `allow-cross-world` | Whether a player can recall to a mark in a different world than the one they are currently in. | Boolean | `true` |     |
| `str-no-mark` | Message that appears if the caster has no mark to teleport to. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You have no mark to recall to."` |     |
| `str-too-far` | Message that appears if the `max-range` is greater than 0 and the player is too far away from their mark. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Your mark is too far away."` |     |
| `str-other-world` | Message that appears if `allow-cross-world` is false and the player is in the wrong world. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Your mark is in another world."` |     |
| `str-recall-failed` | Message that appears if the recall fails (generally if it is blocked by another plugin). | [Rich Text](/SpellEngine/expression/#rich-text) | `"Could not recall."` |     |



## Example:

```yml
recall:
    spell-class: ".instant.RecallSpell"
    description: Teleports you to your marked location.
    cast-item: stick
    cooldown: 300
    mark-spell: mark
    max-range: -1
    allow-cross-world: true
    use-bed-location: false
    cost:
        - mana 75
    str-cost: 75 mana and 1 iron bar
    str-cast-self: You teleport to your marked location.
    str-no-mark: You have not marked a location to recall to.
    str-other-world: You cannot recall to another world.
    str-too-far: Your marked location is too far away.
    str-cast-others: "%a disappears!"
```
