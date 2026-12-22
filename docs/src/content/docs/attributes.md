---
title: "Attributes"
---

## Value Types:

| Value | Type | Extra | Default |
|:-----:|:----:|:------|:-------:|
| `attribute` | [Attribute](/SpellEngine/registry/#attributes) |  |  |
| `value` | Integer |  |  |
| `operation` | [Operation](https://jasperlorelai.eu/paperdocs/-/org/bukkit/attribute/AttributeModifier.Operation.html) | Aliases:<br>- `add_number`: `add` & `add_value`<br>- `add_scalar`: `multiply_base` & `add_multiplied_base`<br>- `multiply_scalar_1`: `multiply_scalar`, `multiplyscalar`, `multiply`, `multiply_total`, `add_multiplied_total` | `add_number` |
| `slot` | [Equipment Slot Group](https://jasperlorelai.eu/paperdocs/-/org/bukkit/inventory/EquipmentSlotGroup.html)<br>`*` can be an alias for `any` |  | `any` |
| `id` | [Resource location](https://minecraft.wiki/w/Resource_location) with the default `spellengine` namespace |  | Unique UUID |



## String Form:


```
<attribute> <value> <operation> <slot> <id>
```


### Example:

```yml
attributes:
  - generic_movement_speed 1 add_number
```



## Config Form:


List of config sections, compact or not.

```yml
attributes:
  # Flow style section
  - {attribute: "", value: , operation: , slot: }
  # Block style section
  - attribute:
    value:
    operation:
    slot:
```
