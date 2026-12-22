---
title: "ManaSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/ManaSpell.java)

```yml
spell-class: ".instant.ManaSpell"
```



## Description:

Instant spell. A spell that restores mana.



## Configuration:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `mana` | How much mana to restore. Negative value takes mana instead. | Integer | `25` |
| `power-affects-mana` | Whether the spell's power multiplies the mana given. | Boolean | `true` |



## Example:

```yml
mana:
  spell-class: ".instant.ManaSpell"
  name: mana
  cooldown: 30
  cast-item: stick
  cost:
    - health 2
  str-cost: "2 health"
  mana: 25
```
