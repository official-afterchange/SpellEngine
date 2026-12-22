---
title: "PasteSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/PasteSpell.java)

```yml
spell-class: ".targeted.PasteSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `false` |
| `location` | `true` |
| `entity_from_location` | `false` |



## Description:

Targeted Spell that pastes a WorldEdit schematic at the target location. Create a `.schem` file with WorldEdit and put it into `SpellEngine/schematics` folder.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `schematic` | Name of the schematic file. | String | `"none"` | `false` |
| `y-offset` | Modifies the start height location. | Integer | `0` | `true` |
| `undo-delay` | Delay before removing the schematic. | Integer | `0` | `true` |
| `paste-air` | Should the schematic paste air? | Boolean | `false` | `true` |
| `paste-structure-void` | Should the schematic paste `structure_void`? | Boolean | `true` | `true` |
| `remove-paste` | Should the schematic be removed on server stop/reload? | Boolean | `true` | `true` |
| `paste-at-caster` | When `false`, the spell will paste the schemnatic at a [targeted block](/SpellEngine/spell-configuration/#block-target). | Boolean | `false` | `true` |
| `prevent-overwrite` | When unspecified or empty, all blocks are overwritten like usual. When `true`, after filtering out `paste-air` & `paste-structure-void`, this option will prevent the paste from succeeding if a schematic block overrides any block in the world. When a Predicate, it only prevents overwriting of blocks that match the predicate. For example, you can allow the replacement of blocks that have the [`#replaceable`](https://minecraft.wiki/w/Block_tag_(Java_Edition)#replaceable) tag (plants, liquids, water, etc. - **but also `light` blocks**). But you can easily prevent extra blocks with the predicate, like `light`, `barrier`, `bedrock`, etc.<br/><br/>For example: `"!#replaceable && (light && bedrock && barrier)"` | `true` (for all blocks) or [Predicate](/SpellEngine/other-data-types/#predicate) of [Material](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Material.html) (exclusively block types) | `false` |
| `transformations` | Section list of ordered [affine transformations](https://en.wikipedia.org/wiki/Affine_transformation) applied to the clipboard before pasting. | [Transformation](#transformation) section list | | `true` |


### Transformation:

Each transformation list element can have a `type`, and type-specific options:
- `translate` - has `translaton` ([Vector](/SpellEngine/other-data-types/#vector))
- `rotate` - has `axis` (String, can be `x`, `y`, or `z`) and `angle` (Double)
- `inverse`

Example:
```yml
transformations:
  - type: translate
    translation: 1,0,0

  - type: rotate
    axis: x
    angle: 90

  - type: inverse
```



## Example:

```yml
paste:
    spell-class: ".targeted.PasteSpell"
    schematic: schematicName.schem
    y-offset: 1
    undo-delay: 100
    paste-air: false
    remove-paste: true
    paste-at-caster: false
```
