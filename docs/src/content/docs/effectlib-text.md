---
title: "EffectLib Text"
---

[Source Code](https://github.com/Chronoken/EffectLib/blob/master/src/main/java/de/slikey/effectlib/effect/TextEffect.java)

```yml
class: Text
```



## Description:

This effect renders text in the air using particles.



## Configuration:

### [Overridden](/SpellEngine/effectlib-effect/#commonly-overridden):

| Option | Default |
|:-------|:-------:|
| `type`| `"repeating"` |
| `particles` | `"fireworks_spark"` |
| `period` | `40` |
| `iterations` | `20` |


### Other:

| Option | Description | Type | Default |
|:-------|:------------|:----:|:-------:|
| `text` | Text to display. | String | `Text` |
| `invert` | Invert the text. | Boolean | `false` |
| `stepX`/`stepY` | Each stepX/stepY pixel will be shown. Saves packets for lower font sizes. | Integer | `1` |
| `size` | Scale the font down. | Float | `1 / 5` |
| `font` | Font name documentation can be found [here](https://docs.oracle.com/javase/7/docs/api/java/awt/Font.html#decode(java.lang.String)). | String | `"tahoma-plain-16"` |
| `realtime` | Set this only to true if you are working with changing text. I'll advise the parser to recalculate the BufferedImage every iteration. Recommended `false`. | Boolean | `false` |
