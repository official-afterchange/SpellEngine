---
title: "TimeSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/TimeSpell.java)

```yml
spell-class: ".instant.TimeSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` - |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

This spell changes the time of the world the caster is in. Spell Power does not affect this spell.

## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `time` | This is a number from `0` to `24000`. Some approximate values are: `0` is dawn, `6000` is noon, `12000` is dusk, and `18000` is midnight. Its old name, `time-to-set`, still works. | Integer | `0` |
| `str-announce` | The message to send to all players in the world when the time is changed. | [Rich Text](/SpellEngine/expression/#rich-text) | `""` |
| `add-time` | Whether the time is added to the current time of the world instead of replacing it. | Boolean | `false` |
| `set-player-time` | To reset player time, and sync it with world time, use `time: 0` with this enabled. | Boolean | `false` |



## Example:

```yaml
Dawn:
    spell-class: ".instant.TimeSpell"
    name: Dawn
    cast-item: blaze_rod
    str-announce: The sun is finally rising!
    time: 22550
    cooldown: 200
```
