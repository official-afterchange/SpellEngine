---
title: "CloseDialogSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/CloseDialogSpell.java)

```yml
spell-class: ".targeted.CloseDialogSpell"
```




## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Closes a dialog for the player target and returns them to the previous non-dialog or game menu screen.



## Example:

```yml
close_dialog:
    spell-class: ".targeted.CloseDialogSpell"
    helper-spell: true
```
