---
title: "EffectLib Modified"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/ModifiedEffect.java)

```yml
class: Modified
```



## Description:

This effect modifies any other effect using equations. Equations can be applied to any parameter of the contained effect. Equations can also be used to move the entire effect around.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `period` | `1` |
| `iterations` | `100` |


### Other:

The equations may use `t`, `i`, `a`, and `b` variables:
- `t` represents the current tick during an iteration.
- `i` represents `maxIterations`.
- `a` represents `variableA`.
- `b` represents `variableB`.

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `effect` | The base configuration of the inner effect. | Configuration Section containing an [Effectlib Effect](/SpellEngine/effectlib-effect/) |  |
| `effectClass` | The [class](/SpellEngine/list-of-effectlib-classes/) name of the effect to modify. Can be left blank if class is set in effect configuration. | String |  |
| `xEquation` | [Equation](/SpellEngine/expression/#function) defining the X coordinates over `t`. | String |  |
| `yEquation` | [Equation](/SpellEngine/expression/#function) defining the Y coordinates over `t`. | String |  |
| `zEquation` | [Equation](/SpellEngine/expression/#function) defining the Z coordinates over `t`. | String |  |
| `variableA` | The starting value of variable `a`. | Double |  |
| `variableB` | The starting value of variable `b`. | Double |  |
| `orient` | Defines whether to orient the effect in the direction of the source Location. If this is set to true, the X axis will represent "forward". This is only used if setting an x, y, z equation. | Boolean | `true` |
| `orientPitch` | Similar to `orient`, however this is specific to pitch. | Boolean | `false` |
| `parameters` | Effect parameters to modify each tick, paired with an [equation](/SpellEngine/expression/#function) used to modify them. | Configuration Section |  |
