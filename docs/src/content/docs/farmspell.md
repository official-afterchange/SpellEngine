---
title: "FarmSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/FarmSpell.java)

```yml
spell-class: ".targeted.FarmSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

Targeted Spell. Make crops grow around the target location.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `crop-type` | The [crop type](/SpellEngine/other-data-types/#block-data) to grow if the farmland is empty. | String | `"wheat"` |
| `resolve-crop-type-per-crop` | Defines expression evaluation behaviour. | Boolean | `false` |
| `radius` | Radius of the growth. | Integer | `3` |
| `power-affects-radius` | Whether the spell's power multiplies the radius. | Boolean | `true` |
| `growth` | How many ages each crop grows. A crop the spell plants starts at age `growth - 1`. | Integer | `1` |
| `resolve-growth-per-crop` | Defines expression evaluation behaviour. | Boolean | `false` |
| `targeted` | If `false`, the growth location will be set to the player's current location. If `true`, the spell will look for a [targeted block](/SpellEngine/spell-configuration/#block-target). | Boolean | `false` |
| `check-plugins` | When a player casts the spell, whether a block place event is called for each crop planted or grown, so that protection plugins can refuse it. Refused crops are left out. | Boolean | `true` |
| `grow-wart` | Whether the spell should grow warts. | Boolean | `false` |
| `grow-wheat` | Whether the spell should grow wheat. | Boolean | `true` |
| `grow-carrots` | Whether the spell should grow carrots. | Boolean | `true` |
| `grow-potatoes` | Whether the spell should grow potatoes. | Boolean | `true` |
| `grow-beetroot` | Whether the spell should grow beetroot. | Boolean | `false` |



## Example:

```yml
farm:
    spell-class: ".targeted.FarmSpell"
    name: farm
    spell-icon: wheat_seeds
    cast-item: book
    description: Make crops grow nearby.
    cooldown: 10
    radius: 3
    growth: 1
    targeted: false
    cost:
        - mana 75
        - wheat_seeds 2
    str-cost: 75 mana and 2 wheat seeds
    str-cast-self: The crops around you grow quickly.
    str-no-target: There are no crops nearby.
```
