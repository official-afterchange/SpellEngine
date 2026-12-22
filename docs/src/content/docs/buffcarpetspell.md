---
title: "BuffCarpetSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/CarpetSpell.java)

```yml
spell-class: ".buff.CarpetSpell"
```



## Targeting:

This spell can be cast by/on all living entities.



## Description:

Summon a carpet at the entity's feet. It will follow the entity as it moves. If it jumps, it will move up. If the entity is a player, they can sneak to make it move downwards.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever the carpet moves.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `platform-block` | What [material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) the platform is made of. | String | `"glass"` |
| `size` | Radius of the platform, in blocks. | Integer | `2` |



## Example:

```yml
carpet:
    spell-class: ".buff.CarpetSpell"
    size: 2
    platform-block: glass
    duration: 10
```
