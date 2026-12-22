---
title: "BlinkSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/BlinkSpell.java)

```yml
spell-class: ".targeted.BlinkSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

Teleports the caster to the [targeted block](/SpellEngine/spell-configuration/#block-target).
- If the bottom side of the block is targeted, `pass-through-ceiling` controls whether the caster is teleported above or below the ceiling. The two blocks above have to be passable to check if the caster fits in the space.
- Otherwise, the spell will first check above the target block and then on the targeted side to see if the caster fits in the two blocks.



## Configuration:

* These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.
* [General spell range options](/SpellEngine/spell-configuration/#targeting-options) control how far the caster can blink.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `str-cant-blink` | If the Blink fails, it will send this message. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You can't blink there."` |
| `pass-through-ceiling` | Defines whether or not to pass through ceilings if the bottom side of the block is targeted. If `false`, the caster will teleport below the ceiling instead. | Boolean | `false` |



## Example:

```yml
blink:
    spell-class: ".targeted.BlinkSpell"
    range: 20
```
