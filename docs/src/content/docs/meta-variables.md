---
title: "Meta Variables"
---

## Normal Variables:

| Variable | Modifiable |
|:---------|:----------:|
| `meta_location_x` | `true` |
| `meta_location_y` | `true` |
| `meta_location_z` | `true` |
| `meta_location_pitch` | `true` |
| `meta_location_yaw` | `true` |
| `meta_saturation` | `true` |
| `meta_experience_level` | `true` |
| `meta_experience_points` | `true` |
| `meta_remaining_air` | `true` |
| `meta_max_air` | `true` |
| `meta_fly_speed` | `true` |
| `meta_walk_speed` | `true` |
| `meta_food_level` | `true` |
| `meta_entity_id` | `false` |
| `meta_fire_ticks` | `true` |
| `meta_fall_distance` | `true` |
| `meta_players_online` | `false` |
| `meta_max_health` | `true` |
| `meta_current_health` | `true` |
| `meta_health_scale` | `true` |
| `meta_compass_target_x` | `true` |
| `meta_compass_target_y` | `true` |
| `meta_compass_target_z` | `true` |
| `meta_velocity_x` | `true` |
| `meta_velocity_y` | `true` |
| `meta_velocity_z` | `true` |
| `meta_no_damage_ticks` | `true` |
| `meta_max_no_damage_ticks` | `true` |
| `meta_last_damage` | `true` |
| `meta_sleep_ticks` | `false` |
| `meta_altitude` | `false` |
| `meta_absorption` | `true` |
| `meta_timestamp_days` | `false` |
| `meta_timestamp_hours` | `false` |
| `meta_timestamp_minutes` | `false` |
| `meta_timestamp_seconds` | `false` |
| `meta_timestamp_milliseconds` | `false` |
| `meta_mana` | `true` |
| `meta_max_mana` | `true` |
| `meta_mana_regen` | `true` |


### More Meta Variables:

[Hunger Mechanics]: https://minecraft.wiki/w/Hunger#Mechanics

| Variable | Description | Modifiable |
|:---------|:------------|:----------:|
| `meta_bed_location_x` | Location of last bed | `false` |
| `meta_bed_location_y` | Location of last bed | `false` |
| `meta_bed_location_z` | Location of last bed | `false` |
| `meta_freeze_ticks` | Ticks the player has spent freezing in powder snow. | `true` |
| `meta_max_freeze_ticks` | Freeze ticks needed for the player to be fully frozen. | `false` |
| `meta_max_fire_ticks` | Ticks the player can stand in fire before burning. | `false` |
| `meta_forwards_movement` | Forwards movement direction of an entity.<br/>For players, this is only updated when riding another entity.<br/>Returns values in range `[-1, 1]`:<br/>- `-1` means backwards.<br/>- `1` means forwards. | `false` |
| `meta_sideways_movement` | Sideways movement direction of an entity.<br/>For players, this is only updated when riding another entity.<br/>Returns values in range `[-1, 1]`:<br/>- `-1` means right.<br/>- `1` means left. | `false` |
| `meta_respawn_location_x` | Respawn location (bed or respawn anchor), or the world spawn if the player has none. | `true` |
| `meta_respawn_location_y` | Respawn location (bed or respawn anchor), or the world spawn if the player has none. | `true` |
| `meta_respawn_location_z` | Respawn location (bed or respawn anchor), or the world spawn if the player has none. | `true` |
| `meta_exhaustion` | [Hunger Mechanics] | `true` |
| `meta_starvation_rate` | [Hunger Mechanics] | `true` |
| `meta_saturated_regen_rate` | [Hunger Mechanics] | `true` |
| `meta_unsaturated_regen_rate` | [Hunger Mechanics] | `true` |
| `meta_attack_cooldown` | Gets the current cooldown for a player's attack, with `1.0` representing a fully charged attack. | `false` |
| `meta_current_tick` | Ticks since the server started. | `false` |
| `meta_body_yaw` | Yaw of the player's body, which can differ from the head's. | `true` |
| `meta_held_item_slot` | Selected hotbar slot, from `0` to `8`. Setting a value outside that range does nothing. | `true` |



## Attribute Meta Variables:

There are two types per listed attribute:
- a modifiable type referring to the base attribute value before modifiers are applied and following the format `meta_attribute_<attributeName>_base`
- an unmodifiable type following the format `meta_attribute_<attributeName>`, which only returns the value of the attribute after all modifiers are applied.
 
In either case `<attributeName>` should be the lowercase attribute name, such as `armor_toughness` -> `meta_attribute_armor_toughness(_base)`. Attributes outside the `minecraft` namespace keep their namespace: `my_pack:mana` -> `meta_attribute_my_pack:mana`. The older names with a `generic_`, `player_` or `zombie_` prefix (e.g. `meta_attribute_generic_armor_toughness`) still work. Find attribute names and their min and max values [here](https://minecraft.wiki/w/Attribute#Attributes).



All linked attributes existing in your server version have a meta attribute variable associated with them.
