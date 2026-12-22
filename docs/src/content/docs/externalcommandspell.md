---
title: "ExternalCommandSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/ExternalCommandSpell.java)

> This spell extends its options from [Instant Spell](/SpellEngine/instant-spell/).
```yml
spell-class: ".ExternalCommandSpell"
```



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `disabled` - Plays the effect at the caster's position after all commands in `command-to-execute-later` are executed.



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Spell executes the specified commands. It can be configured to run the commands as the caster, targeted player, or console.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `command-to-block` | Leave out the first `/`. The command is blocked if it starts with a listed item. | String List |  | `false` |
| `command-to-execute` | Leave out the first `/`. You may list `DELAY <ticks>` to delay listed commands. | String List |  | Depends on `do-variable-replacement` |
| `command-to-execute-later` | Works just like `command-to-execute` after `command-delay`. | String List |  | `false` |
| `temporary-permissions` | A list of temporary permission nodes to grant for casting specific commands they won't have permission to execute. They are granted only while the commands run, and only if the player does not already have them. Grant only what the commands need. | String List |  | `false` |
| `command-delay` | The delay in server ticks to execute the commands in `command-to-execute-later`. | Integer | `0` | `true` |
| `allow-target-selectors` | Whether players may use target selectors (`@a`, `@e[...]`...) in the arguments put in the commands (`%1`, `%arg:1%`...). Off by default: with `give %1 diamond`, a player could otherwise give diamonds to every player. Casts from the console and command blocks are not checked. | Boolean | `false` | `true` |
| `str-selector-not-allowed` | Sent to a player whose arguments contain a target selector when `allow-target-selectors` is off. | String | `"&4You cannot use target selectors (@) here."` | `false` |
| `block-chat-output` | Blocks the chat messages sent to the player while the commands run, until the end of the tick (action bar messages are not affected). | Boolean | `false` | `false` |
| `store-chat-output` | String variable name to store the chat output of the commands in. Lines are separated by `\n`. The variable is set two ticks after the cast, once the commands have run. | String | | `false` |
| `require-player-target` | Whether the spell needs a targeted player, who is then the target of the commands. Such a spell cannot be cast from the console. | Boolean | `false` | `false` |
| `do-variable-replacement` | Lets you use [string expressions](/SpellEngine/expression/#string) in commands. | Boolean | `false` | `true` |
| `execute-as-target-instead` | Executes specified commands as the targeted player if `require-player-target` is set to true. | Boolean | `false` | `true` |
| `execute-on-console-instead` | Whether the console runs the commands instead of the caster. | Boolean | `false` | `true` |
| `use-target-variables-instead` | If `do-variable-replacement` and `require-player-target` are set to true, it will parse the targeted player's variable values for the `%var` parameter. | Boolean | `false` | `true` |
| `str-blocked-output` | Sent to the player once the commands have run, when `block-chat-output` is on. Nothing is sent if it is empty. | String |  | `false` |
| `str-cant-use-command` | The message sent when the player attempts to execute a command from `command-to-block`. | [Rich Text](/SpellEngine/expression/#rich-text) | `"&4You don't have permission to do that."` | `true` |
| `str-no-target` | Sent to the caster when the spell finds no target. Unlike most spells, it has a default. | [Rich Text](/SpellEngine/expression/#rich-text) | `"No target found."` | `false` |


### Additional Placeholders:

* `command-to-execute` - always supported:
    - `%<index>` starting from `%1`: Passed spell cast arguments.



## Example:

```yml
hello:
    spell-class: ".ExternalCommandSpell"
    execute-on-console-instead: true
    do-variable-replacement: true
    command-to-execute: ['say %a says "hello"!']
```
```yml
version:
    spell-class: ".ExternalCommandSpell"
    temporary-permissions: [bukkit.command.version]
    command-to-execute: [version]
    command-delay: 20
    command-to-execute-later: [version SpellEngine]
```
```yml
maxhp:
    # Set max health to a value with:
    # /c maxhp (number)
    spell-class: ".ExternalCommandSpell"
    temporary-permissions: [spellengine.command.variable.modify]
    do-variable-replacement: true
    command-to-execute: ["se variable modify meta_max_health %a =%1"]
```
```yml
tpToBed:
    spell-class: ".ExternalCommandSpell"
    incantations: ["/home bed"]
    temporary-permissions: [minecraft.command.teleport]
    do-variable-replacement: true
    command-to-execute: ["minecraft:teleport %a %var:meta_bed_location_x:0% %var:meta_bed_location_y:0% %var:meta_bed_location_z:0%"]
    str-cast-self: "Teleported to bed location. If nothing happened, your bed location is not set, and you should see an error in the console."
```
