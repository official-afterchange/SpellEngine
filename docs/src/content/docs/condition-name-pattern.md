---
title: "Condition Name Pattern"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/tree/main/core/src/main/java/me/afterchange/spellengine/castmodifiers/conditions/NamePatternCondition.java)

[Modifier](/SpellEngine/modifiers/) condition: `namepattern`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Has Entity Target | `true` |
| Has Location Target | `false` |



## Description:

Passes if the entity's name, or the player's username or display name matches the regex pattern specified.


### [String Format](/SpellEngine/modifiers/#string-format-condition) Options:

Arguments:
- `pattern` - Java [regex](https://docs.oracle.com/javase/8/docs/api/java/util/regex/Pattern.html) pattern
```yml
- namepattern (pattern) [modifier action]
```



### [Section Format](/SpellEngine/modifiers/#section-format-condition) Options:

(Unsupported for now.)
