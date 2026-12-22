---
title: "Boss Bar Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/BossBarEffect.java)

```yml
effect: bossbar
```



## Description:

Shows a message on the boss bar.



## Configuration:

These options (except for `namespace-key` before `4.0-Beta-13-patch-1`) support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `namespace-key` | Defines boss bar [namespaced key](https://minecraft.wiki/w/Resource_location) to allow for multiple bars to be present at a time. You can only specify the key as the namespace is always `spellengine`. | String |  |
| `title` | Title of the boss bar. | [Rich Text](/SpellEngine/expression/#rich-text) |  |
| `remove` | If true, instead remove the boss bar associated with the namespace key. | Boolean | `false` |
| `visible` | Defines if the boss bar is visible. | Boolean | `true` |
| `broadcast` | Defines if this boss bar should be broadcast to all players. | Boolean | `false` |
| `use-viewer-as-target` | Determines the recipient of variable replacement. | Boolean | `false` |
| `use-viewer-as-default` | Determines the recipient of variable replacement. | Boolean | `true` |
| `duration` | Duration of the boss bar in server ticks. 0 is indefinite. | Integer | `60` |
| `progress` | Progress of the boss bar. | Double | `1` |
| `max-value` | Max value for the bossbar. | Double | `100` |
| `max-variable` | Max value fetched from a variable. | [Variable name](/SpellEngine/variables/) |  |
| `color` | Color of the boss bar. | [Bar Color](https://jasperlorelai.eu/paperdocs/-/org/bukkit/boss/BarColor.html) | `"red"` |
| `style` | Style of the boss bar: solid, or split in segments. | [Bar Style](https://jasperlorelai.eu/paperdocs/-/org/bukkit/boss/BarStyle.html) | `"solid"` |
| `variable` | Name of the variable to display on the boss bar. | [Variable name](/SpellEngine/variables/) |  |



## Example:

```yaml
bossbar:
    spell-class: ".instant.DummySpell"
    effects:
        eff1:
            position: caster
            effect: bossbar
            title: "&bTest Boss Bar Message!"
            color: RED
            style: SOLID
            progress: 0.75
            duration: 100

variables:
    boss_bar:
        type: player
        default: 1
        min: 1
        max: 100

bossbarvariable:
    spell-class: ".instant.DummySpell"
    str-cast-self: "%var:boss_bar%"
    effects:
        eff1:
            position: caster
            effect: bossbar
            title: "&eBoss Bar Variable:"
            color: GREEN
            style: SEGMENTED_20
            variable: boss_bar
            max-value: 100
            duration: 100
```
