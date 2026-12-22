---
title: "TeleportSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/TeleportSpell.java)

```yml
spell-class: ".targeted.TeleportSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that teleports the caster to the entity target.

With `target-location` set to `true`, it needs no entity: it teleports the caster to where they are looking, up to `distance` blocks away. If a block is hit along the way, the caster lands on top of it; otherwise they land in the air at that distance.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `relative-offset` | This offset will move the player relative to the location they're targeting with the teleport spell. By default, it moves the player up a tenth of a block to prevent falling through blocks. | [Vector](/SpellEngine/other-data-types/#vector) | `"0,0.1,0"` |
| `target-location` | Whether to teleport to where the caster is looking instead of to an entity. | Boolean | `false` |
| `distance` | With `target-location`, how far the caster can teleport. | Double | The spell's `range` |
| `pitch` | The pitch to set the caster to when teleporting. Does nothing if set to 0. | Float | `0` |
| `yaw` | The yaw to set the caster to when teleporting. Does nothing if set to 0. | Float | `0` |
| `str-cant-teleport` | String message sent if the targeted block cannot be teleported to for some reason. | [Rich Text](/SpellEngine/expression/#rich-text) |  |



## Example:

```yml
Teleport:
    spell-class: ".targeted.TeleportSpell"
    range: 30
    cost:
        - mana 50
    str-cant-teleport: "You can't teleport there!"

LookTeleport:
    spell-class: ".targeted.TeleportSpell"
    target-location: true
    distance: 15
    str-cant-teleport: "You can't teleport there!"
```
