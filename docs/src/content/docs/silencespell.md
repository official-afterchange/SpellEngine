---
title: "SilenceSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/SilenceSpell.java)

```yml
spell-class: ".targeted.SilenceSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that takes away the target's ability to cast spells.



## Configuration:

* This spell supports [Spell Filter](/SpellEngine/spell-filter/#config) options: the spells that pass the filter can still be cast. Without a filter, no spell can be cast.
* Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `prevent-cast` | Whether to stop the target from casting spells. | Boolean | `true` | `false` |
| `prevent-chat` | Whether to stop the target from using chat. | Boolean | `false` | `false` |
| `prevent-commands` | Whether to stop the target from using commands. | Boolean | `false` | `false` |
| `notify-helper-spells` | When true, a silenced helper spell also displays the `str-silenced` message to its caster. | Boolean | `true` | `false` |
| `notify-passive-spells` | When true, a silenced passive spell also displays the `str-silenced` message to its caster. | Boolean | `true` | `false` |
| `spell-on-denied-cast` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast whenever the target's spell was silenced. | String |  | `false` |
| `spell-on-denied-chat` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast whenever the target's chat was silenced. | String |  | `false` |
| `spell-on-denied-command` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) to cast whenever the target's command was silenced. | String |  | `false` |
| `duration` | How long, in ticks, the silence spell lasts. | Integer | `200` | `true` |
| `power-affects-duration` | Whether the spell's power multiplies the duration. | Boolean | `true` | `true` |
| `str-silenced` | String message sent to any player who is silenced. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You are silenced!"` | `true` |



## Example:

```yml
SilenceAllow:
    spell-class: ".targeted.SilenceSpell"
    range: 12
    prevent-cast: true
    prevent-chat: false
    prevent-commands: false
    duration: 30
    cooldown: 16
    spells: # Spell Filter option, allows casting of only these spells
        - list
        - help
    cost:
        - mana 35
    str-cost: 35 mana
    str-no-target: No target.
    str-cast-self: "You silence %t."
    str-cast-target: "%a silences you."
    str-silenced: "You are silenced."
```

```yml
SilenceDeny:
    spell-class: ".targeted.SilenceSpell"
    range: 12
    prevent-cast: true
    prevent-chat: false
    prevent-commands: false
    duration: 30
    cooldown: 16
    denied-spells: # Spell Filter option, denies casting of only these spells
        - list
        - help
    cost:
        - mana 35
    str-cost: 35 mana
    str-no-target: No target.
    str-cast-self: "You silence %t."
    str-cast-target: "%a silences you."
    str-silenced: "You are silenced."
```
