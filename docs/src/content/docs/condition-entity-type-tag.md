---
title: "Condition Entity Type Tag"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/EntityTypeTagCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `entitytypetag`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the checked entity has at least one entity type tag.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `tag` - [Entity type tags](/SpellEngine/registry/#entity-tags)
```yml
- entitytypetag (tag 1),... [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
