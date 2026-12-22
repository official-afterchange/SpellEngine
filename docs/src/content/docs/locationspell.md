---
title: "LocationSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/LocationSpell.java)

> This spell extends its options from [Instant Spell](/SpellEngine/instant-spell/).
```yml
spell-class: ".LocationSpell"
```



## Description:

The Location Spell casts another spell at a configured location. Rather than use the caster's position or where they are looking, this spell will **always** cast at the configured location and cannot be redirected.



## Configuration:

`location` supports dynamic values through [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `location` | The location at which the spell will be cast, written as `worldname,x,y,z,yaw,pitch`. `yaw` and `pitch` are optional. | String | `"world,0,0,0"` |
| `spell` | The [sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast at the configured location. | String |  |



## Example:

```yml
location:
  spell-class: ".LocationSpell"
  location: world,0,0,0
  spell: blink
```
