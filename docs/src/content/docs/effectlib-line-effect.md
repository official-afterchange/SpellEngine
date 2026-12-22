---
title: "Effectlib Line Effect"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spelleffects/effecttypes/EffectLibLineEffect.java)

```yml
effect: effectlibline
```



## Description:

Use this when you're using `position: line` or `casterprojectile`.



## Configuration:

* This effect extends its options from the [Effectlib Effect](/SpellEngine/effectlib-effect/).
* These options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `static-origin-location` | Setting it to false makes the line also track the caster's position. | Boolean | `true` |
| `static-target-location` | Setting it to true makes the effect not track the target but just use the targets initial position. | Boolean | `false` |
