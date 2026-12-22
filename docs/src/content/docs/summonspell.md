---
title: "SummonSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/SummonSpell.java)

```yml
spell-class: ".targeted.SummonSpell"
```



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `delayed` - Plays the effect on the player that accepts a teleportation request.



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `true` |



## Description:

This spell teleports players. If spell cast arguments are passed either with [the cast command](/SpellEngine/commands/#se-cast-self) or [subspell `args`](/SpellEngine/cast-arguments/#args), the player whose username is passed as the first argument will be teleported to the caster. If no arguments are passed, then the caster has to [target a sign block](/SpellEngine/spell-configuration/#block-target) with the username of a player that should be teleported to the sign.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `max-accept-delay` | Max accept delay (in ticks). | Integer | `90` | `true` |
| `require-exact-name` | Defines if the spell should require the exact player name. | Boolean | `false` | `true` |
| `require-acceptance` | Defines if the spell requires the player's acceptance. | Boolean | `true` | `true` |
| `accept-command` | Accept command - what they write after a `/`. | String | `"accept"` | `false` |
| `str-usage` | Message sent to the caster when he uses the spell in the wrong way. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Usage: /cast summon, or /cast summon while looking at a sign with a player name on the first line."` | `true` |
| `str-summon-pending` | Message sent to the caster. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You are being summoned! Type /accept to teleport."` | `true` |
| `str-summon-expired` | Message sent when the summon expires. | [Rich Text](/SpellEngine/expression/#rich-text) | `"The summon has expired."` | `true` |
| `str-summon-accepted` | Message sent when the target accepts the summon. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You have been summoned."` | `true` |



## Example:

```yml
summon_helper:
    spell-class: ".targeted.SummonSpell"
    require-exact-name: false
    require-acceptance: true
    max-accept-delay: 90
    accept-command: accept
    str-usage: |
        Usage: /cast summon <playername>, or /cast summon 
        while looking at a sign with a player name on the first line.
    str-no-target: Target player not found.
    str-summon-pending: You are being summoned! Type /accept to teleport.
    str-summon-accepted: You have been summoned.
    str-summon-expired: The summon has expired.
```
