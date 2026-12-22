---
title: "DataSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/targeted/DataSpell.java)

```yml
spell-class: ".targeted.DataSpell"
```



## [`targeting` cast argument values](/SpellEngine/cast-arguments/#targeting):

| Value | Supported |
|:------|:---------:|
| `entity` | `true` |
| `location` | `false` |
| `entity_from_location` | `false` |



## Description:

Fetches a specific data element and places it in a variable. Only players can cast this spell. Non-players can cast it too if the variable is of a "global" type.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `data-element` | Data elements can be found here [DataLivingEntity](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/util/data/DataLivingEntity.java) Or [DataEntity](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/util/data/DataEntity.java). | String | `"uuid"` |
| `variable-name` | Which variable to place the data-element in. | String |  |



## Example:

```yml
variables:
  playeruuid:
    type: playerstring
    permanent: true

data:
  spell-class: ".targeted.DataSpell"
  target-self: true
  variable-name: playeruuid
  data-element: uuid
  str-cast-self: "Your UUID is %var:playeruuid%."
```
