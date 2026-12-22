---
title: "Passive Listener Sign Book"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/SignBookListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `signbook`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `true` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates whenever a player edits a book.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

Arguments are optional but may be a comma-separated list of pages. If specified, the trigger will only activate if the edited book contains the page specified.
```yml
triggers:
    - signbook (pages)
```



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

(Unsupported for now.)
