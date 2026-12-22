---
title: "DummySpell"
---

[Source Code (instant)](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/DummySpell.java) · [Source Code (targeted)](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/DummySpell.java) · [Source Code (buff)](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/buff/DummySpell.java)

## Description

These spells have no exclusive configuration options but can be used in a variety of ways because of that (E.g. using the `instant_dummy` spell to change [variables](/SpellEngine/variables/)).



### Variable Example:

This is handy because it changes the variable and has no other effects on the player or its surroundings, a nifty way to optimise your spell!
```yml
variablechangedummyspell:
    spell-class: ".instant.DummySpell"
    variable-mods-cast:
        - variable +1
```


### Type Examples:

```yml
instant_dummy:
    spell-class: ".instant.DummySpell"

buff_dummy:
    spell-class: ".buff.DummySpell"
    duration: 20
    toggle: false

targeted_dummy:
    spell-class: ".targeted.DummySpell"
```
