---
title: "Passive Listener Input"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/passive/InputListener.java)

[`PassiveSpell`](/SpellEngine/passivespell/) trigger: `input`



## Properties:

| Property | Value |
|:--------:|:-----:|
| Cancellable | `false` |
| Has Entity Target | `false` |
| Has Location Target | `false` |



## Description:

The listener activates on player movement input.



### [String Format](/SpellEngine/passivespell/#string-format-trigger) Options:

(Unsupported.)



### [Section Format](/SpellEngine/passivespell/#section-format-trigger) Options:

| Option | Description | Type |
|:-------|:------------|:----:|
| `on-press` | Checks if the keys were pressed. | [Input Type](/SpellEngine/other-data-types/#input-type) List |
| `on-release` | Checks if the keys were released. | [Input Type](/SpellEngine/other-data-types/#input-type) List |
| `old-input` | Checks if the old input had the specified keys held. | [Predicate](/SpellEngine/other-data-types/#predicate) of [Input Type](/SpellEngine/other-data-types/#input-type) |
| `new-input` | Checks if the new input has the specified keys held. | [Predicate](/SpellEngine/other-data-types/#predicate) of [Input Type](/SpellEngine/other-data-types/#input-type) |

```yml
triggers:
  - trigger: input
    on-press: ["jump", "left"]
    on-release: ["sneak", "right"]
    old-input: "left | right"
    new-input: "!left & !right"
```
