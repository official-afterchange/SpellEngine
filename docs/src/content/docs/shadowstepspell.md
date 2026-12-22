---
title: "ShadowstepSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/ShadowstepSpell.java)

```yml
spell-class: ".targeted.ShadowstepSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Teleports the caster to the target.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `yaw` | Modifies yaw of the location by the set value. | Float | `0` |
| `pitch` | Modifies pitch of the location by the set value. | Float | `0` |
| `distance` | Distance from the target. (overrides relative-offset) | Double | `-1` |
| `relative-offset` | Relative offset applied at the target's location. | [Vector](/SpellEngine/other-data-types/#vector) | `"-1,0,0"` |
| `str-no-landing-spot` | Message sent to the caster when there isn't a safe spot to teleport. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Cannot shadowstep there."` |



## Example:

```yml
Shadowstep: 
    spell-class: ".targeted.ShadowstepSpell"
    name: Shadowstep
    cast-item: stick
    cooldown: 15
    relative-offset: -1,0,0
    can-target: players,nonplayers
```
