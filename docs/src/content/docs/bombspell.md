---
title: "BombSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/BombSpell.java)

```yml
spell-class: ".targeted.BombSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `delayed` - Plays the effect at the bomb's location when the bomb spell ends.
* `special` - Plays the effect at the bomb's location every tick before the bomb ends.



## Description:

Spawns a block at the [targeted location](/SpellEngine/spell-configuration/#block-target) which disappears after a delay, casting a spell at its location. Breaking the block stops the bomb, and gives nothing.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `block` | [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) of the block. | String | `"stone"` | `true` |
| `fuse` | Delay before the block disappears. | Integer | `100` | `true` |
| `interval` | Interval between playing effects. | Integer | `20` | `true` |
| `check-plugins` | When a player casts the spell, whether a block place event is called for the block, so that protection plugins can refuse it. | Boolean | `true` | `true` |
| `spell` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast after the block disappears. | String |  | `false` |



## Example:

```yml
Smoke-Bomb:
    spell-class: ".targeted.BombSpell"
    cast-item: bone
    permission-name: smoke_bomb
    block: cyan_terracotta
    fuse: 60
    interval: 5
    spell: MULTI_SMOKE_BOMB
    effects:
        eff1:
            position: special
            effect: particles
            height-offset: 0.5
            particle-name: SMOKE_NORMAL
            horiz-spread: 0.5
            vert-spread: 0.5
            speed: 0.04
            count: 25
        eff2:
            position: delayed
            effect: particles
            height-offset: 1
            particle-name: redstone
            horiz-spread: 1
            vert-spread: 1
            color: FF0000
            speed: 0.04
            count: 50
MULTI_SMOKE_BOMB:
    spell-class: ".TargetedMultiSpell"
    helper-spell: true
    permission-name: smoke_bomb
    require-entity-target: false
    stop-on-fail: false
    spells:
        - EFF_SMOKE_BOMB
        - DELAY 2
        - EFF_SMOKE_BOMB
        - DELAY 2
        - EFF_SMOKE_BOMB
        - DELAY 2
        - EFF_SMOKE_BOMB
        - DELAY 2
        - EFF_SMOKE_BOMB
        - DELAY 2
        - EFF_SMOKE_BOMB
        - DELAY 2
        - EFF_SMOKE_BOMB
        - DELAY 2
        - EFF_SMOKE_BOMB
        - DELAY 2
        - EFF_SMOKE_BOMB
        - DELAY 2
        - EFF_SMOKE_BOMB
        - DELAY 2
        - EFF_SMOKE_BOMB
EFF_SMOKE_BOMB:
    spell-class: ".targeted.DummySpell"
    helper-spell: true
    permission-name: smoke_bomb
    effects:
        eff1:
            position: target
            effect: particles
            height-offset: 2
            particle-name: REDSTONE
            horiz-spread: 2
            vert-spread: 2
            color: 000000
            speed: 0.04
            count: 75
```
