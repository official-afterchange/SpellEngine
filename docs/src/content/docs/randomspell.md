---
title: "RandomSpell"
---

[Source Code](https://github.com/official-afterchange/SpellEngine/blob/main/core/src/main/java/me/afterchange/spellengine/spells/RandomSpell.java)

> This spell extends its options from [Instant Spell](/SpellEngine/instant-spell/).
```yml
spell-class: ".RandomSpell"
```



## Description:

Casts a random spell from the specified options.



## Configuration:

Some of these options support dynamic values through [numeric](/SpellEngine/expression/#function) or [string](/SpellEngine/expression/#string) expressions.

| Option | Description | Type | Default | Supports expressions |
|:-------|:------------|:----:|:-------:|:--------------------:|
| `pseudo-random` | When enabled, the same option won't be picked in sequence. | Boolean | `true` | `false` |
| `spells` | List of [sub-spells](/SpellEngine/spell-chaining/#sub-spells) to be picked. Must include probability weight (int) greater than 0 separated by a space. | String List |  | `false` |
| `check-individual-cooldowns` | Whether spells on cooldown are left out of the random pick. | Boolean | `true` | `true` |
| `check-individual-modifiers` | Whether spells whose modifiers fail are left out of the random pick. | Boolean | `true` | `true` |



## Examples:

Realistic dice with options that can be picked in sequence.
```yml
dice:
    spell-class: ".RandomSpell"
    pseudo-random: false
    spells:
      - say1 1
      - say2 1
      - say3 1
      - say4 1
      - say5 1
      - say6 1
```

Example with pseudo randomness.
```yml
notSoRandom:
    spell-class: ".RandomSpell"
    pseudo-random: true
    spells:
      - say1 1
      - say2 1
      - say3 1
```

Despite chance being 10 on one option, this spell will switch between the two options due to pseudo-random being enabled.
```yaml
switch:
    spell-class: ".RandomSpell"
    pseudo-random: true
    spells:
      - say1 1
      - say2 10
```
