---
title: "OffhandCooldownSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/OffhandCooldownSpell.java)

> This spell extends its options from [Instant Spell](/SpellEngine/instant-spell/).
```yml
spell-class: ".OffhandCooldownSpell"
```



## Description:

This spell displays the cooldown of the configured spell as item amount in the player's offhand slot. The item is only shown while the slot is empty, never over an item of the player, and the player cannot take, use or drop it. Players are added to the spell's tracking list upon casting, and removed upon death, logging out, or plugin reload.



## Configuration:

| Option | Description | Default |
|:-------|:------------|:-------:|
| `item` | The item is placed in the slot and used to display the cooldown. Can be [Magic Item String](/SpellEngine/magic-item-string/) or [Magic Item Config](/SpellEngine/magic-item-config/). | `"stone"` |
| `spell` | The spell to display the cooldown of. |  |



## Example:

```yml
offhandcooldown:
  spell-class: ".OffhandCooldownSpell"
  item: stone
  spell: prayer
```
