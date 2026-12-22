---
title: "Particles Personal Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/ParticlesPersonalEffect.java)

```yml
effect: particlespersonal
```



## Description:

Plays a particle effect only on a select target.



## Configuration:

Extends configuration from the [Particles Effect](/SpellEngine/particles-effect/). These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Default |
|:-------|:------------|:-------:|
| `target` | Can be: `caster`, `target`, or `position`. | `position` |
