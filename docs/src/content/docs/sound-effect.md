---
title: "Sound Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/SoundEffect.java)

```yml
effect: sound
```



## Description:

Plays a Minecraft sound. You can use [the Soundboard resource](https://jasperlorelai.eu/soundboard) to assist you in setting up this effect.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `sound` | Sound name. Can be a resource pack's sound name. | String | `entity.llama.spit` |
| `volume` | The volume of the sound. | Float | `1` |
| `pitch` | The pitch of the sound. (0-2) | Float | `1` |
| `category` | Define a [sound category](https://jasperlorelai.eu/paperdocs/-/org/bukkit/SoundCategory.html). | String | `"master"` |



## Example:

```yml
sound:
    spell-class: ".instant.DummySpell"
    effects:
      Sound:
        position: target
        effect: sound 
        sound: entity.zombie_villager.converted
        volume: 4
        pitch: 0.8
```
