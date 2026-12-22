---
title: "EnchantSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/instant/EnchantSpell.java)

```yml
spell-class: ".instant.EnchantSpell"
```



##  Description:

This spell allows the caster to enchant an item with the provided enchantments.



## Configuration:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `enchantments` | List of enchantment lines in the format: <code>[(enchantment)](/SpellEngine/registry/#enchantments) (level)</code>. | String List |  |
| `safe-enchants` | Whether to respect max levels and item types for an enchantment. This option supports dynamic values through [string](/SpellEngine/expression/#string) expressions. | Boolean | `true` |
| `require-supported-item` | When disabled, this allows items which are normally not supported by an enchantment to be enchanted on the item. This will always pass for `book`. | Boolean | `true` |



## Example:

```yml
Holy_Sword:
    spell-class: ".instant.EnchantSpell"
    enchantments:
        - unbreaking 1
        - knockback 1
        - fire_aspect 1
```
