---
title: "MagicBondSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/MagicBondSpell.java)

```yml
spell-class: ".targeted.MagicBondSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

It creates a bond between the caster and the targeted entity. Every spell cast (attempt) by the caster, that is not on cooldown, will be cast by the target. Bonds follow each other (a target that is bonded too makes its own target cast), and each entity casts at most once, so two entities bonded to each other do not cast forever.



## Configuration:

* This spell supports [Spell Filter](/SpellEngine/spell-filter/#config) options.
* These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `duration` | Duration of the spell (in ticks). | Integer | `200` |
| `str-duration` | Message sent to the caster and targeted player when the bond ends. | [Rich Text](/SpellEngine/expression/#rich-text) |  |



## Example:

```yml
Magic-Bond:
    spell-class: ".targeted.MagicBondSpell"
    duration: 200
    effects:
        eff1:
            position: line
            distance-between: 0.25
            height-offset: 0.5
            effect: particles
            particle-name: end_rod
            horiz-spread: 0.1
            vert-spread: 0.1
            speed: 0.04
            count: 2
```
