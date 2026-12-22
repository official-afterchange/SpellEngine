---
title: "Magic Item String"
---

## Configuration:

* Note that it's usually ideal to reference a predefined [Magic Item](/SpellEngine/magic-items/) instead.
* The item data is optional, meaning it is sufficient to just specify the [item type](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) instead.
* This format follows JSON in string form: `'itemType{itemData, itemData, ...}'`.
* Instead of that format you can also extend existing [predefined magic items](/SpellEngine/magic-items/) (e.g. `magicItem`) with `magicItem{itemData, itemData, ...}`.

| Data | Description | Type | Example |
|:-----|:------------|:----:|:--------|
| `name` | Display name of the item. | [Formatted Text](/SpellEngine/expression/#formatted-text) | `stone_sword{name:"God Sword"}` |
| `amount` | Amount of the item. | Integer | `stone_sword{amount:2}` |
| `durability` | Durability of the item. | Integer | `stone_sword{durability:10}` |
| `repair-cost` | Repair penalty | Integer | `stone_sword{repair_cost:10}` |
| `custom-model-data` | Custom model data of the item. | Integer | `stone_sword{custom-model-data:20}` |
| `item-model` | Identifier referencing the item model. Referencing a nonexistant model causes the missing model (purple/black) to render. | [Identifier](https://minecraft.wiki/w/Identifier) | `stone_sword{item-model:"spellengine:my_model"}` |
| `power` | Sets the approximate power of the firework. Each level of power is half a second of flight time. It should be `[0, 127]`. | Integer | `firework_rocket{power:1}` |
| `firework-effect` | Follows strict format: `fireworkType hasTrail hasFlicker colors fadeColors`. `fireworkType` must be one of [these](https://jasperlorelai.eu/paperdocs/-/org/bukkit/FireworkEffect.Type.html). `hasTrail` & `hasFlicker` must be either `true` or `false`. `colors` must be hex colors (without the `#` character), and you can list multiple separated by `,`. `fadeColors` follows the same format as `colors`, but it is optional unlike all other options. | String | `firework_rocket{firework_effect:"ball true true ff0000,ffffff,0000ff"}` |
| `firework-effects` | Same as above, but in list form. | String list | `firework_rocket{firework_effects:["ball true true ff0000,ffffff,0000ff", "ball true true 000000"]}` |
| `unbreakable` | Make the item unbreakable. | Boolean | `stone_sword{unbreakable:true}` |
| `hide-tooltip` | **Since `1.21` this does not work. We don't have an alternative yet.** Hide extra [item tooltip](https://minecraft.wiki/w/Tooltip#Item_tooltips) information. | Boolean | `stone_sword{hide_tooltip:true}` |
| `color` | Hex color of the item. | String | `leather_boots{color:#214365}` |
| `potion-type` | [Potion type](https://jasperlorelai.eu/paperdocs/-/org/bukkit/potion/PotionType.html) | String | `potion{potion-type:mundane}` |
| `potion-effects` | A list of potion effects in the format: <code>[\<type\>](/SpellEngine/registry/#potion-effect-type) [strength] [duration] [ambient] [particles] [icon]</code><br>- Only `type` is required.<br>- `duration` is `600` ticks, by default.<br>- `amplifier` is at `0` by default.<br>- `ambient`, `particles`, and `icon` are `false` by default, but may be `true`. | String list | `potion{potion-effects:["speed 1 600"]}` |
| `skull-owner` | Player username of a skull (`player_head`). This (or `uuid`) and `texture` are required for the skull to be generated. | String | |
| `uuid` | UUID of the skull owner - used instead of `skull-owner` username. | String | |
| `texture` | You can find this and `signature` from a player's username using [this tool](https://mineskin.org/). | String | |
| `signature` | Signature of the `texture`, given by the same tool. | String | |
| `title` | Title of the item. | [Formatted Text](/SpellEngine/expression/#formatted-text) | `written_book{title:"Interesting Book"}` |
| `author` | Author of the item. | [Formatted Text](/SpellEngine/expression/#formatted-text) | `written_book{author:"God"}` |
| `pages` | A list of strings representing the pages of the book. Line breaks can be represented with `\n`, `<br>`, or `<newline>`. | [Formatted Text](/SpellEngine/expression/#formatted-text) List | `written_book{pages=["Page 1:\n\nparagraph 1<br><br>paragraph 2<br><br>paragraph 3", "Page 2"]}` |
| `enchants` | [Enchantments](/SpellEngine/registry/#enchantments) of the item and their level. | `enchant: level` | `stone_sword{enchants:{ fire_aspect:1, smite:2, sharpness:3 }}` |
| `fake-glint` | Applies a fake enchantment glint to the item if it has no enchantments. | Boolean | `stone_sword{fake-glint:true}` |
| `attributes` | Attribute modifiers of the item. | [Attributes](/SpellEngine/attributes/) | |
| `lore` | Lore of the item. | [Formatted Text](/SpellEngine/expression/#formatted-text) List | `stone_sword{lore:["&aVery Strong", "&bStrong", Sword]}` |
| `patterns` | A list of strings representing banner patterns - <code>[(pattern)](/SpellEngine/registry/#banner-patterns) [(color)](https://jasperlorelai.eu/paperdocs/-/org/bukkit/DyeColor.html)</code>. | String list | |
| `block-data` | [Block States](https://minecraft.wiki/w/Block_states) key-value pairs, stored in square brackets list. | String | `stone_sword{block-data: [state_1=value, state_2=value, ...]}` |
| `ignored-attributes` | Documented [here](/SpellEngine/magic-items/#ignored-attributes). | String list | |
| `blacklisted-attributes` | Documented [here](/SpellEngine/magic-items/#blacklisted-attributes). | String list | |
| Matching strictness options | Documented [here](/SpellEngine/magic-items/#strictness). |  | |



## Full Example:

```yml
item-option: 'diamond_sword{name:"&aGod Sword", amount:3, enchants:{ fire_aspect:1, smite:2, sharpness:3 }, lore:[Very, Strong, Sword]}'
```
