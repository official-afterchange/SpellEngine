---
title: "CleanseSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/CleanseSpell.java)

```yml
spell-class: ".targeted.CleanseSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Removes debuffs/buffs and Spells like buffs, stuns, etc.



## Configuration:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `remove` | List of [spell cleansers](#spell-cleansers) or [status effects](#other-cleansers) to remove. | String List | `[fire, hunger, poison, wither]` |


### Spell Cleansers:

Formatted by `(type):(filter)`:
- The `type` can be:
  - `buff`
  - `dot`
  - `levitate`
  - `loop`
  - `orbit`
  - `silence`
  - `stun`
  - `totem`
- The `filter`:
  - You can use a [String Spell Filter](/SpellEngine/spell-filter/#legacy-string) (e.g. `buff:*`, `buff:#orbitEffects,wing_effects`).


### Other cleansers:

- `fire`
- `freeze`
- [Potion effects](/SpellEngine/registry/#potion-effect-type)



## Example:

```yml
cleanse:
    spell-class: ".targeted.CleanseSpell"
    cast-item: stick
    cooldown: 10
    target-self: true
    remove:
        - fire
        - slowness
```
