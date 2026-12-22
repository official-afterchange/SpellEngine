---
title: "MenuSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/MenuSpell.java)

> This spell extends its options from [Instant Spell](/SpellEngine/instant-spell/).
```yml
spell-class: ".MenuSpell"
```



## [Spell Effect Positions](/SpellEngine/spell-effects/#effect-positions):

* `special` - Plays the effect at the caster's location when they open a menu.



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

A spell that opens an inventory GUI with options.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `title` | The title of the menu. Supports variable replacement. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Window Title <spellName>"` | `true` |
| `delay` | Delays the open event by server ticks. You should set this to at least 1 when chaining menu spells. | Delay | `0` | `true` |
| `require-entity-target` | If set to true targets entities to cast a spell on. | Boolean | `false` | `true` |
| `require-location-target` | If set to true target locations to cast the spell at. | Boolean | `false` | `true` |
| `target-opens-menu-instead` | If set to true, open the GUI for the targeted entity if `require-entity-target` is true. | Boolean | `false` | `true` |
| `bypass-normal-cast` | **In most cases, you don't want to change this.** If set to `false` all sub-spells in all options will not be cast as a [sub-spell](/SpellEngine/spell-chaining/#sub-spells), but as a [main spell](/SpellEngine/spell-chaining/#main-spells). By default, sub-spells are cast in [partial mode](/SpellEngine/cast-arguments/#mode), ignoring cooldowns and other things listed. But if you need cooldowns processed, ideally use the `full` mode (e.g. `spell(mode=full)`), because cast arguments are the preffered way of modifying sub-spell casting. This option set to `false` will ignore all cast arguments of all sub-spells, and force them to be cast in [hard mode](/SpellEngine/cast-arguments/#mode). | Boolean | `true` | `true` |
| `filler` | An item to fill slots without items. Uses the [Magic Item String](/SpellEngine/magic-item-string/) format. | String |  | `false` |
| `stay-open-non-option` | If set to true, when empty slots or fillers are clicked, the menu will stay open. | Boolean | `false` | `true` |
| `min-rows` | The spell usually resizes the GUI to fit in all options. You can alternatively set a minimum amount of set rows. | Integer | `0` | `true` |
| `options` | A config section with keys that may be random, and values which follow [Menu Option](#option-configuration) configuration. | Config Section |  |  |


### Option Configuration:

| Option | Description |
|:-------|:------------|
| `slot` | The slot to put this item in. The latest will override the previous item if two items have the same slot. Option modifiers can control this and have a specific item appear based on the condition. |
| `slots` | A list of slots to put the item in. The behaviour is the same as above. If both `slot` and `slots` are defined, `slot` will be ignored. |
| `item` | Magic item to display. Can be in string format using the [Magic Item String](/SpellEngine/magic-item-string/) or [Magic Item Config](/SpellEngine/magic-item-config/) format. Custom name and lore support variable replacement. |
| `items` | List of magic items, using the [Magic Item String](/SpellEngine/magic-item-string/) format, to pick one random item from. If this is defined, it will ignore `item`. |
| `quantity` | Quantity of the specified `item`. This can be a variable name. |
| `modifiers` | [Modifiers](/SpellEngine/modifiers/) which determine whether the item is displayed in the slot. |
| `spell` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast if the item is left clicked. |
| `spell-right` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast if the item is right clicked. |
| `spell-sneak-left` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast if the item is left clicked while sneaking. |
| `spell-sneak-right` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast if the item is right clicked while sneaking. |
| `spell-drop` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast if the item is dropped with the drop key. |
| `spell-swap` | [Sub-spell](/SpellEngine/spell-chaining/#sub-spells) cast if the item is swapped offhand with the swap key. |
| `power` | The spell power of the clicked spell. |
| `stay-open` | Defaults to `false`. Determines whether the menu should stay open when an item is clicked. The menu is reopened (refreshed) if the item is clicked cast a spell that was cast successfully. If it doesn't cast successfully, it doesn't close the menu. |



## Examples:

```yml
Menu:
    spell-class: ".MenuSpell"
    cooldown: 2
    bypass-normal-cast: false
    options: # You can have more than one defined option
        option1: # The name of the option can be anything
            slot: 0 # The first slot starts from 0 to 53
            item: stone
            quantity: 64
            stay-open: false
        option2:
            slot: 1
            item: stone
            quantity: 32
            stay-open: true # Leave the menu open if you select this
```
```yml
CoordsMenu: # A simple example yet a great way to use variable replacement in a MenuSpell
    spell-class: ".MenuSpell"
    cast-item: compass
    title: "&4This GUI shows your coordinates!"
    options:
        coordinates:
            slot: 1
            item: # In this case the item option is a configuration section
              type: compass
              name: "&7&lCoordinates"
              lore:
                - "&9You are now at..."
                - "&cX: &4%var:meta_location_x:0% &cY: &4%var:meta_location_y:0% &cZ: &4%var:meta_location_z:0%"
            stay-open: true
        bedcordinates:
            slot: 7
            item:
              type: red_bed
              name: "&b&lBed Coordinates"
              lore:
                - "&9You are now at..."
                - "&cX: &4%var:meta_bed_location_x:0% &cY: &4%var:meta_bed_location_y:0% &cZ: &4%var:meta_bed_location_z:0%"
            stay-open: true
```
