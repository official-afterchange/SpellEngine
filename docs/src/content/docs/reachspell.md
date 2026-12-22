---
title: "ReachSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/ReachSpell.java)

```yml
spell-class: ".buff.ReachSpell"
```



:::caution
You can instead use the `block_interaction_range` and `entity_interaction_range` attributes (See [attribute meta variables](/SpellEngine/meta-variables/#attribute-meta-variables)).
:::



## Targeting:

This spell can only be cast by/on players.



## Description:

A buff spell that lets the player place and (instantly) destroy [targeted blocks](/SpellEngine/spell-configuration/#block-target).



## Buff Uses:

Buff spell [Uses](/SpellEngine/buff-spell/#uses) increment whenever the player right clicks or left clicks.



## Configuration:

* This spell uses [general range options](/SpellEngine/spell-configuration/#targeting-options).
* Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `consume-blocks` | Defines whether to use blocks in the player's inventory as a cost for placement. | Boolean | `true` | `true` |
| `drop-blocks` | Defines whether broken blocks should drop as items. | Boolean | `true` | `true` |
| `disallowed-break-blocks` | [Materials](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) | String List |  | `false` |
| `disallowed-place-blocks` | [Materials](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) | String List |  | `false` |



## Example:

```yml
reach:
    spell-class: ".buff.ReachSpell"
    description: Place and destroy blocks from far away.
    cast-item: stick
    cooldown: 120
    duration: 60
    range: 15
    consume-blocks: true
    drop-blocks: true
    disallowed-break-blocks:
        - air
        - bedrock
    disallowed-place-blocks:
        - air
        - bedrock
    cost:
        - mana 50
    str-cost: 50 mana
    str-cast-self: You gain the ability to manipulate the world around you.
    str-fade: You can no longer manipulate the world around you.
```
