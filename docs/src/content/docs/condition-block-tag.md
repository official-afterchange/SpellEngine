---
title: "Condition Block Tag"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/BlockTagCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `blocktag`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `false` |
| Has Location Target | `true` |



## Description:

Passes if the checked block has at least one block tag.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `tag` - [Block tag](https://minecraft.wiki/w/Block_tag_(Java_Edition))
```yml
- blocktag (tag 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
