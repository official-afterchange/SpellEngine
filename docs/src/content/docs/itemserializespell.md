---
title: "ItemSerializeSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/command/ItemSerializeSpell.java)

```yml
spell-class: ".command.ItemSerializeSpell"
```



## Description:

Spell serialises the handheld item into different supported [ItemStack object formats](/SpellEngine/magic-item-config/#formats) and saves it in YAML format as a magic item in `./plugins/SpellEngine/items/` (SpellEngine does not load these items, you have to move them to a spell file or `general.yml` just like any other [Magic Items](/SpellEngine/magic-items/)).



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `serializer-key` | Can be [`external::spigot`](https://www.spigotmc.org/wiki/itemstack-serialization/). It can also be [`external::vanilla`](https://minecraft.wiki/w/Argument_types#item_stack). | String | `"external::spigot"` |
| `indentation` | This is the indentation the ItemStack YAML object will generate. | Integer | `4` |
| `items` | Items to serialise: `main_hand`, `off_hand`, `hotbar`, `armor`, or `inventory`. | String | `"main_hand"` |
| `file-name` | Name of the file (without `.yml`). Existing files are never overwritten: a `-2`, `-3`... suffix is added. | String | `<player>-<yyyyMMdd-HHmmss>` |
| `item-name` | Key of the saved magic items. Duplicates get a `_2`, `_3`... suffix. | String | Material name |
| `header` | YAML header written at the top of the file. | String | |
| `str-no-item` | Sent when there is no item to serialise. | [Rich Text](/SpellEngine/expression/#rich-text) | `"You must be holding an item in your hand."` |
| `str-failed` | Sent when the item could not be serialised or saved. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Unable to serialize the item."` |
| `str-saved` | Sent once the file is saved. `%file`: file name, `%count`: number of items. | [Rich Text](/SpellEngine/expression/#rich-text) | `"Saved %count item(s) to %file."` |



## Example:

```yml
item-serialise:
    spell-class: ".command.ItemSerializeSpell"
    indentation: 2
    serializer-key: external::vanilla
    str-cast-self: "Item serialised."
```
