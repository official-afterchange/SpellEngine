---
title: "LightwalkSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/LightwalkSpell.java)

```yml
spell-class: ".buff.LightwalkSpell"
```



## Targeting:

This spell can only be cast by/on players.



## Description:

A buff spell that lights up the player's path.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever the player moves.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `block-type` | [Block](/SpellEngine/other-data-types/#block-data) used as the light source. | String | `light` | `true` |
| `allowed-types` | [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) list to allow the light block to spawn. | String List | `[air]` | `false` |
| `y-offset` | Offset of the light block along the y-axis. | Double | `0` | `true` |
| `visible-to` | `caster`: only the buffed player sees the block. `everyone`: the players within `view-distance` see it too. The block is never placed in the world: it is sent to the clients, who light up around it. Since `1.0-Beta-9.1`. | String | `caster` | `true` |
| `view-distance` | With `visible-to: everyone`, distance in blocks within which players see the block. Since `1.0-Beta-9.1`. | Double | `48` | `true` |
| `follow` | `feet`: the block follows the player's position (plus `y-offset`). `look`: it sits in front of the block the player looks at, up to `max-distance` (none if the player looks at the sky), like a torch beam. Since `1.0-Beta-9.1`. | String | `feet` | `true` |
| `max-distance` | With `follow: look`, the farthest block the light can reach. Since `1.0-Beta-9.1`. | Double | `20` | `true` |
| `update-interval` | Ticks between two updates of the block, with `visible-to: everyone` (players coming into range) or `follow: look` (the player turning their head). The block also moves at once when the player changes block. Since `1.0-Beta-9.1`. | Integer | `5` | `false` |



## Example:

```yml
glowstone-walk:
    spell-class: ".buff.LightwalkSpell"
    cast-item: golden_boots
    description: Light your path.
    block-type: glowstone
    y-offset: -1
    allowed-types:
        - grass_block
    cost:
        - mana 25
        - torch 3
    use-cost:
        - torch 1
    use-cost-interval: 25
    str-cost: 25 mana and 3 torches, plus 1 torch occasionally
    str-cast-self: Light appears at your feet.
    str-fade: The light at your feet goes out.

light-walk:
    spell-class: ".buff.LightwalkSpell"
    block-type: light[level=15]
    y-offset: 0
    allowed-types: [air]
```

A light that everyone sees, and a second one where the player looks (Lumos Maxima):

```yml
lumos:
    spell-class: ".buff.LightwalkSpell"
    block-type: light[level=11]
    y-offset: 1
    allowed-types: [air, cave_air]
    visible-to: everyone

lumos-beam:
    spell-class: ".buff.LightwalkSpell"
    block-type: light[level=15]
    allowed-types: [air, cave_air]
    follow: look
    max-distance: 24
    visible-to: everyone
    update-interval: 3
```
