---
title: "Condition Has Recipe"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/HasRecipeCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `hasrecipe`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the player has one of the recipes specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `recipe` - [Namespaced key](https://minecraft.wiki/w/Resource_location)
```yml
- hasrecipe (recipe 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
