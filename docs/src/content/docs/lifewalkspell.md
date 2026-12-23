---
title: "LifewalkSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/LifewalkSpell.java)

```yml
spell-class: ".buff.LifewalkSpell"
```



## Targeting:

This spell can be cast by/on all living entities.



## Description:

A buff spell that causes flowers and shrubbery to grow where you walk.



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment on `tick-interval`.



## Configuration:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `tick-interval` | How often, in ticks, the spell should update the caster's position to attempt to place more flowers and shrubs. | Integer | `15` |
| `blocks` | List of [materials](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) (may be lowercase) to spawn. Must be listed with the format `material chance`, where `chance` is an integer from 0-100. | String List | `[tall_grass 25, fern 20, poppy 15, dandelion 10, oak_sapling 5]` |
| `check-plugins` | When a player has the buff, whether a block place event is called for each block, so that protection plugins can refuse it. Refused blocks are left out. | Boolean | `true` |



## Example:

```yml
lifewalk:
    spell-class: ".buff.LifewalkSpell"
    description: Flowers grow in your footsteps!
    cast-item: book
    tick-interval: 15
    blocks:
        - dandelion 25
        - poppy 50
    cost:
        - mana 25
        - poppy 1
        - dandelion 1
    use-cost:
        - dandelion 1
    use-cost-interval: 25
    str-cost: 25 mana, 1 poppy, 1 dandelion, plus 1 flower every so often
    str-cast-self: Flowers grow in your footsteps!
    str-cast-others: Flowers grow in %a's footsteps!
    str-fade: Flowers no longer grow in your footsteps.
```
