---
title: "Spell Filter"
---

## Description:

* The **Spell Filter** is used to refer to a group of spells. If the filter is empty, all spells pass it.
* The reference of spell tags below refers to a general spell option `tags` which can be a list of strings (e.g. `tags: ["Admin"]`).
* All spells have predefined tags (e.g. for `.instant.BeamSpell`):
    - `spell-class:me.afterchange.spellengine.spells.instant.BeamSpell`
    - `spell-package:me.afterchange.spellengine.spells.` + `instant`/`targeted`/etc.
    - `spellengine:beneficial` - for spells configured with `beneficial: true`
    - `spellengine:helper-spell` - for spells configured with `helper-spell: true`
* The filter does not support [Expressions](/SpellEngine/expression/).



## Config:

| Option | Description |
|--------|-------------|
| `spells` | List of allowed spell names. |
| `denied-spells` | List of denied spell names. |
| `spell-tags` | List of allowed spell `tags` (without additional prefixes). |
| `denied-spell-tags` | List of denied spell `tags` (without additional prefixes). |


### Example:

```yml
filter:
    spells: [allowed_spell]
    denied-spells: [denied_spell]
    spell-tags: [allowed]
    denied-spell-tags: [denied]
```
```yml
some_spell:
    spell-class: ...
    tags: [denied]
```



## Legacy String:

- Follows the format: `"allowedSpellName,!disallowedSpellName,tag:allowedTag,!tag:disallowedTag"` (e.g. `fire_multi,!fire_water_mix`).
- You may use `#` instead of `tag:` to denote a tag. E.g. `"allowedSpell,!disallowedSpell,#allowedTag,!#disallowedTag"`.
- You may use `*` for the entire filter to allow all spells, but an empty string filter can achieve the same effect.
- You can use the new [String Spell Filter](#string) format instead.



## String:


Use `*` to match all spells, or define a [Predicate](/SpellEngine/other-data-types/#predicate) of individual spell names or a group of spells using their `tags` (prefixed with `#`). Since `#` starts a comment in YML, remember to quote the string when referencing tags.


### Example:

```yml
filter: "(#water | #earth | #fire | #air) & !(#novice | #advanced | singular_spell)"
```
