---
title: "CommandStorageSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/CommandStorageSpell.java)

```yml
spell-class: ".instant.CommandStorageSpell"
```




## Description:

Instant spell, capable of storing [command storage](https://minecraft.wiki/w/Command_storage_format) data into SpellEngine variables. Numeric variables can store numeric storage data; string variables will attempt to parse the data of any type to string, but if it fails, it will store the raw NBT found (e.g. arrays will store the stringified `["a", "b"]`).



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Type |
|:------:|:----:|
| `tag` | String |
| `container-id` | [Namespaced key](https://minecraft.wiki/w/Resource_location) (Defaults to `minecraft` namespace) |
| `variable` | [Variable](/SpellEngine/variables/) name |



## Example:

```yml
variables:
    temp_array: {type: playerstring}

storage:
    spell-class: ".ExternalCommandSpell"
    always-granted: true
    do-variable-replacement: true
    command-to-execute: ['data modify storage spellengine:temp array append value "item"']

storage_cmd:
    spell-class: ".instant.CommandStorageSpell"
    always-granted: true
    variable: temp_array
    container-id: spellengine:temp
    tag: array
```
