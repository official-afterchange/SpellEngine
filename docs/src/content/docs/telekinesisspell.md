---
title: "TelekinesisSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/TelekinesisSpell.java)

```yml
spell-class: ".targeted.TelekinesisSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

A targeted spell that allows you to manipulate levers, pressure plates and buttons (see [targeted block](/SpellEngine/spell-configuration/#block-target) options).



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `check-plugins` | Alert other plugins about block changes. | Boolean | `true` |



## Example:

```yml
telekinesis:
    spell-class: ".targeted.TelekinesisSpell"
    description: Manipulate switches and buttons remotely.
    cast-item: stick
    cooldown: 15
    range: 20
    cost:
        - mana 5
    str-cost: 5 mana
    str-no-target: You must target a switch or button.
```
