---
title: "Condition Client Name"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/ClientBrandNameCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `clientname`




## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `true` (caster) |



## Description:

If the client didn't send this information, the brand name will be `null`. For the Notchian client this name defaults to `vanilla`. Some modified clients report other names such as `forge` & `fabric`.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `client` - Client brand name
```yml
- clientname (client) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
