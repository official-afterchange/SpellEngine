---
title: "OffsetLocationSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/OffsetLocationSpell.java)

```yml
spell-class: ".targeted.OffsetLocationSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that casts other targeted spells at an offset. If no entity is found as target, the spell will be cast at the [targeted block](/SpellEngine/spell-configuration/#block-target). You can force a block to be targeted by using `can-target: arrow` (since non-living entities cannot be targeted).



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Supports expressions |
|:-------|:------------|:----:|:--------------------:|
| `relative-offset` | The offset to use relative to the player. | [Vector](/SpellEngine/other-data-types/#vector) | `true` |
| `absolute-offset` | A hard offset related to the player's coordinates, not where they're looking. | [Vector](/SpellEngine/other-data-types/#vector) | `true` |
| `spell` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast at an offset. | String | `false` |
| `yaw` | Yaw of the new location. `~` makes it relative to the current yaw. | [Angle](/SpellEngine/other-data-types/#angle) | `~0` | `true` |
| `pitch` | Pitch of the new location. `~` makes it relative to the current pitch. | [Angle](/SpellEngine/other-data-types/#angle) | `~0` | `true` |



## Example:

```yml
Meteor:
    spell-class: ".TargetedMultiSpell"
    require-entity-target: false
    spells:
        - OffsetLocation

OffsetLocation:
    spell-class: ".targeted.OffsetLocationSpell"
    relative-offset: 0,10,0
    spell: MaterializeMagma

MaterializeMagma:
    spell-class: ".targeted.MaterializeSpell"
    block-type: magma_block
    falling: true
    apply-physics: true
    play-break-effect: true
```
