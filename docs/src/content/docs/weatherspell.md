---
title: "WeatherSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/WeatherSpell.java)

```yml
spell-class: ".instant.WeatherSpell"
```




## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

Modifies the world or player weather.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `rain` | Enables or disables rain as the current weather in the world. | Boolean | Unset |
| `thunder` | Enables or disables thunder as the current weather in the world. | Boolean | Unset |
| `duration-clear`, `duration-weather`, `duration-thunder` | Overrides the default randomised weather timers caused by weather changes. These timers determine how long the current state will last before it gets toggled back ([See Minecraft Wiki](https://minecraft.wiki/w/Weather#Java_Edition_mechanics)). | Integer server ticks |  |
| `player-weather` | Ignores all other options because it affects only the player weather. Requires a player targert (or caster). | `clear`, `downfall` or `reset` |  |



## Example:

```yml
short-rain:
    spell-class: ".instant.WeatherSpell"
    always-granted: true
    rain: true
    duration-weather: 100
```
