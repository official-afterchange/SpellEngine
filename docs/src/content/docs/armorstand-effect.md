---
title: "Armorstand Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/ArmorStandEffect.java)

```yml
effect: armorstand
```



## Description:

This effect only works on the `projectile` effect position. The effect spawns an armor stand and teleports along the projectile's path.



## Configuration:

You must specify an `armorstand` configuration section holding [Entity Data](/SpellEngine/entity-data/), which can include the options below.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `gravity` | Whether the armor stand is affected by gravity. | Boolean | `false` |
| `disable-slots` | Whether players are prevented from taking or placing items on the armor stand. | Boolean | `true` |
| `head` | Item worn on the armor stand's head. | [Magic Item String](/SpellEngine/magic-item-string/) |  |
| `mainhand` | Item held in the armor stand's main hand. | [Magic Item String](/SpellEngine/magic-item-string/) |  |
| `offhand` | Item held in the armor stand's off hand. | [Magic Item String](/SpellEngine/magic-item-string/) |  |



## Example:

```yml
effects:
    eff1:
        position: projectile
        effect: armorstand
        armorstand:
            head: pumpkin
            gravity: false
```
