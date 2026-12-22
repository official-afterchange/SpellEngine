---
title: "Condition Biome"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/BiomeCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `biome`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` |



## Description:

Passes if the entity is in the biome.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `biome` - [Biome](https://jasperlorelai.eu/paperdocs/-/org/bukkit/block/Biome.html) or a [Biome tag](/SpellEngine/registry/#biome-tags) (starting with `#`).
```yml
- biome (biome 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
