---
title: "Spell Templates"
---

A spell template is a group of spells written once, with `${parameter}` holes. A spell that uses the template gives its values, and becomes all the spells of the template, already linked to each other. Since `1.0-Beta-8.4`.

Use it when several spells share the same structure and only differ by a few values: colors, blocks, particles, damage, or the spells cast at the end.

### Table of contents:
- [Writing a template](#writing-a-template)
- [Using a template](#using-a-template)
- [Parameters](#parameters)
- [Presets](#presets)
- [Overriding the template](#overriding-the-template)
- [Templates that use templates](#templates-that-use-templates)
- [Errors](#errors)
- [Full example](#full-example)

---
### Writing a template:

Templates go in the `templates` section of any [spell file](/SpellEngine/spell-configuration/#configuration-files). A template defined in one file can be used from every other file. `templates` is a reserved name, like `variables` or `magic-items`: no spell can be called `templates`.

```yml
templates:
    bolt:                          # the template's name
        params:                    # default values of the parameters (optional)
            color: FF0000
            damage: 4
            on-hit: []
        spells:                    # the spells the template creates
            "${id}":
                spell-class: ".MultiSpell"
                spells: ["${id}_projectile"]
            "${id}_projectile":
                spell-class: ".instant.ParticleProjectileSpell"
                helper-spell: true
                spell-on-hit-entity: "${id}_hit"
                effects:
                    trail:
                        position: special
                        effect: particles
                        particle-name: dust
                        color: "${color}"
            "${id}_hit":
                spell-class: ".TargetedMultiSpell"
                helper-spell: true
                spells: ["${id}_damage", "${on-hit}"]
            "${id}_damage":
                spell-class: ".targeted.PainSpell"
                helper-spell: true
                damage: "${damage}"
```

| Key | Description |
|:----|:------------|
| `params` | The default value of each parameter. A parameter without a default must be given by every spell that uses the template. |
| `spells` | The spells the template creates, by name. It must contain a spell named `"${id}"`: the spell that uses the template becomes this one. |

A template is not a spell: it is never loaded as one, only the spells created from it are.

---
### Using a template:

A spell uses a template with `template` and gives its values in `params`:

```yml
fire-bolt:
    template: bolt
    name: Fire bolt
    params:
        color: FF8000
        damage: 6
        on-hit: [ignite]
```

When the configuration loads, `fire-bolt` becomes the spells of the template: `fire-bolt`, `fire-bolt_projectile`, `fire-bolt_hit` and `fire-bolt_damage`. They can be cast and referenced like any other spell.

A parameter the spell does not give takes the template's default value. Spells that do not use a template load exactly as before.

---
### Parameters:

`${id}` is always the name of the spell that uses the template. It cannot be changed in `params`.

The other parameters are replaced wherever they appear in the template's spells, keys included:

| Written in the template | Becomes | Example (`blocks: [ice, packed_ice]`, `damage: 6`) |
|:------------------------|:--------|:--------|
| A value that is only a parameter: `"${p}"` | The parameter's value, with its type: text, number, boolean, list or section. | `damage: "${damage}"` → `damage: 6` |
| A list element that is only a list parameter | The elements of the list, inserted in its place. An empty list removes the element. | `spells: [a, "${blocks}", b]` → `spells: [a, ice, packed_ice, b]` |
| A parameter inside a text | The value, as text. A list or section cannot go inside a text. | `"${id}_hit"` → `fire-bolt_hit` |

:::tip
Quote values that start with `${`, such as `"${color}"`: it keeps them readable, though YAML does not require it.
:::

`${...}` is only replaced inside templates. A spell that does not use a template keeps its text as written.

---
### Presets:

Since `1.0-Beta-8.5`. A template can name sets of parameters in `presets`, such as one palette per school of magic. A spell picks one with `preset`:

```yml
templates:
    bolt:
        params:
            color: FF0000
            speed: 20
        presets:
            fire:
                color: FF8000
            frost:
                color: 80D0FF
                speed: 30
        spells:
            ...

fire-bolt:
    template: bolt
    preset: fire

fast-fire-bolt:
    template: bolt
    preset: fire
    params:
        speed: 40          # the spell's params win over the preset's
```

A parameter takes, in this order: the spell's `params`, then the preset's, then the template's defaults. An unknown preset is an [error](#errors). A spell of a template that uses a template can pick a preset too, and the preset's name can be a parameter (`preset: "${school}"`).

---
### Overriding the template:

Every key of the spell other than `template`, `preset` and `params` is merged over the template's `"${id}"` spell:
- a section is merged key by key, so only the keys written change;
- any other value (text, number, list) replaces the template's.

```yml
wind-bolt:
    template: bolt
    cooldown: 9            # added to the "${id}" spell
    effects:
        charge:
            volume: 0.8    # only this option of the effect changes
```

To replace one of the other spells of the template entirely, write a spell with its name (such as `wind-bolt_hit`): a spell written in a file is never replaced by a spell a template creates. A warning names both, in case it was not on purpose.

---
### Templates that use templates:

A spell of a template can use a template in turn, with its own `template` and `params`. The parameters of the outer template can be passed on:

```yml
templates:
    double-bolt:
        params:
            second-color: 00FF00
        spells:
            "${id}":
                spell-class: ".MultiSpell"
                spells: ["${id}_first", "${id}_second"]
            "${id}_first":
                template: bolt
            "${id}_second":
                template: bolt
                params:
                    color: "${second-color}"
```

A template cannot use itself, directly or through other templates.

---
### Errors:

These errors are written in the console when the configuration loads. Only the spell that uses the template is not loaded, the others load normally:
- the template does not exist;
- the template has no preset of that name;
- a parameter has no value (no default, and not given by the spell);
- a list or section parameter is used inside a text;
- the template uses itself;
- the template creates the same spell twice.

A template without a `spells` section or without a `"${id}"` spell is not loaded, with an error.

Options that nothing reads in a template, such as a typo, are [reported](/SpellEngine/general-configuration/) like the options of other spells, with their path in the template.

---
### Full example:

Two bolts that only differ by their color, their speed and what happens on hit:

```yml
templates:
    bolt:
        params:
            color: FF0000
            speed: 20
            on-hit: []
        spells:
            "${id}":
                spell-class: ".MultiSpell"
                cooldown: 5
                spells: ["${id}_projectile"]
            "${id}_projectile":
                spell-class: ".instant.ParticleProjectileSpell"
                helper-spell: true
                projectile-velocity: "${speed}"
                spell-on-hit-entity: "${id}_hit"
                effects:
                    trail:
                        position: special
                        effect: particles
                        particle-name: dust
                        color: "${color}"
            "${id}_hit":
                spell-class: ".TargetedMultiSpell"
                helper-spell: true
                stop-on-fail: false
                spells: ["${id}_damage", "${on-hit}"]
            "${id}_damage":
                spell-class: ".targeted.PainSpell"
                helper-spell: true
                damage: 4

fire-bolt:
    template: bolt
    name: Fire bolt
    params:
        color: FF8000
        on-hit: [fire-bolt_burn]

fire-bolt_burn:
    spell-class: ".targeted.CombustSpell"
    helper-spell: true
    fire-ticks: 60

ice-bolt:
    template: bolt
    name: Ice bolt
    cooldown: 8
    params:
        color: 80D0FF
        speed: 30
```
