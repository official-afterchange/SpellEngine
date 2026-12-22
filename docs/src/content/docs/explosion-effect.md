---
title: "Explosion Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/ExplosionEffect.java)

```yml
effect: explosion
```




## Description:

Creates an explosion. With the default `power` of `0` it is purely visual.



## Configuration:

These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `power` | Explosion power. A value above `0` damages nearby entities (TNT is `4`). | Float | `0` |
| `set-fire` | Whether the explosion sets fire to blocks. | Boolean | `false` |
| `break-blocks` | Whether the explosion breaks blocks. | Boolean | `false` |
