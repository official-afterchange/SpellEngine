---
title: "Registry"
---

## Description:

A registry of Minecraft objects (particles, potion effects, mob variants, etc.) that may be retrieved by a [Namespaced Key](https://minecraft.wiki/w/Resource_location) or by other sets of listed values.

- Registries that are not data-driven only support linked or listed vanilla values. **Note that the `minecraft` namespace is optional (e.g. `minecraft:cat` -> `cat`).**
  | Data-driven |
  |:-----------:|
  | ❌ |

- Data-driven registries can have their values extended by external sources such as modified server software (a PaperMC fork), other plugins, data packs, etc.
  | Data-driven |
  |:-----------:|
  | ✅ since **X.Y.Z** version. |



---
### Attributes:

| Data-driven |
|:-----------:|
| ✅ |

[Vanilla attribute resource location](https://minecraft.wiki/w/Attribute#Attributes) or [case-insensitive Spigot's attribute name](https://jasperlorelai.eu/paperdocs/-/org/bukkit/attribute/Attribute.html).



---
### Banner Patterns:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Banner Pattern resource "names"](https://minecraft.wiki/w/Banner/Patterns). Due to legacy support, we still support some BE banner codes but discourage their use.



---
### Biome Tags:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Biome tags](https://minecraft.wiki/w/Biome_tag_(Java_Edition)).



---
### Block Tags:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla the provided values are [Block tags](https://minecraft.wiki/w/Block_tag_(Java_Edition)) or one of Paper's custom material tags, the format for which should be `paper:<field>_settag`, where `<field>` should be a lowercase element from their [MaterialTags](https://jasperlorelai.eu/paperdocs/-/com/destroystokyo/paper/MaterialTags.html) (e.g. `paper:armor_settag`) class.



---
### Cat Variants:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Cat Variants](https://minecraft.wiki/w/Cat#Appearance).



---
### Cat Sound Variants:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Cat Sound Variants](https://minecraft.wiki/w/Cat#Sound_variants).



---
### Chicken Variants:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Chicken Variants](https://minecraft.wiki/w/Chicken#Variants).



---
### Chicken Sound Variants:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Chicken Sound Variants](https://minecraft.wiki/w/Chicken#Sound_variants).



---
### Cow Variants:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Cow Variants](https://minecraft.wiki/w/Cow#Variants).



---
### Cow Sound Variants:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Cow Sound Variants](https://minecraft.wiki/w/Cow#Sound_variants).



---
### Damage Type:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Damage Types](https://minecraft.wiki/w/Damage_type#List_of_damage_types).



---
### Damage Type Tags:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Damage Type Tags](https://minecraft.wiki/w/Damage_type_tag_(Java_Edition)).



---
### Enchantments:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Enchantments](https://minecraft.wiki/w/Java_Edition_data_values#Enchantments).



---
### Entity Tags:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla the provided values are [Entity Type tags](https://minecraft.wiki/w/Entity_type_tag_(Java_Edition)) or one of Paper's custom entity tags, the format for which should be `paper:<field>_settag`, where `<field>` should be a lowercase element from their [EntityTags](https://jasperlorelai.eu/paperdocs/-/io/papermc/paper/tag/EntityTags.html) (e.g. `paper:horses_settag`) class.



---
### Entity Type:

| Data-driven |
|:-----------:|
| ❌ |

[Vanilla entity type resource location](https://minecraft.wiki/w/Java_Edition_data_values/Entities) or [case-insensitive Spigot's entity type](https://jasperlorelai.eu/paperdocs/-/org/bukkit/entity/EntityType.html) (underscores are also optional).



---
### Frog Variants:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Frog Variants](https://minecraft.wiki/w/Frog/#Variants).



---
### Item Tags:

| Data-driven |
|:-----------:|
| ❌ |

In Vanilla, the provided values are [Item tags](https://minecraft.wiki/w/Item_tag_(Java_Edition)).



---
### Particle:

| Data-driven |
|:-----------:|
| ❌ |

[Vanilla particle type resource location](https://minecraft.wiki/w/Particles_(Java_Edition)#Types_of_particles) or [case-insensitive Spigot's particle type](https://jasperlorelai.eu/paperdocs/-/org/bukkit/Particle.html).



---
### Pig Variants:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Pig Variants](https://minecraft.wiki/w/Pig/#Variants).



---
### Pig Sound Variants:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Pig Sound Variants](https://minecraft.wiki/w/Pig/#Sound_variants).


---
### Potion Effect Type:

| Data-driven |
|:-----------:|
| ❌ |

[Vanilla potion resource location](https://minecraft.wiki/w/Java_Edition_data_values/Effects).



---
### Villager Professions:

| Data-driven |
|:-----------:|
| ❌ |

In Vanilla, the provided values are [Villager Professions](https://minecraft.wiki/w/Villager/#Professions).



---
### Villager Types:

| Data-driven |
|:-----------:|
| ❌ |

In Vanilla, the provided values are [Villager Types](https://minecraft.wiki/w/Villager/#Appearance).



---
### Wolf Variants:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Wolf Variants](https://minecraft.wiki/w/Wolf#Color_variants).



---
### Zombie Nautilus Variants:

| Data-driven |
|:-----------:|
| ✅ |

In Vanilla, the provided values are [Zombie Nautilus Variants](https://minecraft.wiki/w/Zombie_Nautilus#Entity_data).
