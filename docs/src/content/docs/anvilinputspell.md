---
title: "AnvilInputSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/AnvilInputSpell.java)

```yml
spell-class: ".instant.AnvilInputSpell"
```




## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Instant spell, which opens an anvil view for a player, awaiting user input. If the anvil result item is clicked, the "rename text" of the item is stored in a variable. The config can compare against an initial value during `spell-on-close` cast to know if a new value was submitted (see [Example](#example)). The menu is closed on plugin reload.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Supports expressions |
|:-------|:------------|:----:|:--------------------:|
| `title` | Title of the anvil menu. | [Rich Text](/SpellEngine/expression/#rich-text) | `true` |
| `variable-name` | Variable that stores the text the player typed. | **String [Variable](/SpellEngine/variables/)** name | `false` |
| `spell-on-close` | Cast whenever the menu is closed, including when the player quits the server. Menus are closed on plugin reload, so this spell is cast then too. | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) | `false` |



## Example:

```yml
variables:
    user_name:
      type: playerstring

user_input:
    spell-class: ".instant.AnvilInputSpell"
    always-granted: true
    title: "Enter your name:"
    variable-name: user_name
    spell-on-close: user_input_process
    variable-mods-cast: [user_name =null]

user_input_process:
    spell-class: ".instant.DummySpell"
    helper-spell: true
    modifiers: [variable user_name=null deny]
    str-cast-self: "Your new name is: %var:user_name%"
```
