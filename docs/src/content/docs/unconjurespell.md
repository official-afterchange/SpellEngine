---
title: "UnconjureSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/UnconjureSpell.java)

```yml
spell-class: ".instant.UnconjureSpell"
```



## Description:

Removes specified items from the caster's inventory including the hovered item.



## Configuration:

| Option | Description |
|:-------|:------------|
| `items` | A string list of items written using the [Magic Item String](/SpellEngine/magic-item-string/) format that should be unconjured. Quantity can be specified by separating it by a space from the item to make it match against stacks instead. |



## Example:

```yml
unconjure:
    spell-class: ".instant.UnconjureSpell"
    items:
        - paper 64
```
