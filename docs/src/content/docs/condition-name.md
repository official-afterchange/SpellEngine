---
title: "Condition Name"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/NameCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `name`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the player's username or display name is equal to the one passed. This does work with other entities and it does not support the space character - use the [`customname`](/SpellEngine/condition-custom-name/) condition instead.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `name` - Supports [formatted text](/SpellEngine/expression/#formatted-text)
```yml
- name (name) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
