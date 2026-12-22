---
title: "Sound Personal Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/SoundPersonalEffect.java)

```yml
effect: soundpersonal
```

## Description:

Plays a Minecraft sound to specific targets. You can use [the Soundboard resource](https://jasperlorelai.eu/soundboard) to assist you in setting up this effect.



## Configuration:

This spell extends options from the [Sound Effect](/SpellEngine/sound-effect/). These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `target` | Defines who the sound should be played for. Can be: `position`, `target`, or `caster`. `position` means to play it for the entity specified by the `position` option. | String | `"position"` |
| `broadcast` | Defines if the effect should be played to everyone online. | Boolean | `false` |
| `use-listener-as-target` | Determines the recipient of variable replacement. | Boolean | `false` |
| `use-listener-as-default` | Determines the recipient of variable replacement. | Boolean | `true` |
| `resolve-sound-per-player` | Determines variable replacement for the option. | Boolean | `false` |
| `resolve-pitch-per-player` | Determines variable replacement for the option. | Boolean | `false` |
| `resolve-volume-per-player` | Determines variable replacement for the option. | Boolean | `false` |
| `resolve-category-per-player` | Determines variable replacement for the option. | Boolean | `false` |
