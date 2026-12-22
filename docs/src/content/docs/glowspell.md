---
title: "GlowSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/GlowSpell.java)

```yml
spell-class: ".targeted.GlowSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

This spell causes the targeted entity to glow.



## Shortcomings:

### Interactions with Scoreboard Teams

GlowSpell's `color` option relies on scoreboard teams to change the target's glow color. As such, mechanics that rely on the use of scoreboard teams can have issues when colored glows are applied. Potential conflicts can arise when attempting to:
- Disable player nametags.
- Disable player collisions.
- Allow viewing the "ghosts" of invisible players.

Such issues can generally be fixed by adjusting [the options present in the `glow-spell-scoreboard-teams` section of `general.yml`](/SpellEngine/general-configuration/#glow-spell-scoreboard-teams).


## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `key` | Specifies an optional namespaced key for the glow. The glow with the same key overrides each other. | [Namespaced Key](https://minecraft.wiki/w/Resource_location) |  |
| `color` | Optionally specifies the glow's color. | [Color Name](https://minecraft.wiki/w/Formatting_codes#Color_codes) (e.g. `dark_aqua`) |  |
| `global` | Specifies whether the glow is only visible to the caster, or all players. | Boolean | `true` |
| `remove` | When `true`, the glow specified by `key` will instead be removed - no option other than `key` and `global` will be relevant when removing a glow. | Boolean | `false` |
| `duration` | Duration specified in ticks before the glow expires. Set to 0 to define an infinite duration. | Integer | `0` |
| `priority` | Specifies the priority of the glow. The glow with the highest priority will be applied. | Integer | `0` |



## Example:

```yml
glow:
    spell-class: ".targeted.GlowSpell"
    key: example:glow
    color: red
    global: true
    duration: 200
    priority: 20

glow/remove:
    spell-class: ".targeted.GlowSpell"
    key: example:glow
    global: true
    remove: true
```
