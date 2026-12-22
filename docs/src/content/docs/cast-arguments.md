---
title: "Cast arguments"
---

## Basics:

When a spell is cast by another spell, then it's called a [subspell](/SpellEngine/spell-chaining/#sub-spells).
```yml
spells:
    - subSpell
spell: subSpell
```
Subspells have cast arguments which control how they are cast.
```yml
subSpell(key1=value1; key2=value2)
```



## Example:

Every sub-spell cast without specified cast arguments is cast with these default cast arguments.
```yml
subSpell(mode=partial; power=1; delay=-1; chance=-1)
```



## Cast arguments:

### `mode`:

- `full` or `f` - Casts like a main spell, like the first spell in a cast chain.
- `hard` or `h` - Same as `full`, but even if the main spell casting the sub-spell had targets, the sub-spell cast in `hard` mode is cast without targets, looking for targets on the line of sight instead.
- `partial` or `p` - **Default [subspell](/SpellEngine/spell-chaining/#sub-spells) cast mode.** Cast without:
    - checking if the caster has the spell in their spellbook
    - the spell's `restrict-to-worlds` option
    - [No Magic Zones](/SpellEngine/no-magic-zones/)
    - setting cooldown
    - removing reagents
    - awarding spell `experience`
    - displaying spell `cast-time`
    - sending the following spell messages: `str-cast-self`, `str-cast-target`, or `str-cast-others`
- `direct` or `d` - No plugin, spell, or such is notified that the sub-spell was cast to trigger their logic otherwise. No [general spell processing](/SpellEngine/spell-configuration/#general-spell-options) is done. The sub-spell's `spell-class` effect is executed directly. 



### `targeting`:


* The option changes how a sub-spell is cast regarding targeting an entity and/or location.
* The possible values are: `normal`, `entity_from_location`, `entity`, `location`, and `none` (without target).
* `normal` is the default value where targeting is determined automatically, with priority: `entity_from_location` -> `entity` -> `location` -> `none`, depending on whether the targeting option applies to the spell used in the sub-spell.



### `invert`:

:::note
It can be a [string expression](/SpellEngine/expression/#string).
:::

It can be `true` or `false` (default). When enabled, the following takes place:
- If a caster is present, it becomes an entity target.
- If an entity target is present, it becomes the caster.
- If both a caster and an entity target exist, `invert: true` swap them.



### `pass-args`:


Can be `true` or `false` (default), or a [string expression](/SpellEngine/expression/#string). When `true`, `args` from the parent spell cast are used for the sub-spell cast, instead of the value of the `args` sub-spell cast argument.



### `pass-power`:


It can be `true` (default) or `false`. It can be a [string expression](/SpellEngine/expression/#string).



### `pass-targeting`:


Can be `true` or `false`, or a [string expression](/SpellEngine/expression/#string). When `false`, sub-spells recheck their individual `can-target` lists if the sub-spell cast `mode` is not `hard` (default mode is `partial`). This is `false` by default. Some spells have a `pass-targeting` option which when set to `true` override this default for their sub-spells. [`LoopSpell`](/SpellEngine/loopspell/)'s option defaults to `true`. Other spells with this option are the [`TargetedMultiSpell`](/SpellEngine/targetedmultispell/) and [`AreaEffectSpell`](/SpellEngine/areaeffectspell/).



### `args`:


Create spell arguments passed to the sub-spell. Arguments can be fetched with the [`%arg` placeholder](/SpellEngine/expression/#placeholders). The value should be a JSON array of strings (e.g. `args=[1, 2.5, "text"]`). Each element may be a [string expression](/SpellEngine/expression/#string).



### `power`:

* **Default: 1.** Define with how much spell power the spell should be cast.
* The value may be a [function expression](/SpellEngine/expression/#function).



### `delay`:

* Delay in server ticks after which to cast the spell.
* The value may be a [function expression](/SpellEngine/expression/#function).



### `chance`:

* Chance for the spell to cast, in interval `<0, 100]`, where `0` is equivalent to `100%`.
* The value may be a [function expression](/SpellEngine/expression/#function).
